package com.minacoffee.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Preferences DataStore: small key-value settings, saved in a file, read as a Flow.
class DisplayPreferences(private val store: DataStore<Preferences>) {
    private val darkThemeKey = booleanPreferencesKey("dark_theme")
    private val showReadyKey = booleanPreferencesKey("show_ready")

    val darkTheme: Flow<Boolean> = store.data.map { it[darkThemeKey] ?: false }
    val showReady: Flow<Boolean> = store.data.map { it[showReadyKey] ?: true }

    // edit is a transaction: it reads, changes, and writes the file safely.
    suspend fun setDarkTheme(on: Boolean) {
        store.edit { it[darkThemeKey] = on }
    }

    suspend fun setShowReady(on: Boolean) {
        store.edit { it[showReadyKey] = on }
    }
}

// One DataStore per file, for the whole app: the app passes a file in its files folder.
fun displayPreferencesStore(file: File, scope: CoroutineScope): DataStore<Preferences> =
    PreferenceDataStoreFactory.create(scope = scope, produceFile = { file })
