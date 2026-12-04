package com.minacoffee.core.domain

import com.minacoffee.core.data.OrderRepository
import com.minacoffee.core.model.Order
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

// What the counter needs to know: how many orders wait, and which one is next.
data class WaitingSummary(val count: Int, val next: Order?)

// A use case: one business rule, named for what it does, with one public function.
class GetWaitingOrdersUseCase @Inject constructor(private val repository: OrderRepository) {
    operator fun invoke(): Flow<WaitingSummary> = repository.orders
        .onStart {
            // Offline-first: try to update the saved orders; without a network, show them as they are.
            try {
                repository.refresh()
            } catch (_: IOException) {
            }
        }
        .map { orders ->
            val waiting = orders.filter { !it.ready }
            WaitingSummary(count = waiting.size, next = waiting.firstOrNull())
        }
}

class MarkReadyUseCase @Inject constructor(private val repository: OrderRepository) {
    suspend operator fun invoke(id: Int) = repository.markReady(id)
}
