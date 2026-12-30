package com.example.ratewise.rates

import com.example.ratewise.Conversion
import com.example.ratewise.CurrencyPair
import com.example.ratewise.Position
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SourceIsolationTest {
    @Test
    fun eachProviderReusesOnlyItsOwnCatalogAndUsdQuotes() = runTest {
        val store = MemoryStore()
        val clock = Clock.fixed(Instant.EPOCH, ZoneOffset.UTC)
        val edit = Conversion(CurrencyPair("USD", "EUR"), Position.Second, "10")
        val sources = listOf("0.80", "0.50").mapIndexed { index, quote ->
            FixedSource("provider-$index", listOf(Currency("USD"), Currency("EUR", "Euro $index")),
                mapOf("EUR" to quote.toBigDecimal()))
        }
        repeat(2) {
            sources.forEachIndexed { index, source ->
                val repo = RateRepository(source, clock, store)
                assertEquals("Euro $index", repo.catalog()["EUR"]?.name)
                val result = edit.calculate(Locale.US, repo.rates(setOf("EUR", "USD"))) { 2 }
                assertEquals(listOf("12.50", "20.00")[index], result.result)
                assertEquals(1, source.requests.size)
                assertEquals(1, source.catalogCalls)
            }
        }
        assertEquals(sources.map { it.id }.toSet(), store.saved.keys)
    }
}
