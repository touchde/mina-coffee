package com.minacoffee.core.model

// An order at the counter. Plain Kotlin: no Android, no Compose.
data class Order(val id: Int, val drink: String, val customer: String, val ready: Boolean = false)
