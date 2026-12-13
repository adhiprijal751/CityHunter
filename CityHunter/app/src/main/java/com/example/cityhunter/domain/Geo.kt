package com.example.cityhunter.domain

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class LatLon(val lat: Double, val lon: Double)

// --- Great-circle distance (haversine) in meters ---
fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    return 2 * 6_371_000 * asin(sqrt(a))
}

// --- 640.0 -> "640 m", 2345.0 -> "2.3 km" ---
fun formatDistance(meters: Double): String =
    if (meters < 1000) "${meters.roundToInt()} m" else "${(meters / 100).roundToInt() / 10.0} km"
