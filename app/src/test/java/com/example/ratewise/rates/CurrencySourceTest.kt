package com.example.ratewise.rates

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Test

class CurrencySourceTest {
    @Test
    fun fixedSourceCountsCallsAndReturnsOnlyRequestedAvailableQuotesAfterRelease() = runTest {
        val gate = CompletableDeferred<Unit>()
        val currencies = listOf(Currency("USD"), Currency("JPY"), Currency("EUR"), Currency("ARS"))
        val source = FixedSource("fixture", currencies, mapOf("JPY" to 150.toBigDecimal(), "ARS" to 999.toBigDecimal())) {
            gate.await()
        }
        assertEquals("fixture", source.id)
        assertEquals(currencies.associateBy { it.code }, source.catalog())
        assertEquals(1, source.catalogCalls)
        val codes = setOf("EUR", "JPY")
        val result = async { source.quotes(codes) }
        yield()
        assertEquals(listOf(codes), source.requests)
        assertEquals(false, result.isCompleted)
        gate.complete(Unit)
        assertEquals(mapOf("JPY" to 150.toBigDecimal()), result.await())
    }
}
