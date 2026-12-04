package com.minacoffee.counter

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minacoffee.core.data.OrderRepository
import com.minacoffee.core.model.Order
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CounterState(val loading: Boolean = true, val orders: List<Order> = emptyList())

// The counter's ViewModel: orders from the repository, and one action.
class CounterViewModel(private val repository: OrderRepository) : ViewModel() {
    val state: StateFlow<CounterState> = repository.orders
        .onStart { repository.refresh() }
        .map { CounterState(loading = false, orders = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CounterState())

    fun markReady(id: Int) = viewModelScope.launch { repository.markReady(id) }
}

// The screen under test: a list with a Ready button per order, and a confirmation dialog.
@Composable
fun CounterScreen(
    state: CounterState,
    onReady: (Int) -> Unit,
    onOpen: (Int) -> Unit,
    onClearReady: () -> Unit
) {
    var confirming by remember { mutableStateOf(false) }
    Column {
        if (state.loading) {
            Text("Loading orders…")
            return@Column
        }
        val ready = state.orders.count { it.ready }
        Button(onClick = {
            confirming = true
        }, enabled = ready > 0) { Text("Clear ready ($ready)") }
        LazyColumn(Modifier.testTag("orders")) {
            items(state.orders, key = { it.id }) { order ->
                Row(Modifier.padding(8.dp)) {
                    Text(
                        "Order ${order.id}: ${order.drink} for ${order.customer}",
                        Modifier.weight(1f).clickable { onOpen(order.id) }
                    )
                    if (order.ready) {
                        Text("Ready")
                    } else {
                        TextButton(onClick = {
                            onReady(order.id)
                        }, Modifier.testTag("ready-${order.id}")) {
                            Text("Mark ready")
                        }
                    }
                }
            }
        }
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text("Clear ready orders?") },
            text = { Text("Ready orders to clear: ${state.orders.count { it.ready }}") },
            confirmButton = {
                TextButton(onClick = {
                    confirming = false
                    onClearReady()
                }) { Text("Clear") }
            },
            dismissButton = { TextButton(onClick = { confirming = false }) { Text("Keep") } }
        )
    }
}
