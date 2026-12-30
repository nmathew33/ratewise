package com.example.ratewise.ui

import androidx.compose.ui.unit.dp
import com.example.ratewise.ui.theme.Dimensions
import org.junit.Assert.assertEquals
import org.junit.Test

class DimensionsTest {
    @Test
    fun `inline content separates text and indicators by 8 dp`() {
        assertEquals("inlineGap", 8.dp, Dimensions().inlineGap)
    }

    @Test
    fun `role labels sit 4 dp above values`() {
        assertEquals("labelGap", 4.dp, Dimensions().labelGap)
    }

    @Test
    fun `paired selectors are 12 dp apart`() {
        assertEquals("groupGap", 12.dp, Dimensions().groupGap)
    }

    @Test
    fun `page content has 20 dp insets`() {
        assertEquals("pageInset", 20.dp, Dimensions().pageInset)
    }
}
