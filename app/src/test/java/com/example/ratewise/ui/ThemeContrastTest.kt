package com.example.ratewise.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.ratewise.ui.theme.DarkColorScheme
import com.example.ratewise.ui.theme.DarkDisabled
import com.example.ratewise.ui.theme.LightColorScheme
import com.example.ratewise.ui.theme.LightDisabled
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeContrastTest {
    @Test
    fun `light backgrounds use the documented colors`() {
        assertEquals("Light Canvas", Color(0xFFF4F7F8), LightColorScheme.background)
        assertEquals("Light Surface", Color.White, LightColorScheme.surface)
        assertEquals("Light Selected fill", Color(0xFFD9F4F3), LightColorScheme.secondaryContainer)
    }

    @Test
    fun `dark backgrounds use the documented colors`() {
        assertEquals("Dark Canvas", Color(0xFF1B202B), DarkColorScheme.background)
        assertEquals("Dark Surface", Color(0xFF242834), DarkColorScheme.surface)
        assertEquals("Dark Selected fill", Color(0xFF193E43), DarkColorScheme.secondaryContainer)
    }

    @Test
    fun `light Ink meets text contrast on all three backgrounds`() {
        val colors = LightColorScheme
        val foreground = colors.onSurface
        assertEquals("Light Ink", Color(0xFF202633), foreground)
        assertContrastOnAllBackgrounds("Light Ink", foreground, colors, 4.5)
    }

    @Test
    fun `light Muted meets text contrast on all three backgrounds`() {
        val colors = LightColorScheme
        val foreground = colors.onSurfaceVariant
        assertEquals("Light Muted", Color(0xFF4D5A67), foreground)
        assertContrastOnAllBackgrounds("Light Muted", foreground, colors, 4.5)
    }

    @Test
    fun `light Accent meets indicator contrast on all three backgrounds`() {
        val colors = LightColorScheme
        val foreground = colors.primary
        assertEquals("Light Accent", Color(0xFF006D70), foreground)
        assertContrastOnAllBackgrounds("Light Accent", foreground, colors, 3.0)
    }

    @Test
    fun `light Outline meets indicator contrast on all three backgrounds`() {
        val colors = LightColorScheme
        val foreground = colors.outline
        assertEquals("Light Outline", Color(0xFF677884), foreground)
        assertContrastOnAllBackgrounds("Light Outline", foreground, colors, 3.0)
    }

    @Test
    fun `light Disabled meets text contrast on all three backgrounds`() {
        val colors = LightColorScheme
        val foreground = LightDisabled
        assertEquals("Light Disabled", Color(0xFF596774), foreground)
        assertContrastOnAllBackgrounds("Light Disabled", foreground, colors, 4.5)
    }

    @Test
    fun `dark Ink meets text contrast on all three backgrounds`() {
        val colors = DarkColorScheme
        val foreground = colors.onSurface
        assertEquals("Dark Ink", Color(0xFFF5F7FA), foreground)
        assertContrastOnAllBackgrounds("Dark Ink", foreground, colors, 4.5)
    }

    @Test
    fun `dark Muted meets text contrast on all three backgrounds`() {
        val colors = DarkColorScheme
        val foreground = colors.onSurfaceVariant
        assertEquals("Dark Muted", Color(0xFFC0CAD4), foreground)
        assertContrastOnAllBackgrounds("Dark Muted", foreground, colors, 4.5)
    }

    @Test
    fun `dark Accent meets indicator contrast on all three backgrounds`() {
        val colors = DarkColorScheme
        val foreground = colors.primary
        assertEquals("Dark Accent", Color(0xFF59D2D5), foreground)
        assertContrastOnAllBackgrounds("Dark Accent", foreground, colors, 3.0)
    }

    @Test
    fun `dark Outline meets indicator contrast on all three backgrounds`() {
        val colors = DarkColorScheme
        val foreground = colors.outline
        assertEquals("Dark Outline", Color(0xFF90A0B2), foreground)
        assertContrastOnAllBackgrounds("Dark Outline", foreground, colors, 3.0)
    }

    @Test
    fun `dark Disabled meets text contrast on all three backgrounds`() {
        val colors = DarkColorScheme
        val foreground = DarkDisabled
        assertEquals("Dark Disabled", Color(0xFFA5B1C0), foreground)
        assertContrastOnAllBackgrounds("Dark Disabled", foreground, colors, 4.5)
    }

    private fun assertContrastOnAllBackgrounds(
        role: String,
        foreground: Color,
        colors: ColorScheme,
        minimum: Double
    ) {
        assertContrast("$role on Canvas", foreground, colors.background, minimum)
        assertContrast("$role on Surface", foreground, colors.surface, minimum)
        assertContrast("$role on Selected fill", foreground, colors.secondaryContainer, minimum)
    }

    private fun assertContrast(pair: String, foreground: Color, background: Color, minimum: Double) {
        val first = foreground.luminance() + 0.05
        val second = background.luminance() + 0.05
        val contrast = maxOf(first, second) / minOf(first, second)
        assertTrue("$pair expected at least $minimum:1, observed $contrast:1", contrast >= minimum)
    }
}
