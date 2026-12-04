package com.minacoffee.core.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.Dispatchers

// The database: its tables, its version, and its DAOs.
@Database(entities = [CustomerEntity::class, OrderEntity::class], version = 2)
abstract class MinaDatabase : RoomDatabase() {
    abstract fun orderDao(): OrderDao
}

// A migration: the SQL that turns a version 1 file into version 2, without losing its data.
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE orders ADD COLUMN pending INTEGER NOT NULL DEFAULT 0")
    }
}

// On the JVM (tests, tools): the file at path, or in memory when path is null. Not on Android.
fun minaDatabase(path: String?): MinaDatabase {
    val builder = if (path == null) {
        Room.inMemoryDatabaseBuilder<MinaDatabase>()
    } else {
        Room.databaseBuilder<MinaDatabase>(path)
    }
    return builder
        .setDriver(BundledSQLiteDriver())
        .addMigrations(MIGRATION_1_2)
        .setQueryCoroutineContext(Dispatchers.IO) // queries run off the main thread
        .build()
}
