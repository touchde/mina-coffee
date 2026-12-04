package com.minacoffee.counter

import java.nio.file.Files
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.Test

class ObservabilityTest : BookTest() {
    private val reports = mutableListOf<String>()
    private val telemetry = Telemetry(sink = { reports += it }, debug = false)

    @Test fun nonFatal() {
        try {
            "six thousand".toInt() // a price the server sent as text
        } catch (e: NumberFormatException) {
            telemetry.recordNonFatal(e, where = "parsePrice") // the app shows a default instead
        }
        reports.forEach { show(it) }
    }

    @Test fun crashRecorder() {
        val folder = Files.createTempDirectory("crash").toFile()
        var androidHandlerCalled = false
        val recorder = CrashRecorder(folder, previous = { _, _ -> androidHandlerCalled = true })
        // As if the app crashed: Android calls the handler with the uncaught exception.
        recorder.uncaughtException(Thread.currentThread(), IllegalStateException("No order 42"))
        show("Android's handler still ran: $androidHandlerCalled")
        show("next start, saved crash: ${recorder.takeSavedCrash()?.lines()?.first()}")
        show("the start after: ${recorder.takeSavedCrash()}")
    }

    @Test fun analyticsConsent() {
        telemetry.logEvent("order_ready", mapOf("drink" to "Latte")) // before the user agreed
        telemetry.analyticsAllowed = true // the user agreed in Settings
        telemetry.logEvent("order_ready", mapOf("drink" to "Latte"))
        show("events sent: ${reports.size}")
        reports.forEach { show(it) }
    }

    @Test fun networkFailures() {
        MockWebServer().use { server ->
            server.enqueue(MockResponse.Builder().code(503).build()) // the server is overloaded
            server.enqueue(MockResponse.Builder().code(200).body("[]").build())
            server.start()
            val client = OkHttpClient.Builder().addInterceptor(
                FailureCountingInterceptor(telemetry)
            ).build()
            repeat(2) {
                client.newCall(
                    Request.Builder().url(server.url("/orders")).build()
                ).execute().close()
            }
        }
        show("failures recorded: ${reports.size}")
        reports.forEach { show(it) }
    }

    @Test fun practice() {
        val monitor = SlowCallMonitor(sink = { reports += it })
        monitor.measured("/orders", millis = 300)
        monitor.measured("/orders", millis = 2_400)
        var now = 0L
        monitor.time("/menu", clock = { now }) { now += 2_100 } // a fake clock that moves 2.1 s
        show("reports: ${reports.size}")
        reports.forEach { show(it) }
    }
}
