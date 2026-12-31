package com.example.ratewise.rates

import java.math.BigDecimal

class FixedSource(
    override val id: String,
    var currencies: List<Currency>,
    var values: Map<String, BigDecimal>,
    var beforeCatalog: suspend () -> Unit = {},
    var beforeQuotes: suspend () -> Unit = {}
) : CurrencySource {
    var catalogCalls = 0
        private set
    var quoteCalls = 0
        private set

    override suspend fun catalog(): Map<String, Currency> {
        catalogCalls++
        beforeCatalog()
        return currencies.associateBy { it.code }
    }

    override suspend fun quotes(): Map<String, BigDecimal> {
        quoteCalls++
        beforeQuotes()
        return values.toMap()
    }
}
