package com.minacoffee.counter

import android.util.Log
import java.io.File
import java.io.IOException
import okhttp3.Interceptor
import okhttp3.Response

// Where reports go. In a real app, a crash reporting service; here, anything that records them.
fun interface ReportSink {
    fun send(report: String)
}

// One place for the app's diagnostics: log levels, non-fatal errors, and events.
class Telemetry(private val sink: ReportSink, private val debug: Boolean) {
    // Logging strategy: details only in debug builds; warnings and errors always.
    fun debug(message: String) {
        if (debug) Log.d("MinaCounter", message)
    }

    fun warn(message: String) = Log.w("MinaCounter", message)

    // A non-fatal error: the app recovered, but the team should know it happened, and how often.
    fun recordNonFatal(error: Throwable, where: String) =
        sink.send("non-fatal in $where: ${error::class.simpleName}: ${error.message}")

    // Analytics: events with no personal data, only after the user agreed.
    var analyticsAllowed = false

    fun logEvent(name: String, params: Map<String, Any> = emptyMap()) {
        if (analyticsAllowed) sink.send("event $name $params")
    }
}

// Crash reporting: before the process ends, save what happened; send it on the next start.
class CrashRecorder(
    private val folder: File,
    private val previous: Thread.UncaughtExceptionHandler?
) : Thread.UncaughtExceptionHandler {
    override fun uncaughtException(thread: Thread, error: Throwable) {
        val top = error.stackTrace.firstOrNull()
        File(folder, "last_crash.txt").writeText(
            "${error::class.simpleName}: ${error.message}\nat ${top?.className}.${top?.methodName}\n"
        )
        previous?.uncaughtException(thread, error) // let Android end the process as usual
    }

    // On the next start: the saved crash, once, and then it is gone.
    fun takeSavedCrash(): String? = File(folder, "last_crash.txt").takeIf { it.exists() }
        ?.let { file -> file.readText().also { file.delete() } }
}

// Network failure monitoring: count failed calls by path, without the data they carried.
class FailureCountingInterceptor(private val telemetry: Telemetry) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val path = chain.request().url.encodedPath
        try {
            val response = chain.proceed(chain.request())
            if (response.code >=
                500
            ) {
                telemetry.recordNonFatal(IOException("HTTP ${response.code}"), path)
            }
            return response
        } catch (e: IOException) {
            telemetry.recordNonFatal(e, path)
            throw e
        }
    }
}
