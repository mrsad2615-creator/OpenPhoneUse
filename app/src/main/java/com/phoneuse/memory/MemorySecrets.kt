package com.phoneuse.memory

import com.phoneuse.i18n.Digits
import com.phoneuse.i18n.tr

/** A memory refused because it holds a secret; the message says why (the model relays it to the user). */
class SecretInMemoryException(message: String) : IllegalArgumentException(message)

/**
 * Secrets never go into memory: memories are stored as plain text in the chat database and are sent to the model
 * with every request they match, and the model must never type a password. Refused: a password, PIN, passcode or
 * one-time code given with its value, a card number (Luhn-valid 13-19 digits, ASCII or Persian/Arabic-Indic),
 * and a resident registration number. A fact that only mentions such a thing ("uses a password manager") is fine.
 */
object MemorySecrets {
    private val secretWord = Regex(
        """(?i)비밀\s*번호|비번|암호|패스워드|핀\s*번호|인증\s*번호|보안\s*코드|일회용|رمز[\u200c\s]*عبور|گذرواژه|پس[\u200c\s]*ورد|رمز[\u200c\s]*یک[\u200c\s]*بار[\u200c\s]*مصرف|رمز[\u200c\s]*پویا|رمز[\u200c\s]*دوم|رمز[\u200c\s]*ایستا|رمز(?![\u200c\s]*ارز)|پین|کد[\u200c\s]*(?:ت[اأ]یید|ورود|یک[\u200c\s]*بار|امنیتی|احراز|فعال[\u200c\s]*سازی)|شماره[\u200c\s]*کارت|شماره[\u200c\s]*شبا|شماره[\u200c\s]*حساب|تاریخ[\u200c\s]*انقضا|\b(?:password|passwd|pwd|passcode|pin|otp|cvc|cvv2?|iban|verification code|security code|one[- ]time code)\b""",
    )

    /** A value next to the word: 4+ digits, or "word: value" / "word is value" with a digit or 6+ characters. */
    private val secretValue = Regex(
        """\d{4,}|(?i)(?:[:=]|\bis\b|(?:는|은|이|가|من|شما)\s|است)\s*\S*\d\S*|[:=]\s*\S{6,}""",
    )

    private val apiKeyOrToken = Regex(
        """\bsk-(?:proj-|ant-|live-|test-)?[A-Za-z0-9_-]{20,}\b|\bAIza[0-9A-Za-z_-]{30,}\b|\bgh[pousr]_[A-Za-z0-9]{20,}\b|(?i)\bbearer\s+[A-Za-z0-9._~+/=-]{20,}""",
    )

    private val cardLike = Regex("""(?<!\d)(?:\d[ -]?){12,18}\d(?!\d)""")
    private val rrn = Regex("""(?<!\d)(\d{2})(\d{2})(\d{2})\s*-?\s*([1-8])\d{6}(?!\d)""")
    private val iranianIban = Regex("""(?i)(?<![A-Z0-9])IR(?:[\s-]?\d){24}(?!\d)""")
    private val nationalIdContext = Regex("""(?i)کد[\u200c\s]*ملی|شماره[\u200c\s]*ملی|national[\s_-]*id""")
    private val tenDigits = Regex("""(?<!\d)\d{10}(?!\d)""")

    /** Why [text] may not be remembered, or null when it may. */
    fun refusal(text: String): String? {
        val normalized = Digits.normalizeForMatch(text)
        return when {
            rrn.findAll(normalized).any { m -> plausibleBirth(m.groupValues[2], m.groupValues[3]) } ||
                (nationalIdContext.containsMatchIn(normalized) && tenDigits.findAll(normalized).any { validIranianNationalId(it.value) }) ->
                tr(
                    "Not remembered: it contains a resident registration number. Memories are plain text sent to the model, so ID numbers are never kept",
                    "기억하지 않았어요: 주민등록번호가 들어 있어요. 기억은 암호화되지 않고 모델에게 보내지므로 주민등록번호는 저장하지 않아요",
                )
            iranianIban.findAll(normalized).any { validIranianIban(it.value) } ->
                tr(
                    "Not remembered: it contains a bank account/IBAN number. Memories are plain text sent to the model, so bank numbers are never kept",
                    "기억하지 않았어요: 계좌번호(IBAN)가 들어 있어요. 기억은 암호화되지 않고 모델에게 보내지므로 계좌번호는 저장하지 않아요",
                )
            cardLike.findAll(normalized).any { luhn(it.value.filter(Char::isDigit)) } ->
                tr(
                    "Not remembered: it contains a card number. Memories are plain text sent to the model, so card numbers are never kept",
                    "기억하지 않았어요: 카드 번호가 들어 있어요. 기억은 암호화되지 않고 모델에게 보내지므로 카드 번호는 저장하지 않아요",
                )
            apiKeyOrToken.containsMatchIn(normalized) ->
                tr(
                    "Not remembered: it looks like an API key or access token. Memories are plain text sent to the model, so credentials are never kept",
                    "기억하지 않았어요: API 키나 액세스 토큰으로 보여요. 기억은 암호화되지 않고 모델에게 보내지므로 인증 정보는 저장하지 않아요",
                )
            secretWord.containsMatchIn(normalized) && secretValue.containsMatchIn(normalized) ->
                tr(
                    "Not remembered: it looks like a password, PIN or verification code. Memories are plain text sent to the model, and the app never types passwords, so secrets are never kept",
                    "기억하지 않았어요: 비밀번호·PIN·인증번호로 보여요. 기억은 암호화되지 않고 모델에게 보내지며, 앱은 비밀번호를 직접 입력하지 않으므로 비밀 정보는 저장하지 않아요",
                )
            else -> null
        }
    }

    /** Throws [SecretInMemoryException] when [text] holds a secret. */
    fun check(text: String) {
        refusal(text)?.let { throw SecretInMemoryException(it) }
    }

    private fun plausibleBirth(month: String, day: String): Boolean =
        month.toInt() in 1..12 && day.toInt() in 1..31

    private fun validIranianNationalId(digits: String): Boolean {
        if (digits.length != 10 || digits.any { it !in '0'..'9' }) return false
        if (digits.all { it == digits[0] }) return false
        var sum = 0
        for (i in 0 until 9) sum += (digits[i] - '0') * (10 - i)
        val r = sum % 11
        val check = if (r < 2) r else 11 - r
        return check == (digits[9] - '0')
    }

    private fun validIranianIban(raw: String): Boolean {
        val compact = raw.filterNot { it.isWhitespace() || it == '-' }.uppercase()
        if (compact.length != 26 || !compact.startsWith("IR")) return false
        val body = compact.substring(4)
        val check = compact.substring(2, 4)
        if (!body.all { it in '0'..'9' } || !check.all { it in '0'..'9' }) return false
        val rearranged = "${body}1827$check"
        var rem = 0
        for (ch in rearranged) {
            rem = (rem * 10 + (ch - '0')) % 97
        }
        return rem == 1
    }

    private fun luhn(digits: String): Boolean {
        if (digits.length !in 13..19) return false
        var sum = 0
        for ((i, ch) in digits.reversed().withIndex()) {
            var d = ch - '0'
            if (i % 2 == 1) {
                d *= 2
                if (d > 9) d -= 9
            }
            sum += d
        }
        return sum % 10 == 0
    }
}
