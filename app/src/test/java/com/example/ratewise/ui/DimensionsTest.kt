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

    @Test
    fun `controls and menus use 12 dp corners`() {
        assertEquals("controlRadius", 12.dp, Dimensions().controlRadius)
    }

    @Test
    fun `choice rows use 8 dp corners`() {
        assertEquals("rowRadius", 8.dp, Dimensions().rowRadius)
    }

    @Test
    fun `resting controls use a 1 dp boundary`() {
        assertEquals("boundary", 1.dp, Dimensions().boundary)
    }

    @Test
    fun `focus indicators use a 2 dp outline`() {
        assertEquals("focusRing", 2.dp, Dimensions().focusRing)
    }

    @Test
    fun `resting selectors have no elevation`() {
        assertEquals("surfaceElevation", 0.dp, Dimensions().surfaceElevation)
    }

    @Test
    fun `menus rise 4 dp above selectors`() {
        assertEquals("menuElevation", 4.dp, Dimensions().menuElevation)
    }

    @Test
    fun `interactive targets are at least 48 dp`() {
        assertEquals("minimumTarget", 48.dp, Dimensions().minimumTarget)
    }

    @Test
    fun `indicators occupy 20 dp inside the target`() {
        assertEquals("indicatorSize", 20.dp, Dimensions().indicatorSize)
    }
}
