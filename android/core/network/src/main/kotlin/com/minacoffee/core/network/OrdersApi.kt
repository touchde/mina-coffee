package com.minacoffee.core.network

import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// The shop's API as a Kotlin interface. Retrofit writes the code that makes each call.
interface OrdersApi {
    @GET("orders")
    suspend fun orders(@Query("page") page: Int = 1): OrdersPage // GET /orders?page=1

    @POST("orders/{id}/ready")
    suspend fun markReady(@Path("id") id: Int) // POST /orders/7/ready
}
