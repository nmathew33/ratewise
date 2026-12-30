package com.example.ratewise.rates

import android.util.JsonReader
import android.util.JsonToken
import java.io.IOException
import java.io.Reader
import java.math.BigDecimal
import java.net.URL
import java.time.LocalDate
import java.util.Locale
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FrankfurterSource : CurrencySource {
    override val id = "frankfurter-v2"

    override suspend fun catalog() = request("currencies", ::parseCatalog)

    override suspend fun quotes(codes: Set<String>): Map<String, BigDecimal> {
        if (codes.isEmpty()) return emptyMap()
        require(codes.all { codePattern.matches(it) && it != "USD" })
        return request("rates?base=USD&quotes=${codes.sorted().joinToString(",")}") { parseQuotes(it, codes) }
    }

    private suspend fun <T> request(path: String, parse: (Reader) -> T): T = withContext(Dispatchers.IO) {
        val connection = URL("https://api.frankfurter.dev/v2/$path").openConnection() as HttpsURLConnection
        try {
            connection.connectTimeout = 8000
            connection.readTimeout = 10000
            connection.instanceFollowRedirects = false
            if (connection.responseCode != 200) throw IOException("Currency service unavailable")
            connection.inputStream.bufferedReader().use(parse)
        } finally {
            connection.disconnect()
        }
    }
}

private val codePattern = Regex("[A-Z]{3}")

private fun Reader.rows(fields: Set<String>, consume: (Map<String, String>) -> Unit) {
    JsonReader(this).use { json ->
        json.beginArray()
        while (json.hasNext()) {
            val row = mutableMapOf<String, String>()
            json.beginObject()
            while (json.hasNext()) {
                val key = json.nextName()
                if (key in fields && (json.peek() == JsonToken.STRING || json.peek() == JsonToken.NUMBER)) {
                    require(row.put(key, json.nextString()) == null)
                } else json.skipValue()
            }
            json.endObject()
            consume(row)
        }
        json.endArray()
        require(json.peek() == JsonToken.END_DOCUMENT)
    }
}

internal fun parseCatalog(reader: Reader): Map<String, Currency> = buildMap {
    reader.rows(setOf("type", "iso_code", "name", "symbol", "subunit_to_unit")) { row ->
        if (row.getValue("type") != "currency") return@rows
        val code = row.getValue("iso_code")
        require(codePattern.matches(code) && code !in this)
        val name = row.getValue("name")
        require(name.isNotBlank())
        put(code, Currency(code, name, row["symbol"], row["subunit_to_unit"]?.toInt()))
    }
    require("USD" in this)
}

internal fun parseQuotes(reader: Reader, codes: Set<String>): Map<String, BigDecimal> = buildMap {
    val seen = mutableSetOf<String>()
    reader.rows(setOf("base", "quote", "rate", "date")) { row ->
        val code = row["quote"] ?: return@rows
        if (code !in codes || row["base"] != "USD") return@rows
        if (!seen.add(code)) {
            remove(code)
            return@rows
        }
        if (runCatching { LocalDate.parse(row["date"].orEmpty()) }.isFailure) return@rows
        val rate = row["rate"]?.toBigDecimalOrNull() ?: return@rows
        if (rate.signum() > 0) put(code, rate)
    }
}

private fun Currency.standard() = runCatching { java.util.Currency.getInstance(code) }.getOrNull()

fun Currency.localized(locale: Locale): Currency {
    val standard = standard()
    val localName = standard?.getDisplayName(locale)?.takeUnless { it.isBlank() || it == code }
    val localSymbol = standard?.getSymbol(locale)?.takeUnless { it.isBlank() || it == code }
    return copy(name = localName ?: name.ifBlank { code }, symbol = localSymbol ?: symbol?.ifBlank { code } ?: code)
}

fun Currency.digits(): Int {
    standard()?.defaultFractionDigits?.takeIf { it >= 0 }?.let { return it }
    val units = subunits?.toString() ?: return 2
    return if (units.matches(Regex("10*"))) units.length - 1 else 2
}
