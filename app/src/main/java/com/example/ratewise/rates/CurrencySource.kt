package com.example.ratewise.rates

import java.math.BigDecimal

data class Currency(
    val code: String,
    val name: String = code,
    val symbol: String? = null,
    val subunits: Int? = null
)

interface CurrencySource {
    val id: String
    suspend fun catalog(): Map<String, Currency>
    suspend fun quotes(): Map<String, BigDecimal>
}
