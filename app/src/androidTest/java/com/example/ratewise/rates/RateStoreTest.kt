package com.example.ratewise.rates

import android.util.AtomicFile
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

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
}
