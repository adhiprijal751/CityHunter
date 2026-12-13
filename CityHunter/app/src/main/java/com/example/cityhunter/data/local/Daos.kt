package com.example.cityhunter.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCities(cities: List<CityEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaces(places: List<PlaceEntity>)

    @Query("SELECT COUNT(*) FROM places")
    suspend fun placeCount(): Int

    @Query(
        "SELECT cities.*, (SELECT COUNT(*) FROM places WHERE places.cityId = cities.id) AS placeCount " +
            "FROM cities ORDER BY placeCount DESC, name"
    )
    fun observeCities(): Flow<List<CityWithStats>>

    @Query("SELECT * FROM cities WHERE id = :cityId")
    suspend fun getCity(cityId: String): CityEntity?

    @Query("SELECT * FROM places WHERE cityId = :cityId")
    suspend fun getPlacesInCity(cityId: String): List<PlaceEntity>

    @Query("SELECT * FROM places WHERE id = :placeId")
    suspend fun getPlace(placeId: Long): PlaceEntity?
}

@Dao
interface HuntDao {
    @Insert
    suspend fun insertHunt(hunt: HuntEntity): Long

    @Insert
    suspend fun insertStops(stops: List<HuntStopEntity>)

    @Query("SELECT * FROM hunts WHERE id = :huntId")
    fun observeHunt(huntId: Long): Flow<HuntEntity?>

    @Query("SELECT * FROM hunts WHERE id = :huntId")
    suspend fun getHunt(huntId: Long): HuntEntity?

    @Query("SELECT * FROM hunts WHERE userId = :userId AND status = 'ACTIVE' ORDER BY startedAt DESC LIMIT 1")
    fun observeActiveHunt(userId: String): Flow<HuntEntity?>

    @Transaction
    @Query("SELECT * FROM hunt_stops WHERE huntId = :huntId ORDER BY stopOrder")
    fun observeStops(huntId: Long): Flow<List<StopWithPlace>>

    @Transaction
    @Query("SELECT * FROM hunt_stops WHERE huntId = :huntId ORDER BY stopOrder")
    suspend fun getStops(huntId: Long): List<StopWithPlace>

    // Returns 1 when the stop was unlocked now, 0 when it was already unlocked (no double points)
    @Query(
        "UPDATE hunt_stops SET unlockedAt = :time, verification = :verification, points = :points " +
            "WHERE huntId = :huntId AND placeId = :placeId AND unlockedAt IS NULL"
    )
    suspend fun unlockStop(huntId: Long, placeId: Long, time: Long, verification: String, points: Int): Int

    @Query("UPDATE hunts SET points = points + :points WHERE id = :huntId")
    suspend fun addHuntPoints(huntId: Long, points: Int)

    @Query(
        "UPDATE hunts SET status = :status, finishedAt = :finishedAt, bonusPoints = :bonus, points = points + :bonus " +
            "WHERE id = :huntId"
    )
    suspend fun finishHunt(huntId: Long, status: String, finishedAt: Long, bonus: Int)

    @Query("UPDATE hunts SET status = 'ABANDONED', finishedAt = :time WHERE userId = :userId AND status = 'ACTIVE'")
    suspend fun abandonActiveHunts(userId: String, time: Long)
}
