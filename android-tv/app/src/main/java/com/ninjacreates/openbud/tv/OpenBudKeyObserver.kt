package com.ninjacreates.openbud.tv

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Path
import android.os.Build
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/** Passes stock boAt media commands through unchanged. */
class OpenBudKeyObserver : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit
    override fun onServiceConnected() = LabLog.add(this, "key observer connected")

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val prefs = getSharedPreferences("openbud", MODE_PRIVATE)

        // Safe test mode observes the event but never consumes it or runs mappings.
        if (prefs.getBoolean("test_mode", false)) {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                LabLog.add(this, "KEY ${KeyEvent.keyCodeToString(event.keyCode)}")
                prefs.edit()
                    .putString("last_test_key", "${KeyEvent.keyCodeToString(event.keyCode)} (${event.keyCode})")
                    .apply()
            }
            return false
        }

        if (isProtectedMediaKey(event.keyCode)) return false
        if (event.action != KeyEvent.ACTION_DOWN || event.repeatCount != 0) return false

        for (slot in 1..3) {
            val code = prefs.getString("map_code_$slot", "")?.toIntOrNull() ?: continue
            if (code == event.keyCode) {
                val action = prefs.getString("map_action_$slot", "BACK") ?: "BACK"
                if (performMappedAction(action)) return true
            }
        }
        return false
    }

    private fun performMappedAction(action: String): Boolean {
        return when (action) {
            "HOME" -> performGlobalAction(GLOBAL_ACTION_HOME)
            "BACK" -> performGlobalAction(GLOBAL_ACTION_BACK)
            "SCROLL_UP" -> swipe(true)
            "SCROLL_DOWN" -> swipe(false)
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

    private fun swipe(up: Boolean): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false
        val metrics = resources.displayMetrics
        val x = metrics.widthPixels / 2f
        val fromY = if (up) metrics.heightPixels * 0.72f else metrics.heightPixels * 0.28f
        val toY = if (up) metrics.heightPixels * 0.28f else metrics.heightPixels * 0.72f
        val path = Path().apply { moveTo(x, fromY); lineTo(x, toY) }
        val stroke = GestureDescription.StrokeDescription(path, 0, 280)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        return dispatchGesture(gesture, null, null)
    }

    private fun isProtectedMediaKey(code: Int) = code in setOf(
        KeyEvent.KEYCODE_MEDIA_PLAY, KeyEvent.KEYCODE_MEDIA_PAUSE,
        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_MEDIA_STOP,
        KeyEvent.KEYCODE_MEDIA_NEXT, KeyEvent.KEYCODE_MEDIA_PREVIOUS,
        KeyEvent.KEYCODE_MEDIA_REWIND, KeyEvent.KEYCODE_MEDIA_FAST_FORWARD,
        KeyEvent.KEYCODE_HEADSETHOOK
    )
}
