package com.example.ratewise.rates

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test

internal fun fixture(name: String) = InstrumentationRegistry.getInstrumentation()
    .context.assets.open("rw-$name.json").bufferedReader()

class FrankfurterSourceTest {
    @Test
    fun bulkRequestIncludesAllCatalogCurrenciesAndPreservesPrecision() {
        assertEquals("rates?base=USD", BULK_PATH)
        val currencies = fixture("currencies").use(::parseCatalog)
        val quotes = fixture("bulk-quotes").use { parseQuotes(it) }
        assertEquals("0.94254".toBigDecimal(), quotes["EUR"])
        assertEquals(currencies.keys - "USD", quotes.keys.intersect(currencies.keys))
    }

    @Test
    fun currentCatalogIncludesCurrenciesWithoutStandardMetadataAndExcludesOtherAssets() {
        val catalog = fixture("currencies").use(::parseCatalog)
        assertEquals(161, catalog.size)
        assertEquals("COMESA Dollar", catalog["CMD"]?.name)
        assertEquals(5, catalog["MRU"]?.subunits)
        assertFalse("BTC" in catalog || "XAU" in catalog)
        val usd = """{"iso_code":"USD","type":"currency","name":"Dollar"}"""
        for (invalid in listOf("[]", "[$usd,$usd]", "[{", "[{}]")) {
            assertTrue(invalid, runCatching { parseCatalog(invalid.reader()) }.isFailure)
        }
    }

    @Test
    fun onlyPositiveUnambiguousUsdQuotesSurvive() {
        val codes = setOf("EUR", "ARS", "JPY")
        val expected = mapOf("ARS" to "1629.18".toBigDecimal(), "EUR" to "0.93944".toBigDecimal())
        assertEquals(expected, fixture("quotes").use { parseQuotes(it).filterKeys { code -> code in codes } })
        fun row(code: String, value: String, base: String = "USD") =
            """{"base":"$base","quote":"$code","rate":$value,"date":"2026-01-01"}"""
        val rows = listOf(row("EUR","1"), row("EUR","2"), row("JPY","-1"),
            row("ARS","2","EUR"), row("KWD","2"), row("ARS","1.234567890123456789"))
        assertEquals(mapOf("ARS" to "1.234567890123456789".toBigDecimal()),
            parseQuotes(rows.joinToString(prefix = "[", postfix = "]").reader()).filterKeys { it in codes })
    }
}
