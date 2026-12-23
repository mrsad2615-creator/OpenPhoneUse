package com.phoneuse.screen

import com.phoneuse.agent.ScreenJournal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PersianScreenTest {
    private fun node(cls: String, text: String?, path: List<Int> = listOf(0)) = UiNode(
        windowId = 1, path = path, className = cls, text = text, contentDescription = null,
        hint = null, viewId = null, bounds = Bounds(0, 0, 200, 80),
    )

    private fun snap(vararg nodes: UiNode) = ScreenSnapshot(
        packageName = "ir.sample.app", displayWidth = 1080, displayHeight = 2400, roots = nodes.toList(),
    )

    @Test fun detectsPersianLoadingIndicators() {
        assertTrue(ScreenBusy.isBusy(snap(node("android.widget.TextView", "در حال بارگذاری..."))))
        assertTrue(ScreenBusy.isBusy(snap(node("android.widget.TextView", "لطفاً صبر کنید"))))
        assertTrue(ScreenBusy.isBusy(snap(node("android.widget.TextView", "در حال اتصال"))))
        assertFalse(ScreenBusy.isBusy(snap(node("android.widget.TextView", "این یک پیام طولانی است که فقط درباره بارگذاری یک فایل صحبت می‌کند"))))
    }

    @Test fun stabilityHashIgnoresTickingPersianClocks() {
        val t1 = snap(node("android.widget.TextView", "۱۲:۳۴"))
        val t2 = snap(node("android.widget.TextView", "۱۲:۳۵"))
        assertEquals(TreeCompressor.stabilityHash(t1), TreeCompressor.stabilityHash(t2))
    }

    @Test fun screenJournalDetectsLoopsEvenWithPersianDigits() {
        val journal = ScreenJournal()
        val s1 = TreeCompressor.compress(snap(node("android.widget.TextView", "زمان ۱۲:۳۴")))
        val s2 = TreeCompressor.compress(snap(node("android.widget.TextView", "زمان ۱۲:۳۵")))
        assertEquals(ScreenJournal.fingerprint(s1), ScreenJournal.fingerprint(s2))

        val before = TreeCompressor.compress(snap(node("android.widget.TextView", "صفحه اصلی")))
        val after = TreeCompressor.compress(snap(node("android.widget.TextView", "صفحه اصلی")))
        journal.revisit(1, "tap [1]", after, from = before)
        val note = journal.revisit(2, "tap [1]", after, from = before)
        assertNotNull(note)
        assertTrue(note!!.contains("Loop:"))
        assertNotNull(journal.loopRefusal("tap [1]", from = before))
    }
}
