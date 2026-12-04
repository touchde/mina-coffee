package com.minacoffee.core.data

import com.minacoffee.core.model.Order
import javax.inject.Inject

// A data source: the shop's server, which has the orders and receives changes.
interface OrderRemote {
    suspend fun fetchOrders(): List<Order>

    suspend fun markReady(id: Int)
}

class FakeOrderRemote @Inject constructor() : OrderRemote {
    val sent = mutableListOf<Int>() // the orders marked ready on the "server"

    override suspend fun markReady(id: Int) {
        sent += id
    }

    override suspend fun fetchOrders() = listOf(
        Order(1, "Iced latte", "Dara"),
        Order(2, "Mocha", "Sokha"),
        Order(3, "Latte", "Dara"),
        Order(4, "Iced tea", "Sokha", ready = true)
    )
}
