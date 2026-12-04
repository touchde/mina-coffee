package com.minacoffee.core.data

import com.minacoffee.core.database.CustomerEntity
import com.minacoffee.core.database.OrderDao
import com.minacoffee.core.database.OrderEntity
import com.minacoffee.core.model.Order
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Offline-first: the screen always reads the database. The network only updates it.
@Singleton
class OfflineFirstOrderRepository @Inject constructor(
    private val dao: OrderDao,
    private val remote: OrderRemote
) : OrderRepository {
    override val orders: Flow<List<Order>> =
        dao.observeOrders().map { rows -> rows.map { it.toOrder() } }

    override suspend fun refresh() {
        val fromServer = retryOnIOException { remote.fetchOrders() }
        // A conflict: the server's copy of an order changed here and not sent yet is older.
        // The local change wins, and is sent later.
        val pending = dao.pendingOrders().map { it.id }.toSet()
        val fresh = fromServer.filter { it.id !in pending }
        dao.upsertCustomers(fresh.map { CustomerEntity(it.customer) }.distinct())
        dao.upsertOrders(fresh.map { it.toEntity() })
    }

    override suspend fun markReady(id: Int) {
        dao.markReady(id) // saved at once, even with no network
        sendPending()
    }

    override suspend fun sendPending(): Int {
        for (order in dao.pendingOrders()) {
            try {
                remote.markReady(order.id)
                dao.markSent(order.id)
            } catch (_: IOException) {
                break // still offline: try again later
            }
        }
        return dao.pendingOrders().size
    }
}

fun OrderEntity.toOrder() = Order(id, drink, customer, ready)

fun Order.toEntity() = OrderEntity(id, drink, customer, ready)
