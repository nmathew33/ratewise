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
        ConversionViewModel(saved, RateRepository(source), Locale.US)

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
            source.beforeQuotes = { gate.await() }
            val model = editor()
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
        source.beforeQuotes = { gate.await() }
        val model = editor()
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
    }
}
