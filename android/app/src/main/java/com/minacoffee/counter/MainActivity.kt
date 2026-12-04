package com.minacoffee.counter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import com.minacoffee.core.datastore.DisplayPreferences
import com.minacoffee.feature.orders.OrdersDestination
import com.minacoffee.feature.orders.ordersScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.serialization.Serializable

@Serializable data class OrderDetail(val id: Int)

@AndroidEntryPoint // Hilt can now give this activity's screens their ViewModels
class MainActivity : ComponentActivity() {
    @Inject lateinit var preferences: DisplayPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        // Edge-to-edge: draw behind the status and navigation bars; insets keep content clear of them.
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            // A saved UI preference: the theme follows it, now and after a restart.
            val dark by preferences.darkTheme.collectAsStateWithLifecycle(initialValue = false)
            MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
                val nav = rememberNavController()
                // The app joins the features: the orders feature, and a detail screen.
                NavHost(nav, startDestination = OrdersDestination) {
                    ordersScreen(onOpenOrder = { id -> nav.navigate(OrderDetail(id)) })
                    // minacoffee://order/7 opens order 7: from notifications, shortcuts, and widgets.
                    composable<OrderDetail>(
                        deepLinks = listOf(
                            navDeepLink<OrderDetail>(basePath = "minacoffee://order")
                        )
                    ) { entry ->
                        Text(
                            "Order ${entry.toRoute<OrderDetail>().id} details",
                            Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}
