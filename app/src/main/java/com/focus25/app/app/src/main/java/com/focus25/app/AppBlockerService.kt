
package com.focus25.app

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class AppBlockerService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return
        }

        val packageName = event.packageName?.toString() ?: return

        val prefs = getSharedPreferences("focus25", Context.MODE_PRIVATE)

        val blocking = prefs.getBoolean("blocking", false)
        if (!blocking) return

        val blockedApps = prefs.getStringSet("blocked_apps", emptySet())
            ?: emptySet()

        if (
            packageName in blockedApps &&
            packageName != this.packageName
        ) {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            startActivity(intent)
        }
    }

    override fun onInterrupt() {}
}
