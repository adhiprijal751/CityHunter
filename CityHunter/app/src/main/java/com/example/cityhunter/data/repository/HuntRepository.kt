package com.example.cityhunter.data.repository

import com.example.cityhunter.data.local.HuntDao
import com.example.cityhunter.data.local.HuntEntity
import com.example.cityhunter.data.local.HuntStatus
import com.example.cityhunter.data.local.HuntStopEntity
import com.example.cityhunter.data.local.StopWithPlace
import com.example.cityhunter.data.remote.UserRepository
import com.example.cityhunter.domain.HuntBuilder
import com.example.cityhunter.domain.LatLon
import com.example.cityhunter.domain.ScoringEngine
import com.example.cityhunter.domain.distanceMeters
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

data class UnlockResult(
    val placeName: String,
    val points: Int,
    val huntCompleted: Boolean,
    val bonus: Int
)

@Singleton
class HuntRepository @Inject constructor(
    private val huntDao: HuntDao,
    private val placeRepository: PlaceRepository,
    private val userRepository: UserRepository,
    private val huntBuilder: HuntBuilder,
    private val scoringEngine: ScoringEngine
) {
    fun observeHunt(huntId: Long): Flow<HuntEntity?> = huntDao.observeHunt(huntId)
    fun observeStops(huntId: Long): Flow<List<StopWithPlace>> = huntDao.observeStops(huntId)
    fun observeActiveHunt(userId: String): Flow<HuntEntity?> = huntDao.observeActiveHunt(userId)

    // --- Builds a new hunt and saves it. Returns the hunt id, or null if the city has no places ---
    suspend fun startHunt(
        userId: String,
        cityId: String,
        timeOptionId: String,
        interests: Set<String>,
        mode: String,
        playerLocation: LatLon?
    ): Long? {
        val city = placeRepository.getCity(cityId) ?: return null
        val config = placeRepository.huntConfig
        val option = config.timeOptions.first { it.id == timeOptionId }

        // Start from the player if they are in (or near) the city, otherwise from the city center
        val cityCenter = LatLon(city.lat, city.lon)
        val start = playerLocation?.takeIf {
            distanceMeters(it.lat, it.lon, city.lat, city.lon) < MAX_START_DISTANCE_METERS
        } ?: cityCenter

        val route = huntBuilder.build(
            places = placeRepository.getPlacesInCity(cityId),
            interests = interests,
            option = option,
            start = start,
            walkingMetersPerMinute = config.walkingMetersPerMinute
        )
        if (route.isEmpty()) return null

        huntDao.abandonActiveHunts(userId, System.currentTimeMillis()) // one active hunt at a time
        val huntId = huntDao.insertHunt(
            HuntEntity(
                userId = userId,
                cityId = cityId,
                timeOptionId = timeOptionId,
                interests = interests.toList(),
                mode = mode
            )
        )
        huntDao.insertStops(route.mapIndexed { index, place ->
            HuntStopEntity(huntId = huntId, placeId = place.id, stopOrder = index + 1)
        })
        return huntId
    }

    // --- Unlocks a stop once, awards points, completes the hunt after the last stop ---
    suspend fun unlockStop(huntId: Long, placeId: Long, verification: String): UnlockResult? {
        val hunt = huntDao.getHunt(huntId) ?: return null
        if (hunt.status != HuntStatus.ACTIVE) return null
        val points = scoringEngine.unlockPoints(hunt.mode)

        val updatedRows = huntDao.unlockStop(huntId, placeId, System.currentTimeMillis(), verification, points)
        if (updatedRows == 0) return null // already unlocked
        huntDao.addHuntPoints(huntId, points)

        val stops = huntDao.getStops(huntId)
        val completed = stops.all { it.isUnlocked }
        var bonus = 0
        if (completed) {
            bonus = scoringEngine.huntCompleteBonus
            huntDao.finishHunt(huntId, HuntStatus.COMPLETED, System.currentTimeMillis(), bonus)
        }
        userRepository.addPoints(
            uid = hunt.userId,
            points = points + bonus,
            stopsUnlocked = 1,
            huntsCompleted = if (completed) 1 else 0
        )
        val placeName = stops.firstOrNull { it.place.id == placeId }?.place?.name ?: ""
        return UnlockResult(placeName, points, completed, bonus)
    }

    // --- Ends a hunt early; points earned so far are kept ---
    suspend fun abandonHunt(huntId: Long) {
        huntDao.finishHunt(huntId, HuntStatus.ABANDONED, System.currentTimeMillis(), bonus = 0)
    }

    private companion object {
        const val MAX_START_DISTANCE_METERS = 30_000.0
    }
}
