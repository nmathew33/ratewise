package com.example.ratewise

import androidx.lifecycle.SavedStateHandle
import com.example.ratewise.rates.Currency
import com.example.ratewise.rates.FixedSource
import com.example.ratewise.rates.RateRepository
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ConversionViewModelTest {
    private val source = FixedSource(
        "fixture", listOf("USD", "EUR", "ARS").map { Currency(it) },
        mapOf("EUR" to "0.8".toBigDecimal(), "ARS" to 1000.toBigDecimal())
    )

    @Before fun setup() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun cleanup() = Dispatchers.resetMain()

    private fun editor(saved: SavedStateHandle = SavedStateHandle()) =
        ConversionViewModel(saved, RateRepository(source), Locale.US).apply { onStart() }

    @Test
    fun entryBeforeSelectionConvertsWhenBothCodesBecomeAvailable() {
        val model = editor()
        assertEquals(Conversion(), model.state.value.conversion)
        model.edit(Position.Second, "1")
        model.select(Position.Second, "ARS")
        model.open(Position.First)
        assertEquals(Position.First, model.state.value.conversion.open)
        model.select(Position.First, "EUR")
        assertEquals(null, model.state.value.conversion.open)
        assertEquals("0.00", model.state.value.conversion.result)
        assertEquals("1", model.state.value.conversion.display(Position.Second))
    }

    @Test
    fun recreationKeepsOnlyTheLastEditAndRecomputesWithNewQuotes() {
        for (position in Position.entries) {
            for (text in listOf("1", "5000.00", ".", "-1", "")) {
                val saved = SavedStateHandle()
                val model = editor(saved)
                val other = Position.entries.single { it != position }
                model.select(position, "ARS")
                model.select(other, "EUR")
                model.edit(other, "10")
                model.edit(position, text)
                model.open(other)
                source.values = source.values + ("EUR" to "0.50".toBigDecimal())
                val restored = editor(SavedStateHandle(saved.keys().associateWith { saved.get<Any>(it) }))
                    .state.value.conversion
                assertEquals(model.state.value.conversion.pair, restored.pair)
                assertEquals(null, restored.open)
                assertEquals(position, restored.edited)
                assertEquals(text, restored.display(position))
                val expected = when (text) {
                    "1" -> "0.00"
                    "5000.00" -> "2.50"
                    else -> ""
                }
                assertEquals(expected, restored.display(other))
                source.values = source.values + ("EUR" to "0.80".toBigDecimal())
            }
        }
    }

    @Test
    fun lateRepliesCannotReplaceClearedChangedOrReversedEdits() {
        for (action in listOf("clear", "reverse", "change")) {
            val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
            source.beforeQuotes = { error("initial outage") }
            val model = editor()
            source.beforeQuotes = { gate.await() }
            model.retry()
            model.select(Position.First, "USD")
            model.select(Position.Second, "EUR")
            model.edit(Position.First, "10")
            when (action) {
                "clear" -> model.edit(Position.First, "")
                "reverse" -> model.edit(Position.Second, "4")
                else -> model.select(Position.Second, "ARS")
            }
            gate.complete(Unit)
            val expected = when (action) {
                "clear" -> ""
                "reverse" -> "5.00"
                else -> "10000.00"
            }
            assertEquals(action, expected, model.state.value.conversion.result)
        }
    }

    @Test
    fun delayedCatalogRestoresLowerEditButAcceptsANewerEditDuringLoading() {
        val saved = SavedStateHandle()
        editor(saved).apply {
            select(Position.First, "EUR")
            select(Position.Second, "ARS")
            edit(Position.Second, "5000")
        }
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        source.beforeCatalog = { gate.await() }
        val model = editor(saved)
        assertEquals("5000", model.state.value.conversion.display(Position.Second))
        model.edit(Position.First, "1.00")
        gate.complete(Unit)
        assertEquals("1250.00", model.state.value.conversion.display(Position.Second))
    }

    @Test
    fun switchingProvidersRejectsLateQuotesAndCatalogs() {
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        source.beforeQuotes = { error("initial outage") }
        val model = editor()
        source.beforeQuotes = { gate.await() }
        model.retry()
        model.select(Position.First, "USD")
        model.select(Position.Second, "EUR")
        model.edit(Position.Second, "10")
        val other = FixedSource("other", listOf(Currency("USD"), Currency("EUR")),
            mapOf("EUR" to "0.50".toBigDecimal()))
        model.replaceRepository(RateRepository(other))
        assertEquals("20.00", model.state.value.conversion.result)
        gate.complete(Unit)
        assertEquals("20.00", model.state.value.conversion.result)
        val catalogGate = kotlinx.coroutines.CompletableDeferred<Unit>()
        source.beforeCatalog = { catalogGate.await() }
        model.replaceRepository(RateRepository(source))
        model.replaceRepository(RateRepository(other))
        catalogGate.complete(Unit)
        assertEquals(setOf("USD", "EUR"), model.state.value.currencies.keys)
        assertEquals("20.00", model.state.value.conversion.result)
        assertEquals(2, other.catalogCalls)
        assertEquals(2, other.quoteCalls)
        val missing = FixedSource("missing", listOf(Currency("USD"), Currency("JPY")), emptyMap())
        missing.beforeCatalog = { error("offline") }
        model.replaceRepository(RateRepository(missing))
        assertEquals(true, model.state.value.needsRetry)
        assertEquals(Status.Unavailable, model.state.value.conversion.status)
        assertEquals("", model.state.value.conversion.result)
        missing.beforeCatalog = {}
        model.retry()
        assertEquals(CurrencyPair("USD", null), model.state.value.conversion.pair)
        assertEquals("10", model.state.value.conversion.text)
    }

    @Test
    fun downloadsBeginOnlyOnStartAndRotationAndForegroundHaveDifferentRetryRules() {
        val clock = com.example.ratewise.rates.MutableClock(java.time.Instant.EPOCH)
        val store = com.example.ratewise.rates.MemoryStore()
        store.fail = true
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        source.beforeQuotes = { gate.await() }
        val model = ConversionViewModel(SavedStateHandle(), RateRepository(source, clock, store), Locale.US)
        assertEquals(0, source.catalogCalls)
        model.onStart()
        model.onStart()
        assertEquals(true, model.state.value.loadingCatalog)
        assertEquals(1, source.quoteCalls)
        gate.complete(Unit)
        model.onStart()
        store.fail = false
        clock.time = clock.time.plusSeconds(1)
        model.onBackground()
        model.onStart()
        assertEquals(java.time.Instant.EPOCH, store.saved[source.id]?.fetchedAt)
        assertEquals(1, source.catalogCalls)
        assertEquals(1, source.quoteCalls)
        clock.time = clock.time.plusSeconds(86400)
        source.values = source.values - "EUR"
        model.onBackground()
        model.onStart()
        model.onStart()
        assertEquals(2, source.quoteCalls)
        source.beforeCatalog = { error("offline") }
        model.onBackground()
        model.onStart()
        model.onStart()
        assertEquals(3, source.catalogCalls)
        assertEquals(3, source.quoteCalls)
        source.beforeCatalog = {}
        source.values += "EUR" to "0.80".toBigDecimal()
        model.onBackground()
        model.onStart()
        assertEquals(4, source.quoteCalls)
        val restart = ConversionViewModel(SavedStateHandle(), RateRepository(source, clock, store), Locale.US)
        restart.onStart()
        restart.select(Position.First, "ARS")
        restart.select(Position.Second, "EUR")
        restart.edit(Position.First, "5000")
        assertEquals("4.00", restart.state.value.conversion.result)
        assertEquals(4, source.quoteCalls)
    }

    @Test
    fun changingACachedSelectionDuringRestorationWinsOverSavedCodesAndRemovedChoices() {
        val store = com.example.ratewise.rates.MemoryStore()
        val clock = com.example.ratewise.rates.MutableClock(java.time.Instant.EPOCH)
        val saved = SavedStateHandle()
        ConversionViewModel(saved, RateRepository(source, clock, store), Locale.US).apply {
            onStart()
            select(Position.First, "EUR")
            select(Position.Second, "ARS")
            edit(Position.Second, "5000")
        }
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        clock.time = clock.time.plusSeconds(86400)
        source.beforeQuotes = { gate.await() }
        val model = ConversionViewModel(saved, RateRepository(source, clock, store), Locale.US)
        model.onStart()
        model.select(Position.First, "USD")
        model.edit(Position.Second, "3000.00")
        gate.complete(Unit)
        assertEquals(CurrencyPair("USD", "ARS"), model.state.value.conversion.pair)
        assertEquals("3.00", model.state.value.conversion.result)
        source.currencies = source.currencies.filterNot { it.code == "USD" || it.code == "ARS" } + Currency("USD")
        clock.time = clock.time.plusSeconds(86400)
        model.edit(Position.Second, "4000.00")
        assertEquals(CurrencyPair("USD", null), model.state.value.conversion.pair)
        assertEquals("4000.00", model.state.value.conversion.text)
        assertEquals("", model.state.value.conversion.result)
    }

    @Test
    fun warmEditsInBothDirectionsAndPairChangesUseOnlyTheOpeningDownload() {
        val model = editor()
        model.select(Position.First, "USD")
        model.select(Position.Second, "EUR")
        repeat(100) {
            model.edit(Position.First, "10")
            assertEquals("8.00", model.state.value.conversion.result)
            model.edit(Position.Second, "4")
            assertEquals("5.00", model.state.value.conversion.result)
        }
        model.select(Position.First, "ARS")
        assertEquals("5000.00", model.state.value.conversion.result)
        assertEquals(1, source.catalogCalls)
        assertEquals(1, source.quoteCalls)
    }
}
