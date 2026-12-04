package com.minacoffee.counter

import com.minacoffee.core.data.OrderRepository
import com.minacoffee.core.model.Order
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

// A fake repository for tests: orders in memory, and a gate the test opens to finish loading.
class TestOrders(count: Int = 3, private val gate: CompletableDeferred<Unit>? = null) :
    OrderRepository {
    private val drinks = listOf("Iced latte" to "Dara", "Mocha" to "Sokha", "Latte" to "Dara")

    override val orders = MutableStateFlow(
        (1..count).map { Order(it, drinks[(it - 1) % 3].first, drinks[(it - 1) % 3].second) }
    )

    override suspend fun refresh() {
        gate?.await() // wait until the test says the server answered
    }

    override suspend fun markReady(id: Int) = orders.update { list ->
        list.map { if (it.id == id) it.copy(ready = true) else it }
    }

    override suspend fun sendPending() = 0
}
