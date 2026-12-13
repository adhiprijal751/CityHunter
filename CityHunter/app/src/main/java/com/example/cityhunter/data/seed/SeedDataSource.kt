package com.example.cityhunter.data.seed

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

// --- Reads the JSON files bundled in app/src/main/assets ---
@Singleton
class SeedDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json
) {
    private fun readAsset(fileName: String): String =
        context.assets.open(fileName).bufferedReader().use { it.readText() }

    fun cities(): List<SeedCity> = json.decodeFromString(readAsset("cities.json"))
    fun places(): List<SeedPlace> = json.decodeFromString(readAsset("places.json"))

    // Config files are small and never change at runtime, so read them once
    val interests: InterestsFile by lazy { json.decodeFromString(readAsset("interests.json")) }
    val huntConfig: HuntConfig by lazy { json.decodeFromString(readAsset("hunt_config.json")) }
}
