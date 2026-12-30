package com.example.ratewise.rates

import java.math.BigDecimal
import java.time.Clock
import java.time.ZoneOffset
import java.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class RateRepository(
    private val source: CurrencySource,
    private val clock: Clock = Clock.systemUTC(),
    private val store: RateStore? = null
) {
    private var memory: Snapshot? = null
    private var dirty = false

    private fun fresh(time: Instant) =
        time.atOffset(ZoneOffset.UTC).toLocalDate() == clock.instant().atOffset(ZoneOffset.UTC).toLocalDate()

    private suspend fun snapshot(): Snapshot {
        memory?.let { return it }
        val stored = attempt { store?.read(source.id) } ?: Snapshot()
        return (stored.takeIf { it.catalog?.sourceId == source.id }?.copy(
            rates = stored.rates.filterValues { it.sourceId == source.id }
        ) ?: Snapshot()).also { memory = it }
    }

    private suspend fun save(next: Snapshot) {
        if (memory != next) dirty = true
        memory = next
        if (dirty && store != null && next.catalog != null) {
            dirty = attempt { store.write(source.id, next) } == null
        }
    }

    fun catalogIsCurrent() = memory?.catalog?.let { fresh(it.fetchedAt) } == true

    private val lock = Mutex()
    private var loadingCatalog: Deferred<Map<String, Currency>>? = null
    private val loadingRates = mutableMapOf<String, Deferred<Unit>>()

    suspend fun catalog(): Map<String, Currency> = coroutineScope {
        val request = lock.withLock {
            val cached = snapshot().catalog
            if (cached != null && fresh(cached.fetchedAt)) {
                save(snapshot())
                return@coroutineScope cached.currencies
            }
            loadingCatalog ?: async(start = CoroutineStart.LAZY) {
                try {
                    val currencies = attempt { source.catalog() }
                    if (currencies == null || "USD" !in currencies) return@async cached?.currencies.orEmpty()
                    val catalog = Catalog(source.id, currencies, clock.instant())
                    lock.withLock { save(snapshot().copy(catalog = catalog)) }
                    currencies
                } finally {
                    withContext(NonCancellable) { lock.withLock { loadingCatalog = null } }
                }
            }.also { loadingCatalog = it }
        }
        request.await()
    }

    suspend fun rates(codes: Set<String>): Map<String, BigDecimal> = coroutineScope {
        val requests = lock.withLock {
            val cached = snapshot().rates
            val missing = (codes - "USD").filterNot { code ->
                code in loadingRates || cached[code]?.let { fresh(it.fetchedAt) } == true
            }.toSet()
            if (missing.isNotEmpty()) {
                val request = async(start = CoroutineStart.LAZY) { fetch(missing) }
                missing.forEach { loadingRates[it] = request }
                request.start()
            }
            codes.mapNotNull { loadingRates[it] }.distinct()
        }
        requests.awaitAll()
        lock.withLock {
            val latest = snapshot()
            if (requests.isEmpty()) save(latest)
            latest.rates.filter { (code, rate) -> code in codes && fresh(rate.fetchedAt) }
                .mapValues { (_, rate) -> rate.value } + ("USD" to BigDecimal.ONE)
        }
    }

    private suspend fun fetch(missing: Set<String>) {
        try {
            val values = attempt { source.quotes(missing) }.orEmpty()
            val fetched = clock.instant()
            val updates = values.filter { (code, value) -> code in missing && value.signum() > 0 }
                .mapValues { (code, value) -> Rate(source.id, code, value, fetched) }
            lock.withLock {
                val latest = snapshot()
                save(latest.copy(rates = latest.rates + updates))
            }
        } finally {
            withContext(NonCancellable) { lock.withLock { missing.forEach { loadingRates.remove(it) } } }
        }
    }

    private suspend fun <T> attempt(block: suspend () -> T): T? = try {
        block()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }
}
