package com.minacoffee.core.database

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

// An entity is a table; each property is a column.
@Entity(tableName = "customers")
data class CustomerEntity(@PrimaryKey val name: String)

@Entity(
    tableName = "orders",
    // Each order belongs to a customer that exists.
    foreignKeys = [ForeignKey(CustomerEntity::class, ["name"], ["customer"])],
    indices = [Index("customer")]
)
data class OrderEntity(
    @PrimaryKey val id: Int,
    val drink: String,
    val customer: String,
    val ready: Boolean,
    // Version 2: true while a change made here has not reached the server yet.
    @ColumnInfo(defaultValue = "0") val pending: Boolean = false
)

// A relationship: a customer with all of their orders, read in one call.
data class CustomerWithOrders(
    @Embedded val customer: CustomerEntity,
    @Relation(parentColumn = "name", entityColumn = "customer")
    val orders: List<OrderEntity>
)
