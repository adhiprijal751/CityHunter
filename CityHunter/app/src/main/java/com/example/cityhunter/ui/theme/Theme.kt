package com.example.cityhunter.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Sunset,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBCC),
    onPrimaryContainer = Color(0xFF3A0B00),
    secondary = Lagoon,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC8F2EC),
    onSecondaryContainer = Color(0xFF00201D),
    tertiary = Sunny,
    onTertiary = Ink,
    tertiaryContainer = Color(0xFFFFE8B0),
    onTertiaryContainer = Color(0xFF2A1F00),
    background = Cream,
    onBackground = Ink,
    surface = Cream,
    onSurface = Ink
)

private val DarkColors = darkColorScheme(
    primary = SunsetDark,
    secondary = LagoonDark,
    tertiary = SunnyDark,
    background = Night,
    surface = Night
)

// Extra-round corners for a friendly, game-like feel
private val PlayfulShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun CityHunterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Dynamic color is off on purpose so the brand colors always show
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        shapes = PlayfulShapes,
        content = content
    )
}
