package com.minacoffee.counter

// Practice: performance monitoring. Report calls slower than a limit, with the path and the time.
class SlowCallMonitor(private val sink: ReportSink, private val limitMillis: Long = 2_000) {
    fun measured(path: String, millis: Long) {
        if (millis > limitMillis) sink.send("slow call $path: $millis ms (limit $limitMillis ms)")
    }

    // Times a block of work, and reports it if it was slow.
    fun <T> time(path: String, clock: () -> Long = System::currentTimeMillis, block: () -> T): T {
        val start = clock()
        return block().also { measured(path, clock() - start) }
    }
}
