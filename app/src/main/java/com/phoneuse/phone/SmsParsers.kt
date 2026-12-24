package com.phoneuse.phone

import com.phoneuse.i18n.Digits

/**
 * One-time codes in notification and SMS text: [maskCodes] hides them on the phone before anything is stored or
 * reaches the model. Reading what a notification means is the model's job.
 */
object SmsParsers {
    // ---- verification codes ----------------------------------------------------------------------

    private val CODE_CONTEXT = Regex(
        "인증\\s*번호|인증\\s*코드|확인\\s*번호|본인\\s*확인|보안\\s*코드|(?<![A-Za-z])OTP(?![A-Za-z])|[Vv]erification|[Cc]ode|코드|" +
            "کد[\\u200c\\s]*ت[اأ]یید|کد[\\u200c\\s]*ورود|کد[\\u200c\\s]*فعال[\\u200c\\s]*سازی|کد[\\u200c\\s]*احراز[\\u200c\\s]*هویت|" +
            "کد[\\u200c\\s]*امنیتی|رمز[\\u200c\\s]*یک[\\u200c\\s]*بار[\\u200c\\s]*مصرف|رمز[\\u200c\\s]*پویا|رمز[\\u200c\\s]*دوم|رمز[\\u200c\\s]*ایستا|پس[\\u200c\\s]*ورد",
    )

    // Only treat ',', '٬' (U+066C), or '،' (U+060C) as thousands separators when adjacent to another digit;
    // a trailing comma followed by whitespace (e.g. "۱۲۳۴۵۶، لطفا...") must still mask the code.
    private val CODE = Regex(
        """(?<![0-9\u06F0-\u06F9\u0660-\u0669])(?<![0-9\u06F0-\u06F9\u0660-\u0669][,٬،])[0-9\u06F0-\u06F9\u0660-\u0669]{4,8}(?![0-9\u06F0-\u06F9\u0660-\u0669])(?![,٬،][0-9\u06F0-\u06F9\u0660-\u0669])(?![원]|(?:\s*(?:تومان|ریال)))""",
    )

    /** True for a one-time code text (인증번호, OTP, کد تایید, رمز پویا...). */
    fun isVerification(text: String): Boolean = CODE_CONTEXT.containsMatchIn(Digits.normalizeForMatch(text))

    /** In a one-time code text ([context] decides, e.g. title and text together), every 4–8 digit code (ASCII, Persian, or Arabic-Indic) becomes "●●●●●●"; other texts come back unchanged. */
    fun maskCodes(text: String, context: String = text): String =
        if (!isVerification(context)) text else CODE.replace(text) { "●".repeat(it.value.length) }
}
