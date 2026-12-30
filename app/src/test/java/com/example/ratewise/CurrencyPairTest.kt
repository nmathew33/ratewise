package com.example.ratewise

import org.junit.Assert.assertEquals
import org.junit.Test

class CurrencyPairTest {
    @Test
    fun choosingToFirstLeavesFromEmpty() {
        assertEquals(CurrencyPair(to = Currency.EUR), CurrencyPair().select(Role.To, Currency.EUR))
    }

    @Test
    fun choosingFromFirstLeavesToEmpty() {
        assertEquals(CurrencyPair(from = Currency.USD), CurrencyPair().select(Role.From, Currency.USD))
    }

    @Test
    fun allSixDistinctPairsCanBeChosenInEitherOrder() {
        for (from in Currency.entries) for (to in Currency.entries) {
            if (from == to) continue
            val expected = CurrencyPair(from, to)
            assertEquals("From first", expected, CurrencyPair().select(Role.From, from).select(Role.To, to))
            assertEquals("To first", expected, CurrencyPair().select(Role.To, to).select(Role.From, from))
        }
    }

    @Test
    fun choosingTheOppositeCurrencyPreservesBothSelections() {
        val pair = CurrencyPair(Currency.USD, Currency.ARS)
        assertEquals(pair, pair.select(Role.From, Currency.ARS))
        assertEquals(pair, pair.select(Role.To, Currency.USD))
    }

    @Test
    fun replacingFromReleasesItsPreviousCurrencyAndReselectionPreservesThePair() {
        val updated = CurrencyPair(Currency.USD, Currency.ARS).select(Role.From, Currency.EUR)
        assertEquals(CurrencyPair(Currency.EUR, Currency.ARS), updated)
        assertEquals(true, updated.isAvailable(Role.To, Currency.USD))
        assertEquals(false, updated.isAvailable(Role.To, Currency.EUR))
        assertEquals(updated, updated.select(Role.From, Currency.EUR))
    }

    @Test
    fun replacingToReleasesItsPreviousCurrencyAndReselectionPreservesThePair() {
        val updated = CurrencyPair(Currency.USD, Currency.ARS).select(Role.To, Currency.EUR)
        assertEquals(CurrencyPair(Currency.USD, Currency.EUR), updated)
        assertEquals(true, updated.isAvailable(Role.From, Currency.ARS))
        assertEquals(false, updated.isAvailable(Role.From, Currency.EUR))
        assertEquals(updated, updated.select(Role.To, Currency.EUR))
    }

    @Test
    fun validCodesRestoreEmptyPartialAndCompletePairsInRoleOrder() {
        assertEquals(CurrencyPair(to = Currency.EUR), CurrencyPair.restore(null, "EUR"))
        assertEquals(CurrencyPair(from = Currency.USD), CurrencyPair.restore("USD", null))
        assertEquals(CurrencyPair(Currency.USD, Currency.ARS), CurrencyPair.restore("USD", "ARS"))
        assertEquals(CurrencyPair(), CurrencyPair.restore(null, null))
    }

    @Test
    fun anUnknownCodeInEitherRoleClearsTheEntirePair() {
        assertEquals(CurrencyPair(), CurrencyPair.restore("XYZ", "ARS"))
        assertEquals(CurrencyPair(), CurrencyPair.restore("USD", "XYZ"))
    }

    @Test
    fun restoringDuplicateCodesClearsBothRoles() {
        assertEquals(CurrencyPair(), CurrencyPair.restore("USD", "USD"))
    }
}
