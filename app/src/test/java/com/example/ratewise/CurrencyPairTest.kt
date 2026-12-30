package com.example.ratewise

import org.junit.Assert.assertEquals
import org.junit.Test

class CurrencyPairTest {
    @Test
    fun choosingLowerCurrencyLeavesUpperEmpty() {
        assertEquals(CurrencyPair(second = Currency.EUR), CurrencyPair().select(Position.Second, Currency.EUR))
    }

    @Test
    fun choosingUpperCurrencyLeavesLowerEmpty() {
        assertEquals(CurrencyPair(first = Currency.USD), CurrencyPair().select(Position.First, Currency.USD))
    }

    @Test
    fun allSixDistinctPairsCanBeChosenInEitherOrder() {
        for (first in Currency.entries) for (second in Currency.entries) {
            if (first == second) continue
            val expected = CurrencyPair(first, second)
            assertEquals("Upper first", expected, CurrencyPair().select(Position.First, first).select(Position.Second, second))
            assertEquals("Lower first", expected, CurrencyPair().select(Position.Second, second).select(Position.First, first))
        }
    }

    @Test
    fun choosingTheOppositeCurrencyPreservesBothSelections() {
        val pair = CurrencyPair(Currency.USD, Currency.ARS)
        assertEquals(pair, pair.select(Position.First, Currency.ARS))
        assertEquals(pair, pair.select(Position.Second, Currency.USD))
    }

    @Test
    fun replacingFirstReleasesItsPreviousCurrencyAndReselectionPreservesThePair() {
        val updated = CurrencyPair(Currency.USD, Currency.ARS).select(Position.First, Currency.EUR)
        assertEquals(CurrencyPair(Currency.EUR, Currency.ARS), updated)
        assertEquals(true, updated.isAvailable(Position.Second, Currency.USD))
        assertEquals(false, updated.isAvailable(Position.Second, Currency.EUR))
        assertEquals(updated, updated.select(Position.First, Currency.EUR))
    }

    @Test
    fun replacingSecondReleasesItsPreviousCurrencyAndReselectionPreservesThePair() {
        val updated = CurrencyPair(Currency.USD, Currency.ARS).select(Position.Second, Currency.EUR)
        assertEquals(CurrencyPair(Currency.USD, Currency.EUR), updated)
        assertEquals(true, updated.isAvailable(Position.First, Currency.ARS))
        assertEquals(false, updated.isAvailable(Position.First, Currency.EUR))
        assertEquals(updated, updated.select(Position.Second, Currency.EUR))
    }

    @Test
    fun validCodesRestoreEmptyPartialAndCompletePairsInPositionOrder() {
        assertEquals(CurrencyPair(second = Currency.EUR), CurrencyPair.restore(null, "EUR"))
        assertEquals(CurrencyPair(first = Currency.USD), CurrencyPair.restore("USD", null))
        assertEquals(CurrencyPair(Currency.USD, Currency.ARS), CurrencyPair.restore("USD", "ARS"))
        assertEquals(CurrencyPair(), CurrencyPair.restore(null, null))
    }

    @Test
    fun anUnknownCodeInEitherPositionClearsTheEntirePair() {
        assertEquals(CurrencyPair(), CurrencyPair.restore("XYZ", "ARS"))
        assertEquals(CurrencyPair(), CurrencyPair.restore("USD", "XYZ"))
    }

    @Test
    fun restoringDuplicateCodesClearsBothPositions() {
        assertEquals(CurrencyPair(), CurrencyPair.restore("USD", "USD"))
    }
}
