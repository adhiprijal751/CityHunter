package com.example.cityhunter.domain

import com.example.cityhunter.data.local.PlaceEntity
import com.example.cityhunter.data.seed.TimeOption
import javax.inject.Inject

// --- Picks the stops for a hunt (from buildHunt() in the data package) ---
// Takes places matching the chosen interests first, falls back to other places if there aren't enough,
// always walks to the nearest unvisited stop, and stops at maxStops or when the time budget runs out.
class HuntBuilder @Inject constructor() {

    fun build(
        places: List<PlaceEntity>,
        interests: Set<String>,
        option: TimeOption,
        start: LatLon,
        walkingMetersPerMinute: Int
    ): List<PlaceEntity> {
        val matching = places.filter { place -> place.interests.any { it in interests } }
        val others = places.filter { it !in matching }
        val route = mutableListOf<PlaceEntity>()
        var lat = start.lat
        var lon = start.lon
        var minutesUsed = 0.0
        for (group in listOf(matching, others)) {
            val pool = group.toMutableList()
            while (route.size < option.maxStops && pool.isNotEmpty()) {
                val next = pool.minBy { distanceMeters(lat, lon, it.lat, it.lon) }
                val cost = distanceMeters(lat, lon, next.lat, next.lon) / walkingMetersPerMinute + next.visitMinutes
                if (route.isNotEmpty() && minutesUsed + cost > option.minutes) return route
                route += next
                pool -= next
                minutesUsed += cost
                lat = next.lat
                lon = next.lon
            }
        }
        return route
    }
}
