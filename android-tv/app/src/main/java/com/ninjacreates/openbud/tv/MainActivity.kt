package com.ninjacreates.openbud.tv

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("openbud", MODE_PRIVATE) }
    private val actions = listOf("BACK", "HOME", "SCROLL_UP", "SCROLL_DOWN", "YOUTUBE")
    private val labels = listOf("Back", "TV Home", "Scroll up", "Scroll down", "YouTube")
    private val codes = mutableListOf<EditText>()
    private val spinners = mutableListOf<Spinner>()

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
            text = "Small companion. Original earbud media controls stay untouched."
            textSize = 12f
            setTextColor(Color.LTGRAY)
        })
        root.addView(Button(this).apply {
            text = "Enable OpenBud"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        root.addView(TextView(this).apply {
            text = "GESTURE MAPS  •  Enter detected Android key codes"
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
            text = "Save"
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
            text = "Mono or stereo works the same: mappings use events the TV receives. The service stays idle between events. Disconnecting Bluetooth does not disable Android's accessibility permission."
            textSize = 11f
            setTextColor(Color.GRAY)
            setPadding(0, 8, 0, 0)
        })
        setContentView(root)
    }
}
