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
        // Crypto discussion without a secret value should not trigger refusal.
        assertNull(MemorySecrets.refusal("کاربر به اخبار رمز ارز علاقه دارد"))
    }
}
