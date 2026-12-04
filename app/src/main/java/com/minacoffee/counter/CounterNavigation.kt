package com.minacoffee.counter

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

@Serializable object CounterRoute

@Serializable data class OrderRoute(val id: Int)

// The counter's graph: the list, and an order's details.
@Composable
fun CounterNavHost(nav: NavHostController, viewModel: CounterViewModel) {
    NavHost(nav, startDestination = CounterRoute) {
        composable<CounterRoute> {
            val state by viewModel.state.collectAsStateWithLifecycle()
            CounterScreen(
                state = state,
                onReady = { viewModel.markReady(it) },
                onOpen = { nav.navigate(OrderRoute(it)) },
                onClearReady = {}
            )
        }
        composable<OrderRoute> { Text("Details of order ${it.toRoute<OrderRoute>().id}") }
    }
}
