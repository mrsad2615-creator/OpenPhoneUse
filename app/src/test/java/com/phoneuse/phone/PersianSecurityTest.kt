package com.phoneuse.phone

import com.phoneuse.memory.MemorySecrets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PersianSecurityTest {
    @Test fun masksPersianOtpAndDynamicBankCodesWithoutMaskingPrices() {
        val otp = "کد تایید شما: ۱۲۳۴۵۶ برای ورود به برنامه"
        assertTrue(SmsParsers.isVerification(otp))
        assertEquals("کد تایید شما: ●●●●●● برای ورود به برنامه", SmsParsers.maskCodes(otp))

        val bank = "رمز پویا: 748291 مبلغ ۵۰۰۰۰۰ ریال"
        assertTrue(SmsParsers.isVerification(bank))
        assertEquals("رمز پویا: ●●●●●● مبلغ ۵۰۰۰۰۰ ریال", SmsParsers.maskCodes(bank))

        val zwnj = "کد فعال‌سازی شما ۴۸۱۲ است"
        assertTrue(SmsParsers.isVerification(zwnj))
        assertEquals("کد فعال‌سازی شما ●●●● است", SmsParsers.maskCodes(zwnj))

        val regular = "سفارش شما به مبلغ ۵۰۰۰۰۰ تومان ارسال شد"
        assertEquals(regular, SmsParsers.maskCodes(regular))

        // Thousands separators (Persian ٬ U+066C and Arabic comma ، U+060C) must prevent price digits from being masked.
        val bankWithSep = "رمز پویا: ۷۴۸۲۹۱ مبلغ ۱٬۲۳۴٬۵۶۷ ریال مانده ۵۰۰،۰۰۰ تومان"
        assertEquals("رمز پویا: ●●●●●● مبلغ ۱٬۲۳۴٬۵۶۷ ریال مانده ۵۰۰،۰۰۰ تومان", SmsParsers.maskCodes(bankWithSep))

        val staticPin = "رمز ایستا: 94821 و کد امنیتی: 1234"
        assertTrue(SmsParsers.isVerification(staticPin))
        assertEquals("رمز ایستا: ●●●●● و کد امنیتی: ●●●●", SmsParsers.maskCodes(staticPin))
    }

    @Test fun normalizesPersianAndArabicIndicPhoneNumbers() {
        assertEquals("09123456789", SmsTool.normalizeNumber("۰۹۱۲ ۳۴۵ ۶۷۸۹"))
        assertEquals("+989123456789", SmsTool.normalizeNumber("+۹۸ ۹۱۲-۳۴۵-۶۷۸۹"))
        assertEquals("09123456789", SmsTool.normalizeNumber("٠٩١٢٣٤٥٦٧٨٩"))
    }

    @Test fun memorySecretsRefusesPersianCardAndPasswordsButAllowsCryptoMention() {
        // Luhn-valid Visa test number rendered in Persian digits.
        assertNotNull(MemorySecrets.refusal("شماره کارت من ۴۱۱۱ ۱۱۱۱ ۱۱۱۱ ۱۱۱۱ است"))
        assertNotNull(MemorySecrets.refusal("رمز عبور من: ۱۲۳۴۵۶"))
        assertNotNull(MemorySecrets.refusal("کد تایید ۴۸۲۹۱۵"))
        assertNotNull(MemorySecrets.refusal("گذرواژه ایمیل: Abc12345"))
        // Valid Iranian Shaba / IBAN (ISO 7064 mod 97 = 1), ASCII and Persian digits.
        assertNotNull(MemorySecrets.refusal("شماره شبا من IR82 0540 1026 8002 0817 9090 02 است"))
        assertNotNull(MemorySecrets.refusal("شماره شبا IR۸۲۰۵۴۰۱۰۲۶۸۰۰۲۰۸۱۷۹۰۹۰۰۲"))
        // Invalid IBAN check digits should not trigger IBAN refusal.
        assertNull(MemorySecrets.refusal("کد پیگیری بسته IR000540102680020817909002"))
        // Valid Iranian National ID (mod-11 check digit = 8) with context.
        assertNotNull(MemorySecrets.refusal("کد ملی من ۰۰۸۴۵۷۵۹۴۸ است"))
        // All-same digits or bad check digit should not falsely trigger National ID refusal.
        assertNull(MemorySecrets.refusal("کد ملی نمونه 1111111111"))
        assertNull(MemorySecrets.refusal("کد ملی نمونه 0084575949"))
        // Crypto discussion without a secret value should not trigger refusal.
        assertNull(MemorySecrets.refusal("کاربر به اخبار رمز ارز علاقه دارد"))
    }
}
