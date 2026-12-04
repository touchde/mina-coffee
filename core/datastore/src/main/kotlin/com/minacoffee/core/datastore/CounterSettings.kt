package com.minacoffee.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.okio.OkioSerializer
import androidx.datastore.core.okio.OkioStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okio.BufferedSink
import okio.BufferedSource
import okio.FileSystem
import okio.Path

// A typed DataStore: one whole object with a schema, instead of loose keys.
@Serializable
data class CounterSettings(val printerName: String = "Counter printer", val receiptCopies: Int = 1)

// The serializer turns the object into bytes and back. Proto DataStore uses
// protocol buffers here; this one uses JSON.
object CounterSettingsSerializer : OkioSerializer<CounterSettings> {
    override val defaultValue = CounterSettings() // when there is no file yet

    override suspend fun readFrom(source: BufferedSource): CounterSettings =
        Json.decodeFromString(source.readUtf8())

    override suspend fun writeTo(t: CounterSettings, sink: BufferedSink) {
        sink.writeUtf8(Json.encodeToString(t))
    }
}

fun counterSettingsStore(path: Path, scope: CoroutineScope): DataStore<CounterSettings> =
    DataStoreFactory.create(
        storage = OkioStorage(FileSystem.SYSTEM, CounterSettingsSerializer) { path },
        scope = scope
    )
