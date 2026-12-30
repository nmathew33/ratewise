package com.example.ratewise

import org.junit.Assert.assertEquals
import org.junit.Test

class CurrencyPairTest {
    private val catalog = setOf("USD", "ARS", "EUR", "JPY")

    @Test
    fun restoringYenFromTheSuppliedCatalogKeepsBothCodes() {
        val restored = CurrencyPair.restore("JPY", "EUR", setOf("JPY", "EUR"))
        assertEquals("JPY", restored.first)
        assertEquals("EUR", restored.second)
    }

    @Test
    fun choosingLowerCurrencyLeavesUpperEmpty() {
        assertEquals(CurrencyPair(second = "EUR"), CurrencyPair().select(Position.Second, "EUR"))
    }

    @Test
    fun choosingUpperCurrencyLeavesLowerEmpty() {
        assertEquals(CurrencyPair(first = "USD"), CurrencyPair().select(Position.First, "USD"))
    }

    @Test
    fun allDistinctPairsCanBeChosenInEitherOrder() {
        for (first in catalog) for (second in catalog) {
            if (first == second) continue
            val expected = CurrencyPair(first, second)
            assertEquals("Upper first", expected, CurrencyPair().select(Position.First, first).select(Position.Second, second))
            assertEquals("Lower first", expected, CurrencyPair().select(Position.Second, second).select(Position.First, first))
        }
    }

    @Test
    fun choosingTheOppositeCurrencyPreservesBothSelections() {
        val pair = CurrencyPair("USD", "ARS")
        assertEquals(pair, pair.select(Position.First, "ARS"))
        assertEquals(pair, pair.select(Position.Second, "USD"))
    }

    @Test
    fun replacingFirstReleasesItsPreviousCurrencyAndReselectionPreservesThePair() {
        val updated = CurrencyPair("USD", "ARS").select(Position.First, "EUR")
        assertEquals(CurrencyPair("EUR", "ARS"), updated)
        assertEquals(true, updated.isAvailable(Position.Second, "USD"))
        assertEquals(false, updated.isAvailable(Position.Second, "EUR"))
        assertEquals(updated, updated.select(Position.First, "EUR"))
    }

    @Test
    fun replacingSecondReleasesItsPreviousCurrencyAndReselectionPreservesThePair() {
        val updated = CurrencyPair("USD", "ARS").select(Position.Second, "EUR")
        assertEquals(CurrencyPair("USD", "EUR"), updated)
        assertEquals(true, updated.isAvailable(Position.First, "ARS"))
        assertEquals(false, updated.isAvailable(Position.First, "EUR"))
        assertEquals(updated, updated.select(Position.Second, "EUR"))
    }

    @Test
    fun validCodesRestoreEmptyPartialAndCompletePairsInPositionOrder() {
        assertEquals(CurrencyPair(second = "EUR"), CurrencyPair.restore(null, "EUR", catalog))
        assertEquals(CurrencyPair(first = "USD"), CurrencyPair.restore("USD", null, catalog))
        assertEquals(CurrencyPair("USD", "ARS"), CurrencyPair.restore("USD", "ARS", catalog))
        assertEquals(CurrencyPair(), CurrencyPair.restore(null, null, catalog))
    }

    @Test
    fun anUnknownCodeInEitherPositionClearsTheEntirePair() {
        assertEquals(CurrencyPair(), CurrencyPair.restore("XYZ", "ARS", catalog))
        assertEquals(CurrencyPair(), CurrencyPair.restore("USD", "XYZ", catalog))
    }

    @Test
    fun restoringDuplicateCodesClearsBothPositions() {
        assertEquals(CurrencyPair(), CurrencyPair.restore("USD", "USD", catalog))
    }
}
