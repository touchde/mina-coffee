package com.minacoffee.core.data

import com.minacoffee.core.database.MinaDatabase
import com.minacoffee.core.database.OrderDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// The DAOs come from the database, which the app provides: on Android, it needs a Context.
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    fun orderDao(database: MinaDatabase): OrderDao = database.orderDao()
}
