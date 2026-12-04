package com.minacoffee.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// The JSON the server sends, as Kotlin classes. @SerialName maps the server's names to Kotlin's.
@Serializable
data class NetworkOrder(
    val id: Int,
    val drink: String,
    @SerialName("customer_name") val customer: String,
    // Missing in the JSON: false.
    val ready: Boolean = false
)

@Serializable
data class OrdersPage(
    val items: List<NetworkOrder>,
    // Null on the last page.
    @SerialName("next_page") val nextPage: Int? = null
)

// Unknown fields are skipped, so a server that adds a field does not break the app.
val networkJson = Json { ignoreUnknownKeys = true }
