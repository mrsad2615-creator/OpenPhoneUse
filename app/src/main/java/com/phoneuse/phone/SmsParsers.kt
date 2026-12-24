package com.phoneuse.phone

/**
 * One-time codes in notification and SMS text: [maskCodes] hides them on the phone before anything is stored or
 * reaches the model. Reading what a notification means is the model's job.
 */
object SmsParsers {
    // ---- verification codes ----------------------------------------------------------------------

    private val CODE_CONTEXT = Regex(
        "인증\\s*번호|인증\\s*코드|확인\\s*번호|본인\\s*확인|보안\\s*코드|OTP|[Vv]erification|[Cc]ode|코드|" +
            "کد\\s*ت[اأ]یید|کد\\s*ورود|کد\\s*فعال[\\u200c\\s]*سازی|کد\\s*احراز\\s*هویت|کد\\s*امنیتی|رمز\\s*یکبار\\s*مصرف|رمز\\s*پویا|رمز\\s*دوم|رمز\\s*ایستا",
    )
    private val CODE = Regex("""(?<![0-9\u06F0-\u06F9\u0660-\u0669,٬،])[0-9\u06F0-\u06F9\u0660-\u0669]{4,8}(?![0-9\u06F0-\u06F9\u0660-\u0669,٬،원]|(?:\s*(?:تومان|ریال)))""")

    /** True for a one-time code text (인증번호, OTP, کد تایید, رمز پویا...). */
    fun isVerification(text: String): Boolean = CODE_CONTEXT.containsMatchIn(text)

    /** In a one-time code text ([context] decides, e.g. title and text together), every 4–8 digit code (ASCII, Persian, or Arabic-Indic) becomes "●●●●●●"; other texts come back unchanged. */
    fun maskCodes(text: String, context: String = text): String =
        if (!isVerification(context)) text else CODE.replace(text) { "●".repeat(it.value.length) }
}
