package io.github.amandhakar.mindscroll.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import io.github.amandhakar.mindscroll.tracker.DetectionLog
import io.github.amandhakar.mindscroll.tracker.TrackedApps

/**
 * Experiment, not a tracker. Bank apps refuse to open while the reel counter's service is on,
 * yet open with the Contacts app's helper on, which can't read window content. This service
 * declares the same little (see `accessibility_bank_test.xml`), so turning the counter off and
 * this on shows whether that is the difference. It counts nothing and draws nothing: it writes
 * what a scroll event still carries without screen access to the detection log, to judge whether
 * reels could be counted this way.
 */
class BankTestService : AccessibilityService() {
    private val lastLine = mutableMapOf<String, String>()

    override fun onServiceConnected() {
        super.onServiceConnected()
        DetectionLog.add("bank test: on (can't read the screen); watching ${TrackedApps.packages.value.size} apps")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        val pkg = event.packageName?.toString() ?: return
        if (pkg !in TrackedApps.packages.value) return
        val line = BankTestLog.describe(
            app = TrackedApps.label(pkg),
            type = event.eventType,
            className = event.className?.toString(),
            fromIndex = event.fromIndex,
            toIndex = event.toIndex,
            itemCount = event.itemCount,
            deltaY = if (android.os.Build.VERSION.SDK_INT >= 28) event.scrollDeltaY else 0,
            hasSource = event.source != null,
        ) ?: return
        // Scroll events repeat many times per swipe; log only when something changed.
        val key = "$pkg|${event.eventType}"
        if (lastLine[key] == line) return
        lastLine[key] = line
        DetectionLog.add(line)
    }

    override fun onInterrupt() {}

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        DetectionLog.add("bank test: off")
        return super.onUnbind(intent)
    }
}

/** Log lines for [BankTestService], kept apart so they can be tested without Android. */
object BankTestLog {
    fun describe(
        app: String,
        type: Int,
        className: String?,
        fromIndex: Int,
        toIndex: Int,
        itemCount: Int,
        deltaY: Int,
        hasSource: Boolean,
    ): String? {
        val cls = className?.substringAfterLast('.') ?: "?"
        val screen = if (hasSource) "screen readable" else "screen hidden"
        return when (type) {
            AccessibilityEvent.TYPE_VIEW_SCROLLED ->
                "bank test: $app scroll $cls pos $fromIndex-$toIndex/$itemCount dy $deltaY ($screen)"
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ->
                "bank test: $app screen $cls ($screen)"
            else -> null
        }
    }
}
