package com.example.ratewise.ui

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.ratewise.ui.theme.Typography
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeTypographyTest {
    @Test
    fun `Label uses the specified type and scales with the user's font size`() {
        assertStyle("Label", Typography.labelMedium, 14.sp, 20.sp, FontWeight.Medium)
    }

    @Test
    fun `Title uses the specified type and scales with the user's font size`() {
        assertStyle("Title", Typography.titleLarge, 24.sp, 32.sp, FontWeight.SemiBold)
    }

    @Test
    fun `Value uses the specified type and scales with the user's font size`() {
        assertStyle("Value", Typography.bodyLarge, 18.sp, 26.sp, FontWeight.SemiBold)
    }

    @Test
    fun `Code uses the specified type and scales with the user's font size`() {
        assertStyle("Code", Typography.labelSmall, 14.sp, 20.sp, FontWeight.Medium)
    }

    @Test
    fun `Supporting uses the specified type and scales with the user's font size`() {
        assertStyle("Supporting", Typography.bodySmall, 14.sp, 20.sp, FontWeight.Normal)
    }

    private fun assertStyle(
        role: String,
        style: TextStyle,
        size: TextUnit,
        lineHeight: TextUnit,
        weight: FontWeight
    ) {
        assertEquals("$role size", size, style.fontSize)
        assertEquals("$role line height", lineHeight, style.lineHeight)
        assertEquals("$role weight", weight, style.fontWeight)
        assertEquals("$role font", FontFamily.SansSerif, style.fontFamily)
        val normal = with(Density(1f, 1f)) { style.fontSize.toPx() }
        val large = with(Density(1f, 2f)) { style.fontSize.toPx() }
        assertTrue("$role should grow at 2× font scale, observed $normal px to $large px", large > normal)
    }
}
