package com.example.ratewise.rates

import android.util.AtomicFile
import java.io.File
import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.URLEncoder
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class Snapshot(val catalog: Catalog? = null, val rates: Map<String, Rate> = emptyMap())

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
                    require(readInt() == 1 && readUTF() == id)
                    val timestamp = Instant.parse(readUTF())
                    val currencies = buildMap {
                        repeat(readInt().also { require(it in 1..10000) }) {
                            val code = readUTF()
                            require(code.isNotBlank() && code !in this)
                            put(code, Currency(code, readUTF(), readUTF().ifEmpty { null }, readInt().takeIf { it > 0 }))
                        }
                    }
                    require("USD" in currencies)
                    val rates = buildMap {
                        repeat(readInt().also { require(it in 0..10000) }) {
                            val code = readUTF()
                            val value = readUTF().toBigDecimal()
                            require(value.signum() > 0 && code != "USD" && code !in this)
                            put(code, Rate(id, code, value, Instant.parse(readUTF())))
                        }
                    }
                    require(read() == -1)
                    Snapshot(Catalog(id, currencies, timestamp), rates)
                }
            }
        } catch (_: Exception) {
            Snapshot()
        }
    }

    override suspend fun write(id: String, snapshot: Snapshot) = withContext(Dispatchers.IO) {
        val catalog = requireNotNull(snapshot.catalog)
        require(catalog.sourceId == id && snapshot.rates.values.all { it.sourceId == id })
        val atomic = file(id)
        val stream = atomic.startWrite()
        try {
            with(DataOutputStream(stream.buffered())) {
                writeInt(1)
                writeUTF(id)
                writeUTF(catalog.fetchedAt.toString())
                writeInt(catalog.currencies.size)
                for (currency in catalog.currencies.values) {
                    writeUTF(currency.code)
                    writeUTF(currency.name)
                    writeUTF(currency.symbol.orEmpty())
                    writeInt(currency.subunits ?: 0)
                }
                writeInt(snapshot.rates.size)
                for (rate in snapshot.rates.values) {
                    writeUTF(rate.code)
                    writeUTF(rate.value.toString())
                    writeUTF(rate.fetchedAt.toString())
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
