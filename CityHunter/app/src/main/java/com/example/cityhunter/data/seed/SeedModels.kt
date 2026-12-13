package com.example.cityhunter.data.seed

import kotlinx.serialization.Serializable

// --- Models that match the JSON files in assets/ (field names are the same as the JSON keys) ---

@Serializable
data class SeedCity(
    val id: String,
    val name: String,
    val country: String,
    val code: String,
    val lat: Double,
    val lon: Double
)

@Serializable
data class SeedPlace(
    val id: Long, // Wikipedia page id
    val cityId: String,
    val name: String,
    val lat: Double,
    val lon: Double,
    val description: String,
    val imageUrl: String? = null,
    val wikiUrl: String,
    val interests: List<String>,
    val visitMinutes: Int,
    val unlockRadiusMeters: Int,
    val riddle: String,
    val photoChallenge: String,
    val mlKitLabels: List<String> = emptyList(),
    val funFact: String,
    val hints: List<String> = emptyList() // not in the data yet; add "hints": [...] to places.json later
)

@Serializable
data class Interest(val id: String, val label: String, val icon: String? = null, val keywords: List<String> = emptyList())

@Serializable
data class InterestsFile(val interests: List<Interest>, val excludeKeywords: List<String> = emptyList())

@Serializable
data class TimeOption(val id: String, val label: String, val minutes: Int, val maxStops: Int)

@Serializable
data class Scoring(
    val unlock: Int,
    val riddleModeUnlock: Int = 75,
    val photoVerified: Int,
    val photoHonorSystem: Int,
    val hintPenalty: Int,
    val huntCompleteBonus: Int
)

@Serializable
data class Badge(
    val id: String,
    val name: String,
    val description: String,
    val type: String,
    val count: Int,
    val interest: String? = null,
    val timeOption: String? = null
)

@Serializable
data class HuntConfig(
    val timeOptions: List<TimeOption>,
    val defaultUnlockRadiusMeters: Int,
    val walkingMetersPerMinute: Int,
    val mlKitMinConfidence: Float,
    val scoring: Scoring,
    val badges: List<Badge>,
    val placeLabels: List<String>
)
