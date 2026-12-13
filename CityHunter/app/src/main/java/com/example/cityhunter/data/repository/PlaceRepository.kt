package com.example.cityhunter.data.repository

import com.example.cityhunter.data.local.CityEntity
import com.example.cityhunter.data.local.CityWithStats
import com.example.cityhunter.data.local.PlaceDao
import com.example.cityhunter.data.local.PlaceEntity
import com.example.cityhunter.data.remote.WikipediaApi
import com.example.cityhunter.data.seed.HuntConfig
import com.example.cityhunter.data.seed.Interest
import com.example.cityhunter.data.seed.SeedDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaceRepository @Inject constructor(
    private val placeDao: PlaceDao,
    private val seedDataSource: SeedDataSource,
    private val wikipediaApi: WikipediaApi
) {
    private val seedMutex = Mutex()

    val huntConfig: HuntConfig get() = seedDataSource.huntConfig
    val interests: List<Interest> get() = seedDataSource.interests.interests

    // --- Copies assets/*.json into Room on first launch ---
    suspend fun ensureSeeded() = seedMutex.withLock {
        if (placeDao.placeCount() > 0) return@withLock
        placeDao.insertCities(seedDataSource.cities().map { city ->
            CityEntity(city.id, city.name, city.country, city.code, city.lat, city.lon)
        })
        placeDao.insertPlaces(seedDataSource.places().map { place ->
            PlaceEntity(
                id = place.id,
                cityId = place.cityId,
                name = place.name,
                lat = place.lat,
                lon = place.lon,
                description = place.description,
                imageUrl = place.imageUrl,
                wikiUrl = place.wikiUrl,
                interests = place.interests,
                visitMinutes = place.visitMinutes,
                unlockRadiusMeters = place.unlockRadiusMeters,
                riddle = place.riddle,
                photoChallenge = place.photoChallenge,
                funFact = place.funFact,
                mlKitLabels = place.mlKitLabels,
                hints = place.hints
            )
        })
    }

    fun observeCities(): Flow<List<CityWithStats>> = placeDao.observeCities()
    suspend fun getCity(cityId: String): CityEntity? = placeDao.getCity(cityId)
    suspend fun getPlacesInCity(cityId: String): List<PlaceEntity> = placeDao.getPlacesInCity(cityId)

    // --- First paragraph of the Wikipedia article ---
    suspend fun getWikipediaSummary(placeId: Long): String? =
        wikipediaApi.getSummary(placeId).query?.pages?.firstOrNull()?.extract?.takeIf { it.isNotBlank() }
}
