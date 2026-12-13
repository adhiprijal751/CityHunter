package com.example.cityhunter.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// --- Screen keys; @Serializable so the back stack survives rotation ---
@Serializable
data object AuthRoute : NavKey

@Serializable
data object HomeRoute : NavKey

@Serializable
data class HuntSetupRoute(val cityId: String) : NavKey

@Serializable
data class ActiveHuntRoute(val huntId: Long) : NavKey

@Serializable
data class StopDetailRoute(val huntId: Long, val placeId: Long) : NavKey

@Serializable
data class HuntCompleteRoute(val huntId: Long) : NavKey

@Serializable
data object LeaderboardRoute : NavKey
