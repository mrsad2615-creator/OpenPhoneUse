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
    // Match ASCII, Persian, Arabic-Indic, and fullwidth digits, including invisible/bidi/Tatweel chars between digits.
    private const val DIGIT = """0-9\u06F0-\u06F9\u0660-\u0669\uFF10-\uFF19"""
    private const val INVISIBLE = """\u200B\u200D\u200E\u200F\u061C\u0640\u00AD\uFEFF\u202A-\u202E\u2066-\u2069"""
    private val CODE = Regex(
        """(?<![$DIGIT])(?<![$DIGIT][,٬،])[$DIGIT](?:[$INVISIBLE]*[$DIGIT]){3,7}(?![$DIGIT])(?![,٬،][$DIGIT])(?![원]|(?:\s*(?:تومان|ریال)))""",
    )

    /** True for a one-time code text (인증번호, OTP, کد تایید, رمز پویا...). */
    fun isVerification(text: String): Boolean = CODE_CONTEXT.containsMatchIn(Digits.normalizeForMatch(text))

    /** In a one-time code text ([context] decides, e.g. title and text together), every 4–8 digit code (ASCII, Persian, Arabic-Indic, or fullwidth, even with invisible chars between digits) becomes "●●●●●●"; other texts come back unchanged. */
    fun maskCodes(text: String, context: String = text): String =
        if (!isVerification(context)) text else CODE.replace(text) { m -> "●".repeat(m.value.count { it in '0'..'9' || it in '\u06F0'..'\u06F9' || it in '\u0660'..'\u0669' || it in '\uFF10'..'\uFF19' }) }
}
