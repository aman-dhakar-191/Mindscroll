package io.github.amandhakar.banklab

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * Three accessibility services that do nothing. They differ only in what their XML declares, so
 * switching them on one at a time shows whether a bank app reacts to the declaration or only to
 * the fact that a service from this app is running. They run in their own process (see the
 * manifest). Whether Android is actually running one is read from AccessibilityManager on the
 * app's screen, not from anything the service writes.
 */
abstract class LabService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit
}

class EmptyService : LabService()

class ContactsLikeService : LabService()

class ScreenReadingService : LabService()
