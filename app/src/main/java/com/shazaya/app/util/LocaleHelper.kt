package com.shazaya.app.util

import android.content.Context
import android.os.LocaleList
import java.util.Locale

object LocaleHelper {

    const val LANG_AR = "ar"
    const val LANG_EN = "en"
    const val LANG_FR = "fr"
    const val LANG_TR = "tr"

    val supportedLanguages = listOf(
        LANG_AR to "العربية",
        LANG_EN to "English",
        LANG_FR to "Français",
        LANG_TR to "Türkçe"
    )

    fun localizedContext(context: Context, languageTag: String): Context {
        val locale = Locale.forLanguageTag(languageTag)
        Locale.setDefault(locale)
        val config = context.resources.configuration
        config.setLocale(locale)
        config.setLocales(LocaleList(locale))
        return context.createConfigurationContext(config)
    }

    fun isRTL(languageTag: String): Boolean =
        Locale.forLanguageTag(languageTag).layoutDirection ==
            android.view.View.LAYOUT_DIRECTION_RTL
}
