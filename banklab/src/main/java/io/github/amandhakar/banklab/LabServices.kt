package io.github.amandhakar.banklab

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.view.accessibility.AccessibilityEvent

/**
 * Three accessibility services that do nothing. They differ only in what their XML declares, so
 * switching them on one at a time shows whether a bank app reacts to the declaration or only to
 * the fact that a service from this app is on. Each one notes when the system connected it, so the
 * app can show "running" and not just "switched on".
 */
abstract class LabService : AccessibilityService() {
    abstract val key: String

    override fun onServiceConnected() {
        prefs(this).edit().putLong(key, System.currentTimeMillis()).apply()
    }

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        prefs(this).edit().remove(key).apply()
        return super.onUnbind(intent)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    companion object {
        fun prefs(context: Context) = context.getSharedPreferences("connected", Context.MODE_PRIVATE)
    }
}

class EmptyService : LabService() { override val key = "A" }

class ContactsLikeService : LabService() { override val key = "B" }

class ScreenReadingService : LabService() { override val key = "C" }
