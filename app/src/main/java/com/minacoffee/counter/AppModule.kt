package com.minacoffee.counter

import android.content.Context
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.minacoffee.core.database.MIGRATION_1_2
import com.minacoffee.core.database.MinaDatabase
import com.minacoffee.core.datastore.DisplayPreferences
import com.minacoffee.core.datastore.displayPreferencesStore
import com.minacoffee.core.network.BaseUrl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

// The app knows its build type and its folders, so it provides them to the core modules.
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @BaseUrl
    fun baseUrl(): String = BuildConfig.SERVER_URL + "/" // Retrofit needs the final slash

    // The database, built for Android with a Context. Its tables, DAOs, and migrations
    // come from core:database; the file goes in the app's private databases folder.
    @Provides
    @Singleton // one open database for the whole app
    fun database(@ApplicationContext context: Context): MinaDatabase =
        Room.databaseBuilder<MinaDatabase>(context, "mina.db")
            .setDriver(BundledSQLiteDriver())
            .addMigrations(MIGRATION_1_2)
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()

    @Provides
    @Singleton // one DataStore per file
    fun displayPreferences(@ApplicationContext context: Context) = DisplayPreferences(
        displayPreferencesStore(
            file = context.filesDir.resolve("display.preferences_pb"),
            scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        )
    )
}
