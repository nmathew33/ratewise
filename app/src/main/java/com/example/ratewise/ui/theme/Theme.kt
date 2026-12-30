package com.example.ratewise.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LocalDisabled = staticCompositionLocalOf { LightDisabled }

internal val DarkColorScheme = darkColorScheme(
    outline = DarkOutline,
    primary = DarkAccent,
    onSurfaceVariant = DarkMuted,
    onSurface = DarkInk,
    secondaryContainer = DarkSelectedFill,
    background = DarkCanvas,
    surface = DarkSurface,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

internal val LightColorScheme = lightColorScheme(
    outline = LightOutline,
    primary = LightAccent,
    onSurfaceVariant = LightMuted,
    secondaryContainer = LightSelectedFill,
    onSurface = LightInk,
    surface = LightSurface,
    background = LightCanvas,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun RatewiseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dimensions: Dimensions = Dimensions(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalDimensions provides dimensions,
        LocalDisabled provides if (darkTheme) DarkDisabled else LightDisabled
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            content = content
        )
    }
}

object RatewiseTheme {
    val disabled: Color
        @Composable get() = LocalDisabled.current

    val dimensions: Dimensions
        @Composable get() = LocalDimensions.current
}
