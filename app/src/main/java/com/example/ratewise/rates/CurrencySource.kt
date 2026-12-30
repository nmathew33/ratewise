package com.example.ratewise.rates

import java.math.BigDecimal
import java.time.Instant

data class Currency(
    val code: String,
    val name: String = code,
    val symbol: String? = null,
    val subunits: Int? = null
)

data class Catalog(val sourceId: String, val currencies: Map<String, Currency>, val fetchedAt: Instant)
data class Rate(val sourceId: String, val code: String, val value: BigDecimal, val fetchedAt: Instant)

interface CurrencySource {
    val id: String
    suspend fun catalog(): Map<String, Currency>
    suspend fun quotes(codes: Set<String>): Map<String, BigDecimal>
}
