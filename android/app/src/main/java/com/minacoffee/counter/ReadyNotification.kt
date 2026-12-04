package com.minacoffee.counter

import android.app.Notification
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri

const val READY_CHANNEL = "orders_ready"

fun createChannels(context: Context) {
    // NotificationChannelCompat: channels exist from Android 8 (API 26); below it, this does nothing.
    val ready = NotificationChannelCompat.Builder(
        READY_CHANNEL,
        NotificationManagerCompat.IMPORTANCE_HIGH
    )
        .setName("Orders ready")
        .setDescription("When a drink is ready to pick up")
        .build()
    NotificationManagerCompat.from(context).createNotificationChannel(ready)
}

fun readyNotification(
    context: Context,
    orderId: Int,
    drink: String,
    customer: String
): Notification {
    // Tapping the notification opens the order, through the app's deep link.
    val open = PendingIntent.getActivity(
        context,
        orderId,
        Intent(
            Intent.ACTION_VIEW,
            "minacoffee://order/$orderId".toUri(),
            context,
            MainActivity::class.java
        ),
        PendingIntent.FLAG_IMMUTABLE // other apps cannot change what it does
    )
    // An action button: mark the order collected without opening the app.
    val collected = PendingIntent.getBroadcast(
        context,
        orderId,
        Intent(context, CollectedReceiver::class.java).putExtra("order", orderId),
        PendingIntent.FLAG_IMMUTABLE
    )
    return NotificationCompat.Builder(context, READY_CHANNEL)
        .setSmallIcon(R.drawable.cup)
        .setContentTitle("Order $orderId is ready")
        .setContentText("$drink for $customer")
        .setContentIntent(open)
        .addAction(R.drawable.cup, "Collected", collected)
        .setAutoCancel(true) // gone when tapped
        .build()
}

// Receives the action's broadcast, even when the app is not running.
class CollectedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val orderId = intent.getIntExtra("order", 0)
        NotificationManagerCompat.from(context).cancel(orderId) // the notification has done its job
    }
}
