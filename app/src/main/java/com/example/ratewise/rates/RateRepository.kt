package com.example.ratewise.rates

import java.math.BigDecimal

class RateRepository(private val source: CurrencySource) {
    suspend fun catalog() = source.catalog()

    suspend fun rates(codes: Set<String>): Map<String, BigDecimal> =
        source.quotes(codes - "USD") + ("USD" to BigDecimal.ONE)
}
