package com.ninjacreates.openbud.tv

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("openbud", MODE_PRIVATE) }
    private val fields = mutableMapOf<Int, EditText>()
    private val actions = listOf("HOME", "BACK", "SCROLL_UP", "SCROLL_DOWN", "YOUTUBE")
    private val labels = listOf("Open TV home", "Go back", "Scroll up", "Scroll down", "Open YouTube")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bg = Color.rgb(12, 17, 29)
        val panel = Color.rgb(25, 34, 51)
        val accent = Color.rgb(255, 145, 77)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 24, 28, 24)
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val brand = TextView(this).apply {
            text = "OPENBUD  /  TV MODE"
            textSize = 13f
            setTextColor(accent)
            typeface = Typeface.DEFAULT_BOLD
        }
        val title = TextView(this).apply {
            text = "Your earbuds. Your TV."
            textSize = 28f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setPadding(0, 12, 0, 8)
        }
        val intro = TextView(this).apply {
            text = "A companion for Bluetooth controls. Original boAt controls are passed through unchanged."
            textSize = 15f
            setTextColor(Color.LTGRAY)
        }
        content.addView(brand)
        content.addView(title)
        content.addView(intro)
        content.addView(section("1  /  Connect & enable"))
        content.addView(body("Enable OpenBud in Android Accessibility settings once. Keep your Immortal 171 paired directly to the TV."))
        val settingsButton = Button(this).apply {
            text = "OPEN ACCESSIBILITY SETTINGS"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        content.addView(settingsButton)
        content.addView(section("2  /  Custom event mapping"))
        content.addView(body("Enter a key code observed in the OpenBudTV log, then choose an action. Leave fields blank until you have tested the earbuds. Media keys are protected and cannot be remapped here."))
        val mappingRows = listOf(
            Triple(1, "Event key code A", "map_code_1"),
            Triple(2, "Event key code B", "map_code_2"),
            Triple(3, "Event key code C", "map_code_3")
        )
        mappingRows.forEach { (index, label, key) ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(14, 12, 14, 12)
                setBackgroundColor(panel)
            }
            val name = TextView(this).apply { text = label; textSize = 14f; setTextColor(Color.WHITE) }
            val input = EditText(this).apply {
                hint = "Android key code (e.g. 23)"
                setHintTextColor(Color.GRAY)
                setTextColor(Color.WHITE)
                inputType = 2
                setSingleLine(true)
                setText(prefs.getString(key, "") ?: "")
            }
            fields[index] = input
            val spinner = Spinner(this)
            spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)
            val savedAction = prefs.getString("map_action_$index", "BACK") ?: "BACK"
            spinner.setSelection(actions.indexOf(savedAction).coerceAtLeast(0))
            row.addView(name)
            row.addView(input)
            row.addView(spinner)
            content.addView(row)
            content.addView(space(8))
            input.tag = spinner
        }
        val save = Button(this).apply {
            text = "SAVE GESTURE MAPPINGS"
            setOnClickListener {
                val editor = prefs.edit()
                fields.forEach { (index, input) ->
                    editor.putString("map_code_$index", input.text.toString().trim())
                    val spinner = input.tag as Spinner
                    editor.putString("map_action_$index", actions[spinner.selectedItemPosition])
                }
                editor.apply()
                Toast.makeText(this@MainActivity, "Mappings saved", Toast.LENGTH_SHORT).show()
            }
        }
        content.addView(save)
        content.addView(section("3  /  One earbud or two"))
        content.addView(body("Mono use is supported automatically: OpenBud listens for events from the connected Bluetooth audio device, whether you wear one bud or both. The TV may not identify which physical bud sent an event."))
        content.addView(section("Background & privacy"))
        content.addView(body("The accessibility service only handles configured non-media key events. It does not read screen content or send data over the network. Android controls the service lifecycle; this prototype cannot safely force-stop its own accessibility service whenever Bluetooth disconnects. With no mapped event arriving, it does no gesture work."))
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun section(text: String) = TextView(this).apply {
        this.text = text
        textSize = 18f
        setTextColor(Color.rgb(255, 145, 77))
        typeface = Typeface.DEFAULT_BOLD
        setPadding(0, 24, 0, 10)
    }

    private fun body(text: String) = TextView(this).apply {
        this.text = text
        textSize = 14f
        setTextColor(Color.LTGRAY)
        setPadding(0, 0, 0, 14)
    }

    private fun space(height: Int) = TextView(this).apply {
        this.height = height
    }
}
