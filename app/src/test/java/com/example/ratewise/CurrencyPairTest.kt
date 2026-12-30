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
}
