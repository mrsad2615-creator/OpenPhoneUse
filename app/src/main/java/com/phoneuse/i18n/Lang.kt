package com.phoneuse.i18n

import android.os.LocaleList
import java.util.Locale

/**
 * The app's language: English by default, Korean when the device language is Korean, Arabic when it is Arabic.
 *
 * User-facing text is written in place as [tr]("English", "한국어"), so both languages stay next to each other
 * and plain JVM code (routines, nudges, cards) can be localized without a Context. Arabic is looked up by the
 * English text in [ArabicStrings]; a string with no Arabic entry stays English. Unit tests run in Korean
 * (`user.language=ko` in app/build.gradle.kts), so existing assertions keep their Korean text.
 */
object Lang {
    @Volatile
    var korean: Boolean = isKorean(Locale.getDefault())

    @Volatile
    var arabic: Boolean = isArabic(Locale.getDefault())

    @Volatile
    var persian: Boolean = isPersian(Locale.getDefault())

    /** Follows [locales]' first language; called at startup and when the configuration changes. */
    fun update(locales: LocaleList) {
        val locale = locales.takeIf { !it.isEmpty }?.get(0) ?: Locale.getDefault()
        korean = isKorean(locale)
        arabic = isArabic(locale)
        persian = isPersian(locale)
    }

    fun isKorean(locale: Locale): Boolean = locale.language == "ko"

    fun isArabic(locale: Locale): Boolean = locale.language == "ar"

    fun isPersian(locale: Locale): Boolean = locale.language == "fa" || locale.language == "fas" || locale.language == "per"

    /** The language's English name, for instructions to the model. */
    val name: String get() = when {
        korean -> "Korean"
        arabic -> "Arabic"
        persian -> "Persian"
        else -> "English"
    }

    /** The language tag the model is told to answer in when the user's own words do not settle it. */
    val tag: String get() = when {
        korean -> "ko"
        arabic -> "ar"
        persian -> "fa"
        else -> "en"
    }
}

/** [en], or [ko] when the app runs in Korean, or its Arabic/Persian text (English if it has none). */
fun tr(en: String, ko: String): String = when {
    Lang.korean -> ko
    Lang.arabic -> ArabicStrings.translate(en)
    Lang.persian -> PersianStrings.translate(en)
    else -> en
}
