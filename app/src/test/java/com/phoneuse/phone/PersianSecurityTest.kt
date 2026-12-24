package com.phoneuse.phone

import com.phoneuse.memory.MemorySecrets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

        // Trailing Persian/English comma followed by whitespace must STILL mask the OTP (never leak).
        val trailingPersianComma = "کد تایید شما: ۱۲۳۴۵۶، تا ۲ دقیقه معتبر است"
        assertEquals("کد تایید شما: ●●●●●●، تا ۲ دقیقه معتبر است", SmsParsers.maskCodes(trailingPersianComma))
        val trailingEnglishComma = "Your OTP is 784512, do not share it"
        assertEquals("Your OTP is ●●●●●●, do not share it", SmsParsers.maskCodes(trailingEnglishComma))
        // ZWNJ and Arabic-keyboard variants (`ك`/`ي`) plus Arabic-Indic digits.
        assertEquals("کد\u200cتایید: ●●●●●●", SmsParsers.maskCodes("کد\u200cتایید: ۱۲۳۴۵۶"))
        assertEquals("رمز\u200cیک\u200cبار\u200cمصرف: ●●●●●", SmsParsers.maskCodes("رمز\u200cیک\u200cبار\u200cمصرف: ۹۸۷۶۵"))
        assertEquals("كد تاييد: ●●●●●●", SmsParsers.maskCodes("كد تاييد: ١٢٣٤٥٦"))
        // Must not trigger on uppercase "OTP" embedded inside another English word.
        assertFalse(SmsParsers.isVerification("FOOTPRINT 123456"))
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
        // Crypto discussion without a secret value should not trigger refusal (including ZWNJ).
        assertNull(MemorySecrets.refusal("کاربر به اخبار رمز ارز علاقه دارد"))
        assertNull(MemorySecrets.refusal("کاربر به اخبار رمز\u200cارز علاقه دارد"))
        assertNull(MemorySecrets.refusal("My opinion 12345 is positive"))
        // Adversarial variants: mixed digits, NBSP, ZWNJ, Arabic keyboard `ك`/`ي`, and API keys/tokens.
        assertNotNull(MemorySecrets.refusal("شماره کارت ۴111\u00a01111\u00a01111\u00a01111"))
        assertNotNull(MemorySecrets.refusal("شماره\u200cشبا IR82\u00a00540\u00a01026\u00a08002\u00a00817\u00a09090\u00a002"))
        assertNotNull(MemorySecrets.refusal("کد\u200cملی من ۰۰۸۴۵۷۵۹۴۸"))
        assertNotNull(MemorySecrets.refusal("كد ملي من ٠٠٨٤٥٧٥٩٤٨"))
        assertNotNull(MemorySecrets.refusal("پس\u200cورد من: 123456"))
        assertNotNull(MemorySecrets.refusal("sk-proj-abcdefghijklmnopqrstuvwxyz1234"))
        assertNotNull(MemorySecrets.refusal("AIzaSyD-abcdefghijklmnopqrstuvwxyz123456"))
        assertNotNull(MemorySecrets.refusal("Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9"))
    }

    @Test fun masksZeroWidthBidiTatweelAndFullwidthObfuscatedSecrets() {
        assertEquals("ک\u200Bد تایید: ●●●●●●", SmsParsers.maskCodes("ک\u200Bد تایید: 1\u200B2\u200B3\u200B4\u200B5\u200B6"))
        assertEquals("کد تایید: ●●●●●●", SmsParsers.maskCodes("کد تایید: ۱\u200E۲\u200F۳\u0640۴\uFEFF۵\u00AD۶"))
        assertEquals("کد تایید: ●●●●●●", SmsParsers.maskCodes("کد تایید: \uFF11\uFF12\uFF13\uFF14\uFF15\uFF16"))
        assertEquals("O\u200BTP: \u202A●●●●", SmsParsers.maskCodes("O\u200BTP: \u202A9\u20668\u20697\u202C6"))
        assertNotNull(MemorySecrets.refusal("s\u200Bk-proj-abcdefghijklmnopqrstuvwxyz1234"))
        assertNotNull(MemorySecrets.refusal("b\u200Be\u200Ba\u200Brer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9"))
        assertNotNull(MemorySecrets.refusal("ک\u200Bد\u200B م\u200Bلی: \uFF10\uFF10\uFF18\uFF14\uFF15\uFF17\uFF15\uFF19\uFF14\uFF18"))
        assertNotNull(MemorySecrets.refusal("رمز\u0640پویا: \uFF17\uFF14\uFF18\uFF12"))
    }
}
