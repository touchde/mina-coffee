package com.minacoffee.core.network

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton
import okhttp3.OkHttpClient

// The server's address, provided by the app (it differs between debug and release).
@Qualifier
annotation class BaseUrl

// @Provides: for classes Hilt cannot create with @Inject, such as ones made by builders.
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton // one client: it shares connections and threads between calls
    fun client(): OkHttpClient = okHttpClient()

    @Provides
    @Singleton
    fun api(@BaseUrl baseUrl: String, client: OkHttpClient): OrdersApi = ordersApi(baseUrl, client)
}
