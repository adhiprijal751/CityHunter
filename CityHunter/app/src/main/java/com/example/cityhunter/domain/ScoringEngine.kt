package com.example.cityhunter.domain

import com.example.cityhunter.data.local.HuntMode
import com.example.cityhunter.data.local.VerificationMethod
import com.example.cityhunter.data.seed.SeedDataSource
import javax.inject.Inject
import javax.inject.Singleton

// --- All point values come from hunt_config.json; new point types only change this class ---
@Singleton
class ScoringEngine @Inject constructor(seedDataSource: SeedDataSource) {
    private val scoring = seedDataSource.huntConfig.scoring

    fun unlockPoints(mode: String): Int =
        if (mode == HuntMode.RIDDLE) scoring.riddleModeUnlock else scoring.unlock

    val huntCompleteBonus: Int get() = scoring.huntCompleteBonus

    // --- Ready for later features ---
    fun photoPoints(verification: String): Int = when (verification) {
        VerificationMethod.PHOTO_ML_KIT -> scoring.photoVerified
        VerificationMethod.PHOTO_HONOR -> scoring.photoHonorSystem
        else -> 0
    }

    fun hintPenalty(hintsUsed: Int): Int = scoring.hintPenalty * hintsUsed
}
