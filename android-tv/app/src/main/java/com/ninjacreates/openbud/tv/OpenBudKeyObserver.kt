package com.ninjacreates.openbud.tv

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.util.Log
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/**
 * TV companion service. Standard boAt media keys always pass through untouched.
 * Only explicitly configured non-media key codes can trigger OpenBud actions.
 */
class OpenBudKeyObserver : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val actionName = if (event.action == KeyEvent.ACTION_DOWN) "DOWN" else "UP"
        Log.i(TAG, "Observed key: code=${event.keyCode}, name=${KeyEvent.keyCodeToString(event.keyCode)}, action=$actionName")

        // Never intercept stock media controls: play/pause, next/previous,
        // headset hook, stop, rewind or fast-forward remain boAt-controlled.
        if (isProtectedMediaKey(event.keyCode)) return false
        if (event.action != KeyEvent.ACTION_DOWN || event.repeatCount != 0) return false

        val prefs = getSharedPreferences("openbud", MODE_PRIVATE)
        for (slot in 1..3) {
            val code = prefs.getString("map_code_$slot", "")?.toIntOrNull() ?: continue
            if (code == event.keyCode) {
                val mapped = prefs.getString("map_action_$slot", "BACK") ?: "BACK"
                val handled = performMappedAction(mapped)
                if (handled) {
                    Log.i(TAG, "Mapped key ${event.keyCode} to $mapped")
                    return true
                }
            }
        }
        return false
    }

    private fun performMappedAction(action: String): Boolean {
        return when (action) {
            "HOME" -> performGlobalAction(GLOBAL_ACTION_HOME)
            "BACK" -> performGlobalAction(GLOBAL_ACTION_BACK)
            "SCROLL_UP" -> performGlobalAction(GLOBAL_ACTION_SCROLL_BACKWARD)
            "SCROLL_DOWN" -> performGlobalAction(GLOBAL_ACTION_SCROLL_FORWARD)
            "YOUTUBE" -> {
                val launch = packageManager.getLaunchIntentForPackage("com.google.android.youtube.tv")
                    ?: packageManager.getLaunchIntentForPackage("com.google.android.youtube")
                    ?: return false
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(launch)
                true
            }
            else -> false
        }
    }

    private fun isProtectedMediaKey(code: Int): Boolean = code in setOf(
        KeyEvent.KEYCODE_MEDIA_PLAY,
        KeyEvent.KEYCODE_MEDIA_PAUSE,
        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
        KeyEvent.KEYCODE_MEDIA_STOP,
        KeyEvent.KEYCODE_MEDIA_NEXT,
        KeyEvent.KEYCODE_MEDIA_PREVIOUS,
        KeyEvent.KEYCODE_MEDIA_REWIND,
        KeyEvent.KEYCODE_MEDIA_FAST_FORWARD,
        KeyEvent.KEYCODE_HEADSETHOOK
    )

    private companion object { const val TAG = "OpenBudTV" }
}
