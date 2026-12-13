package com.example.cityhunter.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

// --- Seed content ---

@Entity(tableName = "cities")
data class CityEntity(
    @PrimaryKey val id: String,
    val name: String,
    val country: String,
    val code: String, // Passport code, e.g. BUD
    val lat: Double,
    val lon: Double
)

@Entity(tableName = "places")
data class PlaceEntity(
    @PrimaryKey val id: Long, // Wikipedia page id
    val cityId: String,
    val name: String,
    val lat: Double,
    val lon: Double,
    val description: String,
    val imageUrl: String?,
    val wikiUrl: String,
    val interests: List<String>,
    val visitMinutes: Int,
    val unlockRadiusMeters: Int,
    val riddle: String,
    val photoChallenge: String,
    val funFact: String,
    val mlKitLabels: List<String>, // used later by the ML Kit photo check
    val hints: List<String>        // used later by hints
)

// --- Game progress ---

object HuntMode {
    const val RIDDLE = "RIDDLE"   // stops hidden until unlocked
    const val EXPLORE = "EXPLORE" // names and photos shown
}

object HuntStatus {
    const val ACTIVE = "ACTIVE"
    const val COMPLETED = "COMPLETED"
    const val ABANDONED = "ABANDONED"
}

object VerificationMethod {
    const val GPS = "GPS"
    const val PHOTO_ML_KIT = "PHOTO_ML_KIT"   // later
    const val PHOTO_HONOR = "PHOTO_HONOR"     // later
    const val DEBUG = "DEBUG"                 // demo button in debug builds
}

@Entity(tableName = "hunts")
data class HuntEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val cityId: String,
    val timeOptionId: String,
    val interests: List<String>,
    val mode: String,
    val status: String = HuntStatus.ACTIVE,
    val startedAt: Long = System.currentTimeMillis(),
    val finishedAt: Long? = null,
    val points: Int = 0,
    val bonusPoints: Int = 0
)

@Entity(tableName = "hunt_stops", primaryKeys = ["huntId", "placeId"])
data class HuntStopEntity(
    val huntId: Long,
    val placeId: Long,
    val stopOrder: Int,
    val unlockedAt: Long? = null,
    val verification: String? = null,
    val hintsUsed: Int = 0,      // for hints later
    val photoUri: String? = null, // for saved photos later
    val points: Int = 0
)

// --- Query results ---

data class StopWithPlace(
    @Embedded val stop: HuntStopEntity,
    @Relation(parentColumn = "placeId", entityColumn = "id")
    val place: PlaceEntity
) {
    val isUnlocked: Boolean get() = stop.unlockedAt != null
}

data class CityWithStats(
    @Embedded val city: CityEntity,
    val placeCount: Int
)
