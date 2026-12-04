package com.minacoffee.counter

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.minacoffee.core.datastore.DisplayPreferences
import kotlinx.coroutines.launch

// Saved UI preferences: the switches show what DataStore holds, and write to it.
@Composable
fun DisplaySettings(preferences: DisplayPreferences) {
    val dark by preferences.darkTheme.collectAsStateWithLifecycle(initialValue = false)
    val showReady by preferences.showReady.collectAsStateWithLifecycle(initialValue = true)
    val scope = rememberCoroutineScope()
    Column(Modifier.padding(16.dp)) {
        Row {
            Text("Dark theme: $dark")
            Switch(checked = dark, onCheckedChange = {
                scope.launch { preferences.setDarkTheme(it) }
            })
        }
        Row {
            Text("Show ready orders: $showReady")
            Switch(
                checked = showReady,
                onCheckedChange = { scope.launch { preferences.setShowReady(it) } }
            )
        }
    }
}
