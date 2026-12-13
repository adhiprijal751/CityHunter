package com.example.cityhunter.domain

import com.example.cityhunter.data.local.PlaceEntity
import com.example.cityhunter.data.local.VerificationMethod
import javax.inject.Inject

// --- What the player offers as proof that they are at a stop ---
sealed interface VerificationEvidence {
    data class Location(val position: LatLon) : VerificationEvidence
    // Later: data class Photo(val uri: String, val labels: Map<String, Float>) : VerificationEvidence
}

// --- One verifier per proof method. GPS now; an ML Kit PhotoVerifier slots in later ---
interface StopVerifier {
    val method: String
    fun isVerified(place: PlaceEntity, evidence: VerificationEvidence): Boolean
}

class GpsVerifier @Inject constructor() : StopVerifier {
    override val method: String = VerificationMethod.GPS

    override fun isVerified(place: PlaceEntity, evidence: VerificationEvidence): Boolean {
        if (evidence !is VerificationEvidence.Location) return false
        val distance = distanceMeters(evidence.position.lat, evidence.position.lon, place.lat, place.lon)
        return distance <= place.unlockRadiusMeters
    }
}
