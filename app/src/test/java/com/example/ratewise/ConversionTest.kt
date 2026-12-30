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
}
