package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val BikeRaceColorScheme = darkColorScheme(
    primary = ArcadeGoldBottom,
    onPrimary = CobaltDeep,
    secondary = CobaltBright,
    onSecondary = TextLight,
    tertiary = EmeraldBottom,
    background = CobaltDeep,
    onBackground = TextLight,
    surface = SurfaceCardBlue,
    onSurface = TextLight,
    error = CrimsonBottom,
    onError = TextLight
)

@Composable
fun BikeRaceTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BikeRaceColorScheme,
        typography = Typography,
        content = content
    )
}
