package com.minacoffee.feature.orders

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// The route: gets its ViewModel from Hilt. Internal: other modules use ordersScreen() instead.
@Composable
internal fun OrdersRoute(onOpenOrder: (Int) -> Unit, viewModel: OrdersViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    OrdersScreen(state, onIntent = viewModel::onIntent, onOpenOrder = onOpenOrder)
}

// The screen: state in, events out. No ViewModel, so it is easy to preview and test.
@Composable
fun OrdersScreen(
    state: OrdersUiState,
    onIntent: (OrdersIntent) -> Unit,
    onOpenOrder: (Int) -> Unit
) {
    Column(Modifier.padding(16.dp)) {
        if (state.loading) {
            Text("Loading orders…")
            return@Column
        }
        state.error?.let {
            Text(it)
            return@Column
        }
        Text("Orders waiting: ${state.waiting}")
        Text("Next: ${state.next}")
        val id = state.nextId ?: return@Column
        Row {
            Button(onClick = { onIntent(OrdersIntent.MarkReady(id)) }) { Text("Mark ready") }
            TextButton(onClick = { onOpenOrder(id) }) { Text("Details") }
        }
    }
}
