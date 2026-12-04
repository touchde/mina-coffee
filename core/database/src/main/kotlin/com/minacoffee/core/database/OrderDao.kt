package com.minacoffee.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

// A DAO (data access object): the database's queries, as Kotlin functions. Room writes the code.
@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY id")
    fun observeOrders(): Flow<List<OrderEntity>> // emits again whenever the table changes

    @Upsert // insert, or update when the key exists
    suspend fun upsertCustomers(customers: List<CustomerEntity>)

    @Upsert
    suspend fun upsertOrders(orders: List<OrderEntity>)

    // Saved at once, and marked as not sent yet.
    @Query("UPDATE orders SET ready = 1, pending = 1 WHERE id = :id")
    suspend fun markReady(id: Int)

    @Query("SELECT * FROM orders WHERE pending = 1")
    suspend fun pendingOrders(): List<OrderEntity>

    @Query("UPDATE orders SET pending = 0 WHERE id = :id")
    suspend fun markSent(id: Int)

    @Transaction // the customers and their orders are read together, consistently
    @Query("SELECT * FROM customers ORDER BY name")
    suspend fun customersWithOrders(): List<CustomerWithOrders>
}
