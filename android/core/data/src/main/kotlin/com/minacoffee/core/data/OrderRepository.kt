package com.minacoffee.core.data

import com.minacoffee.core.model.Order
import kotlinx.coroutines.flow.Flow

// The repository: the one place the app reads and changes orders. Callers never see
// where the data comes from, so the source can change without changing them.
interface OrderRepository {
    val orders: Flow<List<Order>>

    suspend fun refresh()

    suspend fun markReady(id: Int)

    // Sends changes made offline; returns how many are still waiting to be sent.
    suspend fun sendPending(): Int
}
