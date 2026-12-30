package com.example.ratewise.rates

import java.math.BigDecimal
import java.time.Clock
import java.time.ZoneOffset
import java.time.Instant
import kotlinx.coroutines.CancellationException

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

    suspend fun catalog(): Map<String, Currency> {
        val old = snapshot()
        val cached = old.catalog
        if (cached != null && fresh(cached.fetchedAt)) {
            save(old)
            return cached.currencies
        }
        val currencies = attempt { source.catalog() }
        if (currencies == null || "USD" !in currencies) return cached?.currencies.orEmpty()
        save(old.copy(catalog = Catalog(source.id, currencies, clock.instant())))
        return currencies
    }

    suspend fun rates(codes: Set<String>): Map<String, BigDecimal> {
        val old = snapshot()
        val missing = (codes - "USD").filterNot { old.rates[it]?.let { rate -> fresh(rate.fetchedAt) } == true }.toSet()
        val values: Map<String, BigDecimal> = if (missing.isEmpty()) emptyMap() else attempt { source.quotes(missing) }.orEmpty()
        val fetched = clock.instant()
        val rates: Map<String, Rate> = old.rates + values.filter { (code, value) -> code in missing && value.signum() > 0 }
            .mapValues { (code, value) -> Rate(source.id, code, value, fetched) }
        save(old.copy(rates = rates))
        return rates.filter { (code, rate) -> code in codes && fresh(rate.fetchedAt) }
            .mapValues { (_, rate) -> rate.value } + ("USD" to BigDecimal.ONE)
    }

    private suspend fun <T> attempt(block: suspend () -> T): T? = try {
        block()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }
}
