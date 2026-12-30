package com.example.ratewise.ui

import android.content.res.Configuration
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.ratewise.ui.theme.RatewiseTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SelectorTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun systemThemeSwitchUsesRatewiseColorsRegardlessOfWallpaper() {
        val nightMode = mutableStateOf(Configuration.UI_MODE_NIGHT_NO)
        var ink = Color.Unspecified
        var surface = Color.Unspecified
        compose.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or nightMode.value
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                RatewiseTheme {
                    val colors = MaterialTheme.colorScheme
                    SideEffect {
                        ink = colors.onSurface
                        surface = colors.surface
                    }
                }
            }
        }

        compose.runOnIdle {
            assertEquals("Light Ink", Color(0xFF202633), ink)
            assertEquals("Light Surface", Color.White, surface)
            nightMode.value = Configuration.UI_MODE_NIGHT_YES
        }
        compose.runOnIdle {
            assertEquals("Dark Ink", Color(0xFFF5F7FA), ink)
            assertEquals("Dark Surface", Color(0xFF242834), surface)
        }
    }
}
