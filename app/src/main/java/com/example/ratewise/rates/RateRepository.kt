package com.example.ratewise.rates

import java.math.BigDecimal
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class RateRepository(
    private val source: CurrencySource,
    clock: Clock = Clock.systemUTC(),
    private val store: RateStore? = null
) {
    private val utc = clock.withZone(ZoneOffset.UTC)
    private fun today() = LocalDate.now(utc)
    private var memory = Snapshot()
    private var dirty = false
    private var checkedDay: LocalDate? = null
    private var pending: Deferred<Snapshot>? = null

    fun catalogIsCurrent() = checkedDay == today()

    private fun Snapshot.current() = completeFor(source.id) &&
        fetchedAt?.atOffset(ZoneOffset.UTC)?.toLocalDate() == today()

    suspend fun catalog() = refresh().currencies

    suspend fun refresh(onCached: (Map<String, Currency>) -> Unit = {}): Snapshot = coroutineScope {
        val work = synchronized(this@RateRepository) {
            pending?.takeUnless { it.isCompleted } ?: async(start = CoroutineStart.LAZY) {
                load(onCached)
            }.also { next ->
                pending = next
                next.invokeOnCompletion {
                    synchronized(this@RateRepository) {
                        if (pending === next) pending = null
                    }
                }
            }
        }
        work.await()
    }

    private suspend fun load(onCached: (Map<String, Currency>) -> Unit): Snapshot {
        if (memory.current()) {
            persist()
            if (memory.current()) return memory
        }
        val stored = attempt { store?.read(source.id) }
        if (stored != null && stored.current()) {
            memory = stored
            dirty = false
            checkedDay = stored.fetchedAt?.atOffset(ZoneOffset.UTC)?.toLocalDate()
            return stored
        }
        val fallback = memory.currencies.takeIf { it.isNotEmpty() }
            ?: stored?.takeIf { it.sourceId == source.id && it.currencies.validCatalog() }?.currencies.orEmpty()
        if (fallback.isNotEmpty()) onCached(fallback)
        while (true) {
            val start = today()
            val downloaded = download()
            if (today() != start) continue
            dirty = downloaded.completeFor(source.id)
            memory = if (downloaded.currencies.isEmpty()) Snapshot(source.id, fallback) else downloaded
            checkedDay = start
            persist()
            if (today() == start) return memory
        }
    }

    private suspend fun download() = coroutineScope {
        val catalog = async { attempt { source.catalog() } }
        val quotes = async { attempt { source.quotes() } }
        val currencies = catalog.await()?.takeIf { it.validCatalog() }.orEmpty()
        val response = quotes.await() ?: return@coroutineScope Snapshot(source.id, currencies)
        val values = response.filter { (code, value) ->
            code != "USD" && code in currencies && value.signum() > 0
        }
        val snapshot = Snapshot(source.id, currencies, values, utc.instant())
        if (snapshot.completeFor(source.id)) snapshot else snapshot.copy(fetchedAt = null)
    }

    private suspend fun persist() {
        if (dirty && store != null) dirty = attempt { store.write(source.id, memory) } == null
    }

    suspend fun rates(codes: Set<String>): Map<String, BigDecimal> {
        if (!catalogIsCurrent()) refresh()
        return memory.rates.filterKeys { it in codes } + ("USD" to BigDecimal.ONE)
    }

    private suspend fun <T> attempt(block: suspend () -> T): T? = try {
        block()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }
}
