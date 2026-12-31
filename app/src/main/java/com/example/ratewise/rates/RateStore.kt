package com.example.ratewise.rates

import android.util.AtomicFile
import java.io.File
import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.URLEncoder
import java.math.BigDecimal
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val currencyCode = Regex("[A-Z]{3}")

internal fun Map<String, Currency>.validCatalog() = "USD" in this && all { (code, currency) ->
    code == currency.code && currencyCode.matches(code) && currency.name.isNotBlank()
}

data class Snapshot(
    val sourceId: String = "",
    val currencies: Map<String, Currency> = emptyMap(),
    val rates: Map<String, BigDecimal> = emptyMap(),
    val fetchedAt: Instant? = null
) {
    fun completeFor(id: String) = sourceId == id && fetchedAt != null && currencies.validCatalog() &&
        rates.keys == currencies.keys - "USD" && rates.values.all { it.signum() > 0 }
}

interface RateStore {
    suspend fun read(id: String): Snapshot
    suspend fun write(id: String, snapshot: Snapshot)
}

class FileRateStore(private val directory: File) : RateStore {
    private fun file(id: String) = AtomicFile(File(directory, "rates-${URLEncoder.encode(id, "UTF-8")}.bin"))

    override suspend fun read(id: String): Snapshot = withContext(Dispatchers.IO) {
        try {
            DataInputStream(file(id).openRead().buffered()).use { input ->
                with(input) {
                    val version = readInt()
                    require(version in 1..2 && readUTF() == id)
                    val timestamp = Instant.parse(readUTF())
                    val currencies = buildMap {
                        repeat(readInt().also { require(it in 1..10000) }) {
                            val code = readUTF()
                            require(code.isNotBlank() && code !in this)
                            put(code, Currency(code, readUTF(), readUTF().ifEmpty { null }, readInt().takeIf { it > 0 }))
                        }
                    }
                    require(currencies.validCatalog())
                    val fallback = Snapshot(id, currencies)
                    if (version == 1) return@withContext fallback
                    val rates = buildMap {
                        repeat(readInt().also { require(it in 0..10000) }) {
                            val code = readUTF()
                            val value = readUTF().toBigDecimal()
                            require(value.signum() > 0 && code != "USD" && code !in this)
                            put(code, value)
                        }
                    }
                    require(read() == -1)
                    Snapshot(id, currencies, rates, timestamp).takeIf { it.completeFor(id) } ?: fallback
                }
            }
        } catch (_: Exception) {
            Snapshot()
        }
    }

    override suspend fun write(id: String, snapshot: Snapshot) = withContext(Dispatchers.IO) {
        require(snapshot.completeFor(id))
        val atomic = file(id)
        val stream = atomic.startWrite()
        try {
            with(DataOutputStream(stream.buffered())) {
                writeInt(2)
                writeUTF(id)
                writeUTF(snapshot.fetchedAt.toString())
                writeInt(snapshot.currencies.size)
                for (currency in snapshot.currencies.values) {
                    writeUTF(currency.code)
                    writeUTF(currency.name)
                    writeUTF(currency.symbol.orEmpty())
                    writeInt(currency.subunits ?: 0)
                }
                writeInt(snapshot.rates.size)
                for ((code, value) in snapshot.rates) {
                    writeUTF(code)
                    writeUTF(value.toString())
                }
                flush()
            }
            atomic.finishWrite(stream)
        } catch (failure: Throwable) {
            atomic.failWrite(stream)
            throw failure
        }
    }
}
