package com.ninjacreates.openbud.tv

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Rolling on-device test log, newest first. */
object LabLog {
    fun prefs(c: Context) = c.getSharedPreferences("openbud_lab", Context.MODE_PRIVATE)

    @Synchronized
    fun add(c: Context, line: String) {
        val time = SimpleDateFormat("dd HH:mm:ss.SSS", Locale.US).format(Date())
        val old = prefs(c).getString("log", "") ?: ""
        val all = (listOf("$time  $line") + old.lines()).take(200).joinToString("\n")
        prefs(c).edit().putString("log", all).apply()
        android.util.Log.i("OpenBudLab", line)
    }
}
