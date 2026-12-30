package com.example.ratewise

import java.math.BigDecimal
import java.math.RoundingMode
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

enum class Status { Incomplete, Invalid, Loading, Ready, Unavailable }

data class Conversion(
    val pair: CurrencyPair = CurrencyPair(),
    val edited: Position? = null,
    val text: String = "",
    val open: Position? = null,
    val status: Status = Status.Incomplete,
    val result: String = "",
    val error: InputError? = null
) {
    fun display(position: Position) = if (position == edited) text else result

    fun calculate(
        locale: Locale,
        rates: Map<String, BigDecimal>,
        digits: (String) -> Int
    ): Conversion {
        val amount = parseAmount(text, locale)
        val input = if (edited == Position.First) pair.first else pair.second
        val output = if (edited == Position.First) pair.second else pair.first
        val reset = copy(status = Status.Incomplete, result = "", error = amount.error)
        if (amount.error != null) return reset.copy(status = Status.Invalid)
        if (amount.value == null || edited == null || input == null || output == null) return reset
        if (input !in rates || output !in rates) return reset.copy(status = Status.Loading)
        val converted = amount.value.multiply(rates.getValue(output))
            .divide(rates.getValue(input), digits(output), RoundingMode.HALF_UP)
        val symbols = DecimalFormatSymbols.getInstance(locale)
        val formatted = converted.toPlainString().map { char ->
            if (char == '.') symbols.decimalSeparator else symbols.zeroDigit + char.digitToInt()
        }.joinToString("")
        return reset.copy(status = Status.Ready, result = formatted)
    }
}
