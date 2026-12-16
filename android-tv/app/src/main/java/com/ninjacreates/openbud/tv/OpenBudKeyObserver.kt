package com.ninjacreates.openbud.tv

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/**
 * Compatibility probe only.
 * Every event is passed through unchanged so the foreground TV app keeps
 * receiving its normal controls. Do not add remapping until hardware testing.
 */
class OpenBudKeyObserver : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Window events are not needed for the first key-delivery test.
    }

    override fun onInterrupt() {
        // No ongoing operation to interrupt.
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val action = when (event.action) {
            KeyEvent.ACTION_DOWN -> "DOWN"
            KeyEvent.ACTION_UP -> "UP"
            else -> "OTHER"
        }
        Log.i(
            TAG,
            "Observed key: code=${event.keyCode}, name=${KeyEvent.keyCodeToString(event.keyCode)}, action=$action"
        )
        // Pass through unchanged. This prototype must not steal play/pause.
        return false
    }

    private companion object {
        const val TAG = "OpenBudTV"
    }
}
