package com.phoneuse.i18n

import com.phoneuse.agent.FixedSend
import com.phoneuse.agent.ModelRetry
import com.phoneuse.routine.Routine
import com.phoneuse.routine.RoutineAction
import com.phoneuse.routine.RoutineEvent
import com.phoneuse.routine.RoutinePrompt
import com.phoneuse.routine.Trigger
import com.phoneuse.ui.chat.conversationTime
import com.phoneuse.ui.usage.UsageText
import com.phoneuse.usage.DayUsage
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class PersianTest {
    private val prevKo = Lang.korean
    private val prevAr = Lang.arabic
    private val prevFa = Lang.persian

    @After fun restore() {
        Lang.korean = prevKo
        Lang.arabic = prevAr
        Lang.persian = prevFa
    }

    @Test fun recognizesPersianLocalesAndExposesNameAndTag() {
        assertTrue(Lang.isPersian(Locale.forLanguageTag("fa")))
        assertTrue(Lang.isPersian(Locale.forLanguageTag("fa-IR")))
        assertTrue(Lang.isPersian(Locale.forLanguageTag("fa-AF")))
        assertFalse(Lang.isPersian(Locale.forLanguageTag("ar-EG")))
        assertFalse(Lang.isPersian(Locale.KOREA))

        Lang.korean = false
        Lang.arabic = false
        Lang.persian = true
        assertEquals("Persian", Lang.name)
        assertEquals("fa", Lang.tag)
        assertEquals("تنظیمات", tr("Settings", "설정"))
        assertEquals("OpenPhoneUse", tr("OpenPhoneUse", "OpenPhoneUse"))
    }

    @Test fun translatesTemplatesWithPersianNumerals() {
        assertEquals("۶ ثانیه", PersianStrings.translate("6 seconds"))
        assertEquals("در حال انجام · مرحله ۳", PersianStrings.translate("Working · step 3"))
        assertEquals("۲ فعال", PersianStrings.translate("2 on"))
        assertEquals("دسترسی «میکروفون» لازم است", PersianStrings.translate("Microphone permission needed"))
    }

    @Test fun digitsHelperNormalizesPersianAndArabicIndicDigits() {
        assertEquals("0123456789", Digits.toAsciiDigits("۰۱۲۳۴۵۶۷۸۹"))
        assertEquals("0123456789", Digits.toAsciiDigits("٠١٢٣٤٥٦٧٨٩"))
        assertEquals("۰۹۱۲۳۴۵۶۷۸۹", Digits.toPersianDigits("09123456789"))
        assertEquals("ساعت :", Digits.stripDigits("ساعت ۱۲:۳۴"))
        assertEquals("00:00", Digits.replaceDigits("۱۲:۳۴", '0'))
        assertEquals("00:00", Digits.replaceDigits("12:34", '0'))
        val ascii = "plain text"
        assertSame(ascii, Digits.toAsciiDigits(ascii))
        assertSame(ascii, Digits.stripDigits(ascii))
    }

    @Test fun overflowNoticeRecognizesPersianMessage() {
        val fa = PersianStrings.translate(
            "This conversation got long, so I'll pick up fresh from your next request. Please send it again.",
        )
        assertTrue(ModelRetry.overflowNotice(fa))
    }

    @Test fun translatesOverlayBubbleTemplatesAndPersianDates() {
        assertEquals("↑ انتقال پنل به بالا", PersianStrings.translate("↑ Move panel up"))
        assertEquals("↓ انتقال پنل به پایین", PersianStrings.translate("↓ Move panel down"))
        assertEquals("بستن Skydive", PersianStrings.translate("Close Skydive"))
        assertEquals("به خاطر سپرده شد: قهوه", PersianStrings.translate("Remembered: قهوه"))
        assertEquals("۲ از ۵ فایل منطبق جابه‌جا شد.", PersianStrings.translate("Moved 2 of 5 matching files."))
        assertEquals("ورودی ۱,۲۰۰ · خروجی ۳۴۰ توکن", PersianStrings.translate("1,200 tokens in, 340 out"))
        assertEquals("۱۵ دقیقه قبل · ۰۹:۴۵", PersianStrings.translate("15 min before · 09:45"))
        assertEquals("لغو توکن ممکن نشد (HTTP 500)", PersianStrings.translate("Couldn't revoke the token (HTTP 500)"))

        Lang.korean = false
        Lang.arabic = false
        Lang.persian = true
        val zone = ZoneId.of("Asia/Tehran")
        val now = ZonedDateTime.of(2026, 12, 23, 14, 30, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals("۱۴:۳۰", conversationTime(now, now, zone))
        val twoDaysAgo = ZonedDateTime.of(2026, 12, 21, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals("دوشنبه", conversationTime(twoDaysAgo, now, zone))
        assertEquals("امروز", UsageText.dayLabel(DayUsage(LocalDate.of(2026, 12, 23), emptyMap(), 0, 0), isToday = true))

        val routine = Routine(id = 1, title = "صبح", trigger = Trigger.Time(8, 0), action = RoutineAction.Ask("سلام بگو"))
        val built = RoutinePrompt.build(routine, "سلام بگو", RoutineEvent.Manual, zone, fixedSend = FixedSend("علی", "سلام"))
        assertTrue(built.contains("در این روتین کاربر فقط ارسال «سلام» به «علی»"))
    }
}
