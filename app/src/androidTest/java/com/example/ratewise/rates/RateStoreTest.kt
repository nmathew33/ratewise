package com.example.ratewise.rates

import android.util.AtomicFile
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import com.example.ratewise.Conversion
import com.example.ratewise.CurrencyPair
import com.example.ratewise.Position
import java.util.Locale

class RateStoreTest {
    private val directory = File(InstrumentationRegistry.getInstrumentation().targetContext.noBackupFilesDir,
        UUID.randomUUID().toString())

    @Test
    fun aCompleteSnapshotSurvivesRestartAndAbortedReplacementWithoutLeakingToAnotherProvider() = runBlocking {
        val store = FileRateStore(directory)
        val time = Instant.parse("2026-12-30T01:23:45.123456Z")
        val catalog = listOf("USD", "EUR").associateWith { Currency(it) }
        val rate = "0.987654321098765432100".toBigDecimal()
        val data = Snapshot("one", catalog, mapOf("EUR" to rate), time)
        try {
            store.write("one", data)
            assertEquals(data, FileRateStore(directory).read("one"))
            assertEquals(Snapshot(), store.read("two"))
            val file = directory.listFiles()!!.single()
            java.io.DataInputStream(file.inputStream()).use {
                assertEquals(2, it.readInt())
                assertEquals("one", it.readUTF())
                assertEquals(time.toString(), it.readUTF())
            }
            for (bad in listOf(data.copy(rates = emptyMap()), data.copy(sourceId = "two"))) {
                assertEquals(true, runCatching { store.write("one", bad) }.isFailure)
                assertEquals(data, store.read("one"))
            }
            val atomic = AtomicFile(file)
            val output = atomic.startWrite()
            output.write(1)
            atomic.failWrite(output)
            assertEquals(data, store.read("one"))
            file.writeText("{broken")
            assertEquals(Snapshot(), store.read("one"))
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun legacyFileOnlySuppliesFallbackChoicesAndIncompleteV2CannotBeCurrent() = runBlocking {
        val store = FileRateStore(directory)
        directory.mkdirs()
        val file = File(directory, "rates-one.bin")
        try {
            for (version in 1..2) {
                java.io.DataOutputStream(file.outputStream()).use {
                    it.writeInt(version)
                    it.writeUTF("one")
                    it.writeUTF(Instant.EPOCH.toString())
                    it.writeInt(2)
                    for (code in listOf("USD", "EUR")) {
                        it.writeUTF(code)
                        it.writeUTF(code)
                        it.writeUTF("")
                        it.writeInt(0)
                    }
                    it.writeInt(if (version == 1) 1 else 0)
                    if (version == 1) {
                        it.writeUTF("EUR")
                        it.writeUTF("0.80")
                        it.writeUTF(Instant.EPOCH.toString())
                    }
                }
                val read = store.read("one")
                assertEquals(setOf("USD", "EUR"), read.currencies.keys)
                assertEquals(false, read.completeFor("one"))
                assertEquals(true, read.rates.isEmpty())
                file.copyTo(File(directory, "rates-two.bin"), overwrite = true)
                assertEquals(Snapshot(), store.read("two"))
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun everyCurrencyConvertsBothWaysAfterOfflineRestart() = runBlocking {
        val catalog = fixture("currencies").use(::parseCatalog)
        val quotes = fixture("bulk-quotes").use(::parseQuotes).filterKeys { it in catalog } +
            mapOf("JPY" to 150.toBigDecimal(), "KWD" to "0.300".toBigDecimal())
        val source = FixedSource("offline", catalog.values.toList(), quotes)
        val clock = java.time.Clock.fixed(Instant.EPOCH, java.time.ZoneOffset.UTC)
        try {
            val repo = RateRepository(source, clock, FileRateStore(directory))
            repo.catalog()
            assertEquals(1, source.quoteCalls)
            val offline = FixedSource("offline", emptyList(), emptyMap())
            val restart = RateRepository(offline, clock, FileRateStore(directory))
            val currencies = restart.catalog()
            assertEquals(catalog, currencies)
            val rates = restart.rates(catalog.keys)
            assertEquals(0, offline.catalogCalls)
            assertEquals(0, offline.quoteCalls)
            fun convert(input: String, output: String, text: String) =
                Conversion(CurrencyPair(input, output), Position.First, text)
                    .calculate(Locale.US, rates) { currencies.getValue(it).digits() }.result
            for ((code, value) in quotes) {
                assertEquals(code, value.setScale(currencies.getValue(code).digits(), java.math.RoundingMode.HALF_UP).toPlainString(),
                    convert("USD", code, "1"))
                assertEquals(code, "1.00", convert(code, "USD", value.toPlainString()))
            }
            assertEquals("0.300", convert("JPY", "KWD", "150"))
            assertEquals("150", convert("KWD", "JPY", "0.300"))
            assertEquals("CMD", currencies.getValue("CMD").localized(Locale.US).symbol)
            assertEquals(2, currencies.getValue("MRU").digits())
        } finally {
            directory.deleteRecursively()
        }
    }
}
