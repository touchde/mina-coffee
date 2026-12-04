package com.minacoffee.core.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import java.io.File
import java.util.concurrent.TimeUnit
import okhttp3.Cache
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create

// One OkHttpClient for the app: timeouts, an optional HTTP cache, and a log line per call.
fun okHttpClient(
    cacheDir: File? = null,
    callTimeoutMillis: Long = 10_000,
    log: (String) -> Unit = {}
): OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(5, TimeUnit.SECONDS) // reaching the server
    .callTimeout(callTimeoutMillis, TimeUnit.MILLISECONDS) // the whole call, start to end
    .apply { if (cacheDir != null) cache(Cache(cacheDir, maxSize = 5L * 1024 * 1024)) }
    .addInterceptor { chain ->
        // An interceptor sees every request and response: here, one line for the log.
        val request = chain.request()
        val response = chain.proceed(request)
        val from = if (response.networkResponse == null) "cache" else "network"
        val target = request.url.encodedPath + (request.url.encodedQuery?.let { "?$it" } ?: "")
        log("${request.method} $target -> ${response.code} from $from")
        response
    }
    .build()

// Retrofit turns OrdersApi into real calls, and JSON into Kotlin with Kotlin Serialization.
fun ordersApi(baseUrl: String, client: OkHttpClient): OrdersApi = Retrofit.Builder()
    .baseUrl(baseUrl)
    .client(client)
    .addConverterFactory(networkJson.asConverterFactory("application/json".toMediaType()))
    .build()
    .create()

// The same call with Ktor, a Kotlin HTTP client that also runs outside Android.
class KtorOrdersClient(engine: HttpClientEngine, private val baseUrl: String) {
    private val client = HttpClient(engine) {
        install(ContentNegotiation) { json(networkJson) }
    }

    suspend fun orders(page: Int = 1): OrdersPage =
        client.get("${baseUrl}orders") { parameter("page", page) }.body()
}
