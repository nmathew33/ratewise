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

    @Test
    fun transportFailureNeverCountsAsACompleteResponseEvenWithOnlyUsd() = runTest {
        source.currencies = listOf(Currency("USD"))
        source.beforeQuotes = { error("offline") }
        val repo = repository()
        assertEquals(null, repo.refresh().fetchedAt)
        assertTrue(store.saved.isEmpty())
        source.beforeQuotes = {}
        assertEquals(now, repo.refresh().fetchedAt)
    }

    @Test
    fun midnightDuringPersistenceRetryRequiresANewDownload() = runTest {
        val clock = MutableClock(now)
        var writes = 0
        val disk = object : RateStore {
            override suspend fun read(id: String) = Snapshot()
            override suspend fun write(id: String, snapshot: Snapshot) {
                writes++
                if (writes == 1) error("disk full")
                if (writes == 2) clock.time = now.plusSeconds(60)
            }
        }
        source.values += "JPY" to 150.toBigDecimal()
        val repo = RateRepository(source, clock, disk)
        repo.refresh()
        assertEquals(now.plusSeconds(60), repo.refresh().fetchedAt)
        assertEquals(2, source.quoteCalls)
    }

    @Test
    fun incompleteCoverageIsNeverPersisted() = runTest {
        val repo = repository()
        repo.catalog()
        assertEquals(source.values, repo.rates(codes) - "USD")
        assertEquals(emptyMap<String, Snapshot>(), store.saved)
    }

    @Test
    fun legacyAndIncompleteSnapshotsCannotClaimDailyCoverage() {
        val catalog = source.currencies.associateBy { it.code }
        val rates = (codes - "USD").associateWith { 1.toBigDecimal() }
        val full = Snapshot(source.id, catalog, rates, now)
        assertTrue(full.completeFor(source.id))
        assertFalse(full.completeFor("other"))
        assertFalse(full.copy(rates = rates - "EUR").completeFor(source.id))
        assertFalse(full.copy(rates = rates + ("EUR" to 0.toBigDecimal())).completeFor(source.id))
        assertFalse(full.copy(fetchedAt = null).completeFor(source.id))
    }

    private fun repository(seconds: Long = 0, zone: String = "UTC") =
        RateRepository(source, Clock.fixed(now.plusSeconds(seconds), ZoneId.of(zone)), store)

    @Test
    fun openingStartsBothDownloadsAndSharesPendingWorkWithOtherCallers() = runTest {
        source.values += "JPY" to 150.toBigDecimal()
        val gate = CompletableDeferred<Unit>()
        source.beforeCatalog = { gate.await() }
        source.beforeQuotes = { gate.await() }
        val repo = repository()
        val calls = List(3) { async { repo.catalog() } }
        testScheduler.runCurrent()
        assertEquals(1, source.catalogCalls)
        assertEquals(1, source.quoteCalls)
        assertTrue(store.saved.isEmpty())
        gate.complete(Unit)
        calls.awaitAll()
        assertEquals(now, store.saved.getValue(source.id).fetchedAt)
        val warm = repository(30, "Pacific/Auckland")
        assertEquals(codes, warm.catalog().keys)
        assertEquals(source.values, warm.rates(codes) - "USD")
        assertEquals(1, source.catalogCalls)
        assertEquals(1, source.quoteCalls)
        repository(60, "America/Chicago").catalog()
        assertEquals(2, source.catalogCalls)
        assertEquals(2, source.quoteCalls)
    }

    @Test
    fun cancellingPendingWorkAllowsANewAttempt() = runTest {
        source.beforeCatalog = { awaitCancellation() }
        val repo = repository()
        val pending = launch { repo.catalog() }
        testScheduler.runCurrent()
        pending.cancelAndJoin()
        source.beforeCatalog = {}
        assertEquals(codes, repo.catalog().keys)
        assertEquals(2, source.quoteCalls)
    }

    @Test
    fun unavailableStorageStillAllowsOneInMemoryDownload() = runTest {
        source.values += "JPY" to 150.toBigDecimal()
        val repo = RateRepository(source, store = object : RateStore {
            override suspend fun read(id: String): Snapshot = error("unreadable")
            override suspend fun write(id: String, snapshot: Snapshot) = error("full")
        })
        repeat(2) { assertEquals(codes, repo.catalog().keys) }
        assertEquals(1, source.quoteCalls)
        assertEquals(source.values, repo.rates(codes) - "USD")
    }

    @Test
    fun failedWriteRetriesOnlyOnForegroundAndProcessLossRequiresNewDownload() = runTest {
        source.values += "JPY" to 150.toBigDecimal()
        repository(-86400).catalog()
        val prior = store.saved[source.id]
        store.fail = true
        val repo = repository()
        repo.catalog()
        assertEquals(source.values, repo.rates(codes) - "USD")
        assertEquals(prior, store.saved[source.id])
        repository(1).catalog()
        assertEquals(3, source.quoteCalls)
        store.fail = false
        repo.rates(codes)
        assertEquals(prior, store.saved[source.id])
        repo.catalog()
        assertEquals(now, store.saved.getValue(source.id).fetchedAt)
        assertEquals(3, source.quoteCalls)
    }

    @Test
    fun midnightBetweenResponsesDiscardsBothAndNextDayConversionChecksAgain() = runTest {
        val clock = MutableClock(now)
        val repo = RateRepository(source, clock, store)
        source.values += "JPY" to 150.toBigDecimal()
        source.beforeQuotes = {
            if (source.quoteCalls == 1) {
                clock.time = now.plusSeconds(60)
                source.currencies = source.currencies.map { it.copy(name = "New " + it.code) }
            }
        }
        assertEquals("New EUR", repo.catalog()["EUR"]?.name)
        assertEquals(2, source.catalogCalls)
        assertEquals(2, source.quoteCalls)
        assertEquals(clock.time, store.saved[source.id]?.fetchedAt)
        clock.time = clock.time.plusSeconds(86400)
        assertEquals(source.values, repo.rates(codes) - "USD")
        assertEquals(3, source.quoteCalls)
        assertEquals(3, source.catalogCalls)
    }

    @Test
    fun partialAndFailedRefreshKeepOldChoicesWithoutMixingQuotesOrRetryingOnEdits() = runTest {
        source.values += "JPY" to 150.toBigDecimal()
        repository(-86400).catalog()
        val old = store.saved.getValue(source.id)
        source.values = mapOf("ARS" to 999.toBigDecimal(), "JPY" to 0.toBigDecimal(),
            "BTC" to 1.toBigDecimal(), "USD" to 2.toBigDecimal())
        val repo = repository()
        assertEquals(codes, repo.catalog().keys)
        repeat(100) {
            assertEquals(mapOf("USD" to 1.toBigDecimal(), "ARS" to 999.toBigDecimal()), repo.rates(codes))
        }
        assertEquals(2, source.quoteCalls)
        source.beforeCatalog = { error("offline") }
        assertEquals(codes, repo.catalog().keys)
        assertEquals(setOf("USD"), repo.rates(codes).keys)
        assertEquals(codes, repository().catalog().keys)
        assertEquals(old, store.saved[source.id])
        source.beforeCatalog = {}
        source.values = old.rates
        assertEquals(now, repo.refresh().fetchedAt)
        assertEquals(5, source.catalogCalls)
        assertEquals(5, source.quoteCalls)
    }
}

internal class MutableClock(var time: Instant) : Clock() {
    override fun instant() = time
    override fun getZone() = java.time.ZoneOffset.UTC
    override fun withZone(zone: ZoneId) = this
}
