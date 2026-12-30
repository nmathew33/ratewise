package com.example.ratewise

import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class InputError { Invalid, IntegerLimit, FractionLimit }

data class Amount(val text: String, val value: BigDecimal? = null, val error: InputError? = null)

fun parseAmount(text: String, locale: Locale): Amount {
    val separator = DecimalFormatSymbols.getInstance(locale).decimalSeparator
    if (text.isEmpty() || text == separator.toString()) return Amount(text)
    val parts = text.split(separator, limit = 3)
    if (parts.size > 2 || parts.any { part -> part.any { !it.isDigit() } }) {
        return Amount(text, error = InputError.Invalid)
    }
    if (parts.first().length > 15) return Amount(text, error = InputError.IntegerLimit)
    if (parts.getOrNull(1).orEmpty().length > 8) return Amount(text, error = InputError.FractionLimit)
    return Amount(text, BigDecimal(text.replace(separator, '.')))
}
