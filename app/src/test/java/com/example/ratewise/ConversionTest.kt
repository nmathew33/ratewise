package com.example.ratewise

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class ConversionTest {
    @Test
    fun decimalInputUsesLocalDigitsAndSeparatorAndKeepsTheTypedText() {
        for (locale in listOf(Locale.US, Locale.GERMANY)) {
            val separator = if (locale == Locale.US) "." else ","
            for (raw in listOf("0", ".5", "12.", "001.20", "123456789012345.12345678", "١٢.٣")) {
                val text = raw.replace(".", separator)
                assertEquals(text, Amount(text, raw.toBigDecimal()), parseAmount(text, locale))
            }
            for (text in listOf("", separator)) assertEquals(Amount(text), parseAmount(text, locale))
        }
    }

    @Test
    fun invalidPasteReportsTheSpecificProblemWithoutTruncation() {
        for (locale in listOf(Locale.US, Locale.GERMANY)) {
            val separator = if (locale == Locale.US) "." else ","
            val other = if (locale == Locale.US) "," else "."
            fun check(text: String, error: InputError) {
                assertEquals(text, Amount(text, error = error), parseAmount(text, locale))
            }
            listOf("-1", "+2", "1e3", " 3", "1${other}000", "1${separator}2${separator}3", "abc")
                .forEach { check(it, InputError.Invalid) }
            check("0123456789012345", InputError.IntegerLimit)
            check("1${separator}123456780", InputError.FractionLimit)
        }
    }

    private val rates = mapOf("USD" to "1", "EUR" to "0.80", "ARS" to "1000", "JPY" to "150", "KWD" to "0.300")
        .mapValues { it.value.toBigDecimal() }

    private fun Conversion.evaluate(locale: Locale = Locale.US) = calculate(locale, rates) {
        when (it) {
            "JPY" -> 0
            "KWD" -> 3
            else -> 2
        }
    }

    @Test
    fun crossRatesRoundOnlyOnceToOppositeCurrencyPrecision() {
        fun check(first: String, second: String, firstResult: String, secondResult: String, input: String = "10") {
            val edit = Conversion(CurrencyPair(first, second), Position.First, input)
            assertEquals("$first to $second", secondResult, edit.evaluate().result)
            assertEquals("$second to $first", firstResult, edit.copy(edited = Position.Second).evaluate().result)
        }
        check("USD", "EUR", "12.50", "8.00")
        check("USD", "ARS", "0.01", "10000.00")
        check("EUR", "ARS", "0.01", "12500.00")
        check("USD", "EUR", "0.03", "0.02", "0.02")
        check("USD", "EUR", "0.00", "0.00", "0")
        check("JPY", "KWD", "150", "0.001", "0.300")
        check("JPY", "KWD", "75000", "0.300", "150")
    }

    @Test
    fun onlyActualEditsDriveResultsAcrossFocusSelectionAndClearing() {
        var state = Conversion(CurrencyPair("USD", "ARS"))
        repeat(10) {
            val position = Position.entries[it % 2]
            state = state.copy(edited = position, text = "1,00").evaluate(Locale.GERMANY)
            assertEquals("1,00", state.display(position))
            assertEquals(if (position == Position.First) "1000,00" else "0,00", state.result)
            assertEquals(state, state.copy(open = Position.First).copy(open = null).evaluate(Locale.GERMANY))
        }
        state = state.copy(pair = CurrencyPair("EUR", "ARS"), text = "5000").evaluate()
        assertEquals("4.00", state.display(Position.First))
        val huge = state.copy(pair = CurrencyPair("USD", "ARS"), edited = Position.First, text = "999999999999999").evaluate()
        assertEquals("999999999999999000.00", huge.result)
        assertEquals(huge, huge.evaluate())
        val invalid = huge.copy(edited = Position.Second, text = huge.result).evaluate()
        assertEquals(InputError.IntegerLimit, invalid.error)
        assertEquals("", invalid.result)
        val cleared = huge.copy(text = "").evaluate()
        assertEquals("", cleared.result)
        assertEquals(Status.Incomplete, cleared.status)
    }
}
