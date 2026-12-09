package com.flugel.mwako

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

internal object AppLanguage {
    val names = linkedMapOf("pt" to "Português (Brasil)", "en" to "English", "sw" to "Kiswahili",
        "es" to "Español", "fr" to "Français", "de" to "Deutsch", "it" to "Italiano",
        "ja" to "日本語", "ko" to "한국어", "zh-Hans" to "简体中文", "zh-Hant" to "繁體中文",
        "hi" to "हिन्दी", "ar" to "العربية", "ru" to "Русский", "id" to "Bahasa Indonesia")

    @JvmStatic fun wrap(base: Context): Context {
        val tag = base.getSharedPreferences("settings",0).getString("language","system")
        if(tag !in names) return base
        val locale = Locale.forLanguageTag(if(tag=="pt") "pt-BR" else tag)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }
}
