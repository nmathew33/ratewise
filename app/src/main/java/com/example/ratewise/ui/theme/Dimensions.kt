package com.example.ratewise.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class Dimensions(
    val controlInset: Dp = 16.dp,
    val inlineGap: Dp = 8.dp,
    val labelGap: Dp = 4.dp,
    val groupGap: Dp = 12.dp,
    val pageInset: Dp = 20.dp,
    val controlRadius: Dp = 12.dp,
    val rowRadius: Dp = 8.dp,
    val boundary: Dp = 1.dp,
    val focusRing: Dp = 2.dp,
    val surfaceElevation: Dp = 0.dp,
    val menuElevation: Dp = 4.dp,
    val minimumTarget: Dp = 48.dp,
    val indicatorSize: Dp = 20.dp,
)

internal val LocalDimensions = staticCompositionLocalOf { Dimensions() }
