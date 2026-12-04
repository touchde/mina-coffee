package com.minacoffee.counter

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

// SavedStateHandle: values saved with the activity's state, so they come back after process death.
class NoteViewModel(private val handle: SavedStateHandle) : ViewModel() {
    val note = handle.getStateFlow("note", "")

    fun update(text: String) {
        handle["note"] = text
    }
}

// A lifecycle-aware component: it reacts to its owner's lifecycle on its own.
class LifecycleLogger(private val log: (String) -> Unit) : DefaultLifecycleObserver {
    override fun onCreate(owner: LifecycleOwner) = log("onCreate")

    override fun onStart(owner: LifecycleOwner) = log("onStart: visible")

    override fun onResume(owner: LifecycleOwner) = log("onResume: in front, taking input")

    override fun onPause(owner: LifecycleOwner) = log("onPause")

    override fun onStop(owner: LifecycleOwner) = log("onStop: not visible")

    override fun onDestroy(owner: LifecycleOwner) = log("onDestroy")
}
