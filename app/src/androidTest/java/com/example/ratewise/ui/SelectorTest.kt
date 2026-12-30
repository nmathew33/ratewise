package com.example.ratewise.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ratewise.R
import com.example.ratewise.ui.components.LabeledSelector
import com.example.ratewise.ui.theme.Dimensions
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

    @Test
    fun overridingTheControlInsetMovesBothEdgesOfTheValueAndAction() {
        val override = mutableStateOf(false)
        compose.setContent {
            val dimensions = if (override.value) Dimensions(controlInset = 20.dp) else Dimensions()
            RatewiseTheme(dimensions = dimensions) {
                val inset = RatewiseTheme.dimensions.controlInset
                Column {
                    Box(Modifier.testTag("value").padding(horizontal = inset)) {
                        Text("USD", Modifier.testTag("valueText"))
                    }
                    Button(
                        onClick = {},
                        modifier = Modifier.testTag("action"),
                        contentPadding = PaddingValues(horizontal = inset)
                    ) {
                        Text("Choose", Modifier.testTag("actionText"))
                    }
                }
            }
        }
        assertInsets("value", 16.dp)
        assertInsets("action", 16.dp)
        compose.runOnIdle { override.value = true }
        assertInsets("value", 20.dp)
        assertInsets("action", 20.dp)
    }

    private fun assertInsets(tag: String, expected: Dp) {
        val outer = compose.onNodeWithTag(tag).getUnclippedBoundsInRoot()
        val inner = compose.onNodeWithTag("${tag}Text", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals("$tag left inset", expected.value, (inner.left - outer.left).value, 0.5f)
        assertEquals("$tag right inset", expected.value, (outer.right - inner.right).value, 0.5f)
    }

    @Test
    fun emptyToAnnouncesRoleAndPromptTogether() {
        compose.setContent {
            RatewiseTheme {
                LabeledSelector(
                    label = "To",
                    prompt = stringResource(R.string.select_currency),
                    choices = emptyList(),
                    selectedId = null,
                    expanded = false,
                    onOpen = {},
                    onDismiss = {},
                    onSelect = {}
                )
            }
        }
        compose.onNodeWithContentDescription("To, Select currency").assertExists()
    }
}
