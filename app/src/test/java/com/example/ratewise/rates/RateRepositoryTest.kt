package com.example.ratewise.rates

import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

internal class MemoryStore : RateStore {
    val saved = mutableMapOf<String, Snapshot>()
    var fail = false
    override suspend fun read(id: String) = saved[id] ?: Snapshot()
    override suspend fun write(id: String, snapshot: Snapshot) {
        check(!fail)
        saved[id] = snapshot
    }
}

class RateRepositoryTest {
    private val source = FixedSource("fixture", listOf("USD", "EUR", "ARS", "JPY").map { Currency(it) },
        mapOf("EUR" to "0.80".toBigDecimal(), "ARS" to 1000.toBigDecimal()))
    private val store = MemoryStore()
    private val now = Instant.parse("2026-12-30T23:59:00Z")
    private val codes = setOf("USD", "EUR", "ARS", "JPY")
    private fun repository(seconds: Long = 0, zone: String = "UTC") =
        RateRepository(source, Clock.fixed(now.plusSeconds(seconds), ZoneId.of(zone)), store)

    @Test
    fun restartUsesUtcRetrievalDayAndOnlyRefetchesMissingQuotes() = runTest {
        val cold = repository()
        val catalog = cold.catalog()
        val expected = source.values + ("USD" to 1.toBigDecimal())
        assertEquals(expected, cold.rates(codes))
        val warm = repository(30, "Pacific/Auckland")
        assertEquals(catalog, warm.catalog())
        assertEquals(expected, warm.rates(codes))
        assertEquals(1, source.catalogCalls)
        assertEquals(listOf(codes - "USD", setOf("JPY")), source.requests)
        val tomorrow = repository(60, "America/Chicago")
        source.beforeCatalog = { error("offline") }
        source.beforeQuotes = { error("offline") }
        assertEquals(catalog, tomorrow.catalog())
        assertEquals(setOf("USD"), tomorrow.rates(codes).keys)
        assertEquals(now, store.saved.getValue(source.id).rates.getValue("EUR").fetchedAt)
        source.beforeQuotes = {}
        assertEquals(expected, tomorrow.rates(codes))
        assertEquals(now.plusSeconds(60), store.saved.getValue(source.id).rates.getValue("EUR").fetchedAt)
    }

    @Test
    fun failedWritesKeepFreshValuesInMemoryAndRetryWithoutNetwork() = runTest {
        val repo = repository()
        store.fail = true
        repo.catalog()
        val rates = repo.rates(source.values.keys)
        store.fail = false
        assertEquals(rates, repo.rates(source.values.keys))
        assertEquals(1, source.requests.size)
        assertEquals(source.values.keys, store.saved.getValue(source.id).rates.keys)
    }

    @Test
    fun overlappingFetchesShareEachCodeAndMergeOutOfOrder() = runTest {
        val repo = repository()
        repo.catalog()
        val gate = CompletableDeferred<Unit>()
        source.beforeQuotes = { if (it == setOf("EUR")) gate.await() }
        val first = async { repo.rates(setOf("EUR")) }
        yield()
        val both = async { repo.rates(setOf("EUR", "ARS")) }
        yield()
        gate.complete(Unit)
        first.await()
        assertEquals(source.values, both.await() - "USD")
        assertEquals(listOf(setOf("EUR"), setOf("ARS")), source.requests)
        assertEquals(source.values.keys, store.saved.getValue(source.id).rates.keys)
    }
}
