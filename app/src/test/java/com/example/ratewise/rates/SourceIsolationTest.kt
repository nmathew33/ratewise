package com.example.ratewise.rates

import com.example.ratewise.Conversion
import com.example.ratewise.CurrencyPair
import com.example.ratewise.Position
import java.time.Instant
import java.util.Locale
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SourceIsolationTest {
    @Test
    fun eachProviderReusesOnlyItsOwnCatalogAndUsdQuotes() = runTest {
        val store = MemoryStore()
        val clock = MutableClock(Instant.EPOCH)
        val edit = Conversion(CurrencyPair("USD", "EUR"), Position.Second, "10")
        val sources = listOf("0.80", "0.50").mapIndexed { index, quote ->
            FixedSource("provider-$index", listOf(Currency("USD"), Currency("EUR", "Euro $index")),
                mapOf("EUR" to quote.toBigDecimal()))
        }
        repeat(2) {
            sources.forEachIndexed { index, source ->
                clock.time = Instant.EPOCH.plusSeconds(index.toLong())
                val repo = RateRepository(source, clock, store)
                assertEquals("Euro $index", repo.catalog()["EUR"]?.name)
                val result = edit.calculate(Locale.US, repo.rates(setOf("EUR", "USD"))) { 2 }
                assertEquals(listOf("12.50", "20.00")[index], result.result)
                assertEquals(1, source.quoteCalls)
                assertEquals(1, source.catalogCalls)
            }
        }
        assertEquals(sources.map { it.id }.toSet(), store.saved.keys)
        assertEquals(Instant.EPOCH, store.saved["provider-0"]?.fetchedAt)
        val prior = store.saved["provider-1"]
        assertEquals(Instant.EPOCH.plusSeconds(1), prior?.fetchedAt)
        clock.time = clock.time.plusSeconds(86400)
        val first = RateRepository(sources.first(), clock, store)
        sources.first().beforeQuotes = { error("offline") }
        assertEquals(null, first.refresh().fetchedAt)
        sources.first().beforeQuotes = {}
        assertEquals(clock.time, first.refresh().fetchedAt)
        assertEquals(3, sources.first().quoteCalls)
        assertEquals(1, sources.last().quoteCalls)
        assertEquals(prior, store.saved["provider-1"])
    }
}
