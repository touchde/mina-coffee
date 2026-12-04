package com.minacoffee.core.data

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// Tells Hilt which class to use when something asks for an interface.
@Module
@InstallIn(SingletonComponent::class) // these bindings live as long as the app
abstract class DataModule {
    @Binds
    abstract fun repository(impl: OfflineFirstOrderRepository): OrderRepository

    @Binds
    abstract fun remote(impl: NetworkOrderRemote): OrderRemote // the real server
}
