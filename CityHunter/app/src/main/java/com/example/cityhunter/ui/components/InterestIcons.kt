package com.example.cityhunter.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Castle
import androidx.compose.material.icons.rounded.Church
import androidx.compose.material.icons.rounded.Interests
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.ui.graphics.vector.ImageVector

// --- Maps the "icon" name in interests.json to a Material icon ---
// New interest? Add one line in interests.json and one entry here.
object InterestIcons {
    private val byName: Map<String, ImageVector> = mapOf(
        "castle" to Icons.Rounded.Castle,
        "account_balance" to Icons.Rounded.AccountBalance,
        "palette" to Icons.Rounded.Palette,
        "park" to Icons.Rounded.Park,
        "restaurant" to Icons.Rounded.Restaurant,
        "theater_comedy" to Icons.Rounded.TheaterComedy,
        "church" to Icons.Rounded.Church,
        "auto_awesome" to Icons.Rounded.AutoAwesome
    )

    // Unknown names fall back to a generic icon instead of crashing
    fun forName(name: String?): ImageVector = byName[name] ?: Icons.Rounded.Interests
}
