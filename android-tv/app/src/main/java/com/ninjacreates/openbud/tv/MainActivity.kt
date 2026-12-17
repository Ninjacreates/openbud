package com.ninjacreates.openbud.tv

import android.app.Activity
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.accessibility.AccessibilityManager
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("openbud", MODE_PRIVATE) }
    private val actions = listOf("BACK", "HOME", "SCROLL_UP", "SCROLL_DOWN", "YOUTUBE")
    private val labels = listOf("Back", "TV Home", "Scroll up", "Scroll down", "YouTube")
    private val codes = mutableListOf<EditText>()
    private val spinners = mutableListOf<Spinner>()
    private lateinit var serviceStatus: TextView
    private lateinit var testStatus: TextView
    private lateinit var testButton: Button

    private val prefsListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == "test_mode" || key == "last_test_key") refreshTestStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val orange = Color.rgb(255, 145, 77)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(18, 14, 18, 14)
            setBackgroundColor(Color.rgb(13, 18, 29))
        }
        root.addView(TextView(this).apply {
            text = "OPENBUD  •  TV"
            textSize = 21f
            setTextColor(orange)
            setPadding(0, 0, 0, 3)
        })
        root.addView(TextView(this).apply {
            text = "Lightweight TV companion"
            textSize = 12f
            setTextColor(Color.LTGRAY)
        })
        serviceStatus = TextView(this).apply {
            textSize = 12f
            setTextColor(orange)
            setPadding(0, 10, 0, 8)
        }
        root.addView(serviceStatus)
        root.addView(Button(this).apply {
            text = "Input lab"
            setOnClickListener {
                startActivity(android.content.Intent(this@MainActivity, LabActivity::class.java))
            }
        })

        root.addView(TextView(this).apply {
            text = "SAFE INPUT TEST"
            textSize = 12f
            setTextColor(orange)
            setPadding(0, 8, 0, 3)
        })
        testStatus = TextView(this).apply {
            textSize = 12f
            setTextColor(Color.WHITE)
            setPadding(0, 3, 0, 4)
        }
        root.addView(testStatus)
        testButton = Button(this).apply {
            setOnClickListener {
                val enabled = !(prefs.getBoolean("test_mode", false))
                prefs.edit().putBoolean("test_mode", enabled).apply()
                refreshTestStatus()
            }
        }
        root.addView(testButton)

        root.addView(TextView(this).apply {
            text = "KEY MAPS  •  Android key codes"
            textSize = 12f
            setTextColor(orange)
            setPadding(0, 8, 0, 3)
        })
        for (i in 1..3) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val code = EditText(this).apply {
                hint = "Key code"
                textSize = 13f
                setTextColor(Color.WHITE)
                setHintTextColor(Color.GRAY)
                inputType = 2
                setSingleLine(true)
                setText(prefs.getString("map_code_$i", "") ?: "")
            }
            val spinner = Spinner(this).apply {
                adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, labels)
                val saved = prefs.getString("map_action_$i", "BACK") ?: "BACK"
                setSelection(actions.indexOf(saved).coerceAtLeast(0))
            }
            codes.add(code)
            spinners.add(spinner)
            row.addView(code, LinearLayout.LayoutParams(0, 48, 1f))
            row.addView(spinner, LinearLayout.LayoutParams(0, 48, 1.4f))
            root.addView(row)
        }
        root.addView(Button(this).apply {
            text = "Save maps"
            setOnClickListener {
                val edit = prefs.edit()
                for (i in 0..2) {
                    edit.putString("map_code_${i + 1}", codes[i].text.toString().trim())
                    edit.putString("map_action_${i + 1}", actions[spinners[i].selectedItemPosition])
                }
                edit.apply()
                Toast.makeText(this@MainActivity, "Saved", Toast.LENGTH_SHORT).show()
            }
        })
        root.addView(TextView(this).apply {
            text = "Test mode only reports received key events. It never consumes them or runs your saved mappings. Original play, pause and skip commands pass through."
            textSize = 11f
            setTextColor(Color.GRAY)
            setPadding(0, 8, 0, 0)
        })
        setContentView(ScrollView(this).apply {
            setBackgroundColor(Color.rgb(13, 18, 29))
            addView(root)
        })
        refreshServiceStatus()
        refreshTestStatus()
    }

    override fun onResume() {
        super.onResume()
        prefs.registerOnSharedPreferenceChangeListener(prefsListener)
        if (::serviceStatus.isInitialized) refreshServiceStatus()
        if (::testStatus.isInitialized) refreshTestStatus()
    }

    override fun onPause() {
        prefs.unregisterOnSharedPreferenceChangeListener(prefsListener)
        super.onPause()
    }

    private fun refreshTestStatus() {
        val active = prefs.getBoolean("test_mode", false)
        val last = prefs.getString("last_test_key", null)
        testButton.text = if (active) "Stop input test" else "Start safe input test"
        testStatus.text = if (!active) {
            "Test mode is off"
        } else if (last.isNullOrBlank()) {
            "Listening… no key event received yet"
        } else {
            "Last event: $last"
        }
    }

    private fun refreshServiceStatus() {
        val manager = getSystemService(ACCESSIBILITY_SERVICE) as AccessibilityManager
        val active = manager.getEnabledAccessibilityServiceList(
            AccessibilityServiceInfo.FEEDBACK_ALL_MASK
        ).any { info ->
            info.resolveInfo.serviceInfo.packageName == packageName &&
                info.resolveInfo.serviceInfo.name == OpenBudKeyObserver::class.java.name
        }
        serviceStatus.text = if (active) {
            "Service: enabled"
        } else {
            "Service: not enabled on this TV"
        }
    }
}
