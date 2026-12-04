package com.minacoffee.feature.orders

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

// The feature's public API for navigation: its route, and a function that adds its screen.
// The app joins features through these; features never import each other.
@Serializable object OrdersDestination

fun NavGraphBuilder.ordersScreen(onOpenOrder: (Int) -> Unit) {
    composable<OrdersDestination> { OrdersRoute(onOpenOrder) }
}
