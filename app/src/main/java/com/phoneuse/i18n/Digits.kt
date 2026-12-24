package com.phoneuse.i18n

/**
 * Fast, allocation-free-on-ASCII normalization for Persian (`۰-۹`, U+06F0..U+06F9) and
 * Arabic-Indic (`٠-٩`, U+0660..U+0669) digits. Used across screen fingerprinting, OTP masking,
 * secret filtering, and phone number parsing so Persian UI screens and commands behave consistently
 * with ASCII-digit ones.
 */
object Digits {
    fun isAnyDigit(ch: Char): Boolean =
        ch in '0'..'9' || ch in '\u06F0'..'\u06F9' || ch in '\u0660'..'\u0669'

    /** Returns [text] with Persian and Arabic-Indic digits converted to ASCII `'0'..'9'`. */
    fun toAsciiDigits(text: String): String {
        var needsCopy = false
        for (i in text.indices) {
            val ch = text[i]
            if (ch in '\u06F0'..'\u06F9' || ch in '\u0660'..'\u0669') {
                needsCopy = true
                break
            }
        }
        if (!needsCopy) return text
        val out = CharArray(text.length)
        for (i in text.indices) {
            val ch = text[i]
            out[i] = when (ch) {
                in '\u06F0'..'\u06F9' -> ('0' + (ch - '\u06F0'))
                in '\u0660'..'\u0669' -> ('0' + (ch - '\u0660'))
                else -> ch
            }
        }
        return String(out)
    }

    /** Returns [text] with ASCII, Persian, and Arabic-Indic digits removed. */
    fun stripDigits(text: String): String {
        var needsCopy = false
        for (i in text.indices) {
            if (isAnyDigit(text[i])) {
                needsCopy = true
                break
            }
        }
        if (!needsCopy) return text
        val sb = StringBuilder(text.length)
        for (i in text.indices) {
            val ch = text[i]
            if (!isAnyDigit(ch)) sb.append(ch)
        }
        return sb.toString()
    }

    /** Returns [text] with ASCII, Persian, and Arabic-Indic digits replaced by [replacement]. */
    fun replaceDigits(text: String, replacement: Char): String {
        var needsCopy = false
        for (i in text.indices) {
            if (isAnyDigit(text[i])) {
                needsCopy = true
                break
            }
        }
        if (!needsCopy) return text
        val out = CharArray(text.length)
        for (i in text.indices) {
            val ch = text[i]
            out[i] = if (isAnyDigit(ch)) replacement else ch
        }
        return String(out)
    }

    /** Converts ASCII digits `'0'..'9'` to Persian digits `'۰'..'۹'` for natural Persian display. */
    fun toPersianDigits(text: String): String {
        var needsCopy = false
        for (i in text.indices) {
            if (text[i] in '0'..'9') {
                needsCopy = true
                break
            }
        }
        if (!needsCopy) return text
        val out = CharArray(text.length)
        for (i in text.indices) {
            val ch = text[i]
            out[i] = if (ch in '0'..'9') ('\u06F0' + (ch - '0')) else ch
        }
        return String(out)
    }

    /**
     * Normalizes text for security/pattern matching without mutating stored user content:
     * converts Persian/Arabic-Indic digits to ASCII, Arabic keyboard variants (`ك`/`ي`/`ى`/`أ`/`إ`/`ة`)
     * to Persian forms (`ک`/`ی`/`ا`/`ه`), and non-breaking spaces (`U+00A0`) to regular spaces.
     */
    fun normalizeForMatch(text: String): String {
        var needsCopy = false
        for (i in text.indices) {
            val ch = text[i]
            if (ch in '\u06F0'..'\u06F9' || ch in '\u0660'..'\u0669' ||
                ch == '\u0643' || ch == '\u064A' || ch == '\u0649' ||
                ch == '\u0623' || ch == '\u0625' || ch == '\u0629' || ch == '\u00A0'
            ) {
                needsCopy = true
                break
            }
        }
        if (!needsCopy) return text
        val out = CharArray(text.length)
        for (i in text.indices) {
            val ch = text[i]
            out[i] = when (ch) {
                in '\u06F0'..'\u06F9' -> ('0' + (ch - '\u06F0'))
                in '\u0660'..'\u0669' -> ('0' + (ch - '\u0660'))
                '\u0643' -> '\u06A9' // ك -> ک
                '\u064A', '\u0649' -> '\u06CC' // ي / ى -> ی
                '\u0623', '\u0625' -> '\u0627' // أ / إ -> ا
                '\u0629' -> '\u0647' // ة -> ه
                '\u00A0' -> ' '
                else -> ch
            }
        }
        return String(out)
    }
}
