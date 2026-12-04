package com.minacoffee.counter

import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.net.toUri

// A dynamic shortcut: long-press the app's icon to jump straight to the latest order.
fun pushOrderShortcut(context: Context, orderId: Int, label: String) {
    val shortcut = ShortcutInfoCompat.Builder(context, "order_$orderId")
        .setShortLabel(label)
        .setIcon(IconCompat.createWithResource(context, R.drawable.cup))
        .setIntent(Intent(Intent.ACTION_VIEW, "minacoffee://order/$orderId".toUri()))
        .build()
    ShortcutManagerCompat.pushDynamicShortcut(context, shortcut) // replaces the oldest when full
}

// Receiving a share: another app sent text to this app.
fun sharedNote(intent: Intent): String? =
    if (intent.action == Intent.ACTION_SEND && intent.type == "text/plain") {
        intent.getStringExtra(Intent.EXTRA_TEXT)
    } else {
        null
    }
