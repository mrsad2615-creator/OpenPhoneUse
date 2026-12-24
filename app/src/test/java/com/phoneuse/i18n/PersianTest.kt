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

    @Test fun coversSettingsRoutinesFeaturesAndDynamicTemplatesInPersian() {
        assertEquals("ذخیره نشد: شبیه کلید API یا توکن دسترسی است. حافظه به‌صورت متن ساده برای مدل ارسال می‌شود، بنابراین اطلاعات احراز هویت هرگز ذخیره نمی‌شوند",
            PersianStrings.translate("Not remembered: it looks like an API key or access token. Memories are plain text sent to the model, so credentials are never kept"))
        assertEquals("دوباره", PersianStrings.translate("Again"))
        assertEquals("پیشنهادشده برای شما", PersianStrings.translate("Suggested for you"))
        assertEquals("سرویس دسترسی‌پذیری خاموش شد", PersianStrings.translate("Accessibility service was turned off"))
        assertEquals("ورود با مرورگر", PersianStrings.translate("Sign in with browser"))
        assertEquals("سرور MCP به‌موقع پاسخ نداد", PersianStrings.translate("The MCP server didn't answer in time"))
        assertEquals("۵ دقیقه پیش", PersianStrings.translate("As of 5 min ago"))
        assertEquals("بازنشانی تا ۲ ساعت دیگر", PersianStrings.translate("resets in 2 h"))
        assertEquals("۳ گفتگو حذف شود؟", PersianStrings.translate("Delete 3 chats?"))
        assertEquals("۳ گفتگو · ۲ پیوست", PersianStrings.translate("3 conversations · 2 attachments"))
        assertEquals("وقتی به «خانه» می‌رسم", PersianStrings.translate("When I arrive at خانه"))
        assertEquals("فقط ۳ صفحه اول PDF پیوست شد", PersianStrings.translate("Attached only the first 3 pages of the PDF"))
        assertEquals("دسترسی «میکروفون» مجاز نشد", PersianStrings.translate("Microphone permission wasn't allowed"))
        assertEquals("۴ ابزار", PersianStrings.translate("4 tools"))
        assertEquals("OpenPhoneUse", PersianStrings.translate("OpenPhoneUse"))
        assertEquals("سریع", PersianStrings.translate("Fast"))
        assertEquals("مدل: GPT-5, حالت سریع. تغییر", PersianStrings.translate("Model: GPT-5, حالت سریع. Change"))
        assertEquals("کوتاه‌کردن مدت نگهداری به «30 days» باعث حذف فوری ۴ گفتگوی قدیمی‌تر می‌شود. این کار قابل بازگشت نیست.",
            PersianStrings.translate("Shortening the retention to ‘30 days’ deletes 4 older chats right away. This can't be undone."))
        assertEquals("«تهران» روی نقشه پیدا نشد. نشانی را امتحان کنید",
            PersianStrings.translate("Couldn't find 'تهران' on the map. Try an address"))
        assertEquals("جستجوی نقشه · ولیعصر", PersianStrings.translate("Map search · ولیعصر"))
        assertEquals("روتین‌هایی که با اعلان یا رویداد دستگاه شروع می‌شوند و از مدل استفاده می‌کنند، بین هر اجرا حداقل ۱۰ دقیقه صبر می‌کنند.",
            PersianStrings.translate("Routines started by a notification or device that use the model wait at least 10 minutes between runs."))
        assertEquals("دریافت توکن ناموفق بود (HTTP ۴۰۱، invalid_grant)",
            PersianStrings.translate("Couldn't get a token (HTTP 401, invalid_grant)"))
        assertEquals("خطای سرور ورود (HTTP ۵۰۳)", PersianStrings.translate("Sign-in server error (HTTP 503)"))
        assertEquals("به‌دلیل خطای شبکه دریافت توکن انجام نشد",
            PersianStrings.translate("Couldn't get a token because of a network error"))
        assertEquals("تازه‌سازی توکن Notion انجام نشد. کمی بعد دوباره تلاش کنید",
            PersianStrings.translate("Couldn't refresh the Notion token. Please try again in a moment"))
        assertEquals("باید دوباره به Gmail وارد شوید (اتصال‌دهنده‌ها › مدیریت)",
            PersianStrings.translate("You need to sign in to Gmail again (Connectors › Manage)"))
        assertEquals("ارسال ایمیل: a@b.com · «Hi» — «Body»",
            PersianStrings.translate("Send mail: a@b.com · \"Hi\" — \"Body\""))
        assertEquals("تنظیم عکس شماره ۲ به‌عنوان تصویر زمینه",
            PersianStrings.translate("Set photo #2 as my wallpaper"))
        assertEquals("پیش‌نمایش روتین صبح", PersianStrings.translate("Routine preview صبح"))
        assertEquals("در زمان شروع · ۰۸:۰۰", PersianStrings.translate("At start · ۰۸:۰۰"))
        assertEquals("انتخاب کافه", PersianStrings.translate("Select کافه"))
        assertEquals("تماس با علی", PersianStrings.translate("Call علی"))
    }

    @Test fun normalizeForMatchHandlesArabicKeyboardAndNbsp() {
        assertEquals("کد ملی 0084575948", Digits.normalizeForMatch("كد ملي ٠٠٨٤٥٧٥٩٤٨"))
        assertEquals("شماره کارت 4111 1111", Digits.normalizeForMatch("شماره\u00a0كارت ۴۱۱۱\u00a0۱۱۱۱"))
        assertEquals("کد\u200cتایید 1234", Digits.normalizeForMatch("ک\u200Bد\u200cت\u200Eای\u200Fی\u0640د \uFF11\uFF12\uFF13\uFF14\uFEFF\u00AD"))
        val plain = "hello world"
        assertSame(plain, Digits.normalizeForMatch(plain))
    }
}
