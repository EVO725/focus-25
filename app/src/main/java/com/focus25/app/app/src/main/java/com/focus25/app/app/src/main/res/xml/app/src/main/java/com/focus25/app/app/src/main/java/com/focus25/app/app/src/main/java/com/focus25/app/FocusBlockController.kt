
package com.focus25.app

import android.content.Context
import android.content.Intent

object FocusBlockController {

    private const val PREFS = "focus25"
    private const val BLOCKING = "blocking"

    fun setBlocking(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(BLOCKING, enabled)
            .apply()
    }

    fun isBlocking(context: Context): Boolean {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(BLOCKING, false)
    }

    fun stop(context: Context) {
        setBlocking(context, false)
    }

    fun start(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val apps = prefs.getStringSet("blocked_apps", emptySet()) ?: emptySet()

        if (apps.isNotEmpty()) {
            setBlocking(context, true)
        }
    }

    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(
            android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS
        )
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
