package com.minacoffee.feature.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minacoffee.core.domain.GetWaitingOrdersUseCase
import com.minacoffee.core.domain.MarkReadyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Everything the orders screen shows, in one immutable state.
data class OrdersUiState(
    val loading: Boolean = true,
    val waiting: Int = 0,
    val nextId: Int? = null,
    val next: String = "",
    // Shown instead of the orders when loading failed.
    val error: String? = null
)

// Everything the user can do on the screen. MVI calls these intents.
sealed interface OrdersIntent {
    data class MarkReady(val id: Int) : OrdersIntent
}

@HiltViewModel // Hilt creates it, with the use cases it asks for
class OrdersViewModel @Inject constructor(
    getWaiting: GetWaitingOrdersUseCase,
    private val markReady: MarkReadyUseCase
) : ViewModel() {
    val state: StateFlow<OrdersUiState> = getWaiting()
        .map { summary ->
            OrdersUiState(
                loading = false,
                waiting = summary.count,
                nextId = summary.next?.id,
                next = summary.next?.let { "${it.drink} for ${it.customer}" } ?: "none"
            )
        }
        .catch { e ->
            if (e !is IOException) throw e // only network failures become an error state
            emit(OrdersUiState(loading = false, error = "Could not load orders: ${e.message}"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OrdersUiState())

    // One way in: the screen sends intents, and state comes back out.
    fun onIntent(intent: OrdersIntent) {
        when (intent) {
            is OrdersIntent.MarkReady -> viewModelScope.launch { markReady(intent.id) }
        }
    }
}
