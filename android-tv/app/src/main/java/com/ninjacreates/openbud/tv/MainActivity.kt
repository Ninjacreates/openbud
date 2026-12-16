package com.ninjacreates.openbud.tv

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val title = TextView(this).apply { text = "OpenBud TV"; textSize = 28f }
        val explanation = TextView(this).apply {
            text = "Setup is required once. Enable OpenBud Key Observer in Android Accessibility settings.\n\nAfter it is enabled, Android manages the service and can reconnect it after TV restarts. This first prototype only checks whether key events reach OpenBud. It passes every event through unchanged, so your normal earbud controls remain in charge."
            textSize = 18f
            setPadding(0, 20, 0, 24)
        }
        val settingsButton = Button(this).apply {
            text = "Open Accessibility Settings"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(36, 28, 36, 28)
            addView(title)
            addView(explanation)
            addView(settingsButton)
        }
        setContentView(layout)
    }
}
