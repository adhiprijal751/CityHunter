package com.example.cityhunter.data.local

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json

// --- Room stores List<String> columns as JSON text ---
class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = Json.encodeToString(value)

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isBlank()) emptyList() else Json.decodeFromString(value)
}
