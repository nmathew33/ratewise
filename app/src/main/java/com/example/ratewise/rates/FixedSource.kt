package com.example.ratewise.rates

import java.math.BigDecimal

class FixedSource(
    override val id: String,
    var currencies: List<Currency>,
    var values: Map<String, BigDecimal>,
    var beforeCatalog: suspend () -> Unit = {},
    var beforeQuotes: suspend (Set<String>) -> Unit = {}
) : CurrencySource {
    var catalogCalls = 0
        private set
    val requests = mutableListOf<Set<String>>()

    override suspend fun catalog(): Map<String, Currency> {
        catalogCalls++
        beforeCatalog()
        return currencies.associateBy { it.code }
    }

    override suspend fun quotes(codes: Set<String>): Map<String, BigDecimal> {
        requests += codes.toSet()
        beforeQuotes(codes)
        return values.filterKeys { it in codes }
    }
}
