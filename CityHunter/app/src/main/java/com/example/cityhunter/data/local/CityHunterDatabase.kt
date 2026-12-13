package com.example.cityhunter.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [CityEntity::class, PlaceEntity::class, HuntEntity::class, HuntStopEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class CityHunterDatabase : RoomDatabase() {
    abstract fun placeDao(): PlaceDao
    abstract fun huntDao(): HuntDao
}
