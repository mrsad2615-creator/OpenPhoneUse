package com.phoneuse.i18n

import com.phoneuse.agent.ModelRetry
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
}
