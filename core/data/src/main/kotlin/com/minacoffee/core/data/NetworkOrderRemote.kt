package com.minacoffee.core.data

import com.minacoffee.core.model.Order
import com.minacoffee.core.network.NetworkOrder
import com.minacoffee.core.network.OrdersApi
import javax.inject.Inject

// The remote that calls the shop's server, and turns its JSON models into app models.
class NetworkOrderRemote @Inject constructor(private val api: OrdersApi) : OrderRemote {
    override suspend fun fetchOrders(): List<Order> = api.orders().items.map { it.toOrder() }

    override suspend fun markReady(id: Int) = api.markReady(id)
}

// The app's model stays independent of the server's names and fields.
fun NetworkOrder.toOrder() = Order(id = id, drink = drink, customer = customer, ready = ready)
