package com.ninjacreates.openbud.tv

import android.app.Activity
import android.content.SharedPreferences
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import java.net.InetSocketAddress
import java.net.Socket

class LabActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var log: TextView
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> refresh() }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 27, 48, 27)
        }
        status = TextView(this)
        log = TextView(this).apply { textSize = 12f }
        fun button(label: String, action: () -> Unit) = Button(this).apply {
            text = label
            setOnClickListener { action() }
            root.addView(this)
        }
        root.addView(status)
        button("Broker test on / off") {
            val p = LabLog.prefs(this)
            if (!LabService.connected) {
                Toast.makeText(this, "Watcher not connected. Grant notification access first.", Toast.LENGTH_LONG).show()
            } else p.edit().putBoolean("broker", !p.getBoolean("broker", false)).apply()
        }
        button("Check local ADB port 5555") { checkAdb() }
        button("Clear log") { LabLog.prefs(this).edit().remove("log").apply() }
        root.addView(ScrollView(this).apply { isFocusable = true; addView(log) })
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        LabLog.prefs(this).registerOnSharedPreferenceChangeListener(listener)
        refresh()
    }

    override fun onPause() {
        LabLog.prefs(this).unregisterOnSharedPreferenceChangeListener(listener)
        super.onPause()
    }

    private fun refresh() {
        val granted = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
            ?.contains(packageName) == true
        val broker = LabLog.prefs(this).getBoolean("broker", false)
        status.text = "Notification access: ${if (granted) "granted" else "NOT granted (see README)"}" +
            "\nWatcher: ${if (LabService.connected) "connected" else "not connected"}" +
            "\nBroker: ${if (broker) "ON" else "off"}"
        log.text = LabLog.prefs(this).getString("log", "")
    }

    private fun checkAdb() {
        Thread {
            val open = try {
                Socket().use { it.connect(InetSocketAddress("127.0.0.1", 5555), 1000) }
                true
            } catch (e: java.io.IOException) { false }
            LabLog.add(this, "local ADB port 5555: ${if (open) "open (access not verified)" else "closed"}")
        }.start()
    }
}
