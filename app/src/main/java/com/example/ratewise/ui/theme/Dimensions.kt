package com.example.ratewise.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class Dimensions(val controlInset: Dp = 16.dp)

internal val LocalDimensions = staticCompositionLocalOf { Dimensions() }
