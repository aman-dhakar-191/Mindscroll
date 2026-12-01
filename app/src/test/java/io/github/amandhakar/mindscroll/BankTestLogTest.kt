package io.github.amandhakar.mindscroll

import android.view.accessibility.AccessibilityEvent
import io.github.amandhakar.mindscroll.service.BankTestLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BankTestLogTest {
    @Test
    fun scrollLineCarriesPositionsAndWhetherTheScreenIsHidden() {
        assertEquals(
            "bank test: Instagram scroll ViewPager2 pos 3-3/7 dy 2398 (screen hidden)",
            BankTestLog.describe("Instagram", AccessibilityEvent.TYPE_VIEW_SCROLLED, "androidx.viewpager2.widget.ViewPager2", 3, 3, 7, 2398, false),
        )
    }

    @Test
    fun screenLineNamesTheClass() {
        assertEquals(
            "bank test: Instagram screen MainActivity (screen readable)",
            BankTestLog.describe("Instagram", AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED, "com.instagram.mainactivity.MainActivity", -1, -1, -1, 0, true),
        )
    }

    @Test
    fun otherEventsAreNotLogged() {
        assertNull(BankTestLog.describe("Instagram", AccessibilityEvent.TYPE_VIEW_CLICKED, null, 0, 0, 0, 0, false))
    }

    @Test
    fun missingClassShowsQuestionMark() {
        assertEquals(
            "bank test: YouTube scroll ? pos 0-0/0 dy 0 (screen hidden)",
            BankTestLog.describe("YouTube", AccessibilityEvent.TYPE_VIEW_SCROLLED, null, 0, 0, 0, 0, false),
        )
    }
}
