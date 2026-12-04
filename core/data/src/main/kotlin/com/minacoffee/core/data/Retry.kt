package com.minacoffee.core.data

import java.io.IOException
import kotlinx.coroutines.delay

// Tries again after a network failure, waiting longer each time: 1 s, then 2 s.
suspend fun <T> retryOnIOException(
    times: Int = 3,
    firstDelayMillis: Long = 1000,
    block: suspend () -> T
): T {
    var wait = firstDelayMillis
    repeat(times - 1) {
        try {
            return block()
        } catch (_: IOException) {
            delay(wait) // suspends; the main thread stays free
            wait *= 2
        }
    }
    return block() // the last try: its failure goes to the caller
}
