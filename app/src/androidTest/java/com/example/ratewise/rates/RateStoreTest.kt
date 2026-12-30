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
        val catalog = Catalog("one", fixture("currencies").use(::parseCatalog), time)
        val rate = Rate("one", "EUR", "0.987654321098765432100".toBigDecimal(), time.plusSeconds(3))
        val data = Snapshot(catalog, mapOf("EUR" to rate))
        try {
            store.write("one", data)
            assertEquals(data, FileRateStore(directory).read("one"))
            assertEquals(Snapshot(), store.read("two"))
            val file = directory.listFiles()!!.single()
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
    fun everyCurrencyConvertsBothWaysAfterOfflineRestart() = runBlocking {
        val catalog = fixture("currencies").use(::parseCatalog)
        val quotes = (catalog.keys - "USD").associateWith { 2.toBigDecimal() } +
            mapOf("JPY" to 150.toBigDecimal(), "KWD" to "0.300".toBigDecimal())
        val source = FixedSource("offline", catalog.values.toList(), quotes)
        val clock = java.time.Clock.fixed(Instant.EPOCH, java.time.ZoneOffset.UTC)
        try {
            val repo = RateRepository(source, clock, FileRateStore(directory))
            repo.catalog()
            repo.rates(catalog.keys)
            val offline = FixedSource("offline", emptyList(), emptyMap())
            val restart = RateRepository(offline, clock, FileRateStore(directory))
            val currencies = restart.catalog()
            assertEquals(catalog, currencies)
            val rates = restart.rates(catalog.keys)
            assertEquals(0, offline.catalogCalls)
            assertEquals(emptyList<Set<String>>(), offline.requests)
            fun convert(input: String, output: String, text: String) =
                Conversion(CurrencyPair(input, output), Position.First, text)
                    .calculate(Locale.US, rates) { currencies.getValue(it).digits() }.result
            for ((code, value) in quotes) {
                assertEquals(code, value.setScale(currencies.getValue(code).digits()).toPlainString(),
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
