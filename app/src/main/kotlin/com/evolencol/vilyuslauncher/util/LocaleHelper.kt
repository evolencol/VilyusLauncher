package com.evolencol.vilyuslauncher.util

import android.content.Context
import android.content.res.Configuration
import com.evolencol.vilyuslauncher.data.AppLanguage
import java.util.Locale

object LocaleHelper {
    fun wrapContext(base: Context, language: AppLanguage): Context {
        val locale = when (language) {
            AppLanguage.SYSTEM -> return base
            AppLanguage.ES -> Locale.forLanguageTag("es")
            AppLanguage.EN -> Locale.forLanguageTag("en")
        }
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }

    fun isSpanish(context: Context, language: AppLanguage): Boolean = when (language) {
        AppLanguage.ES -> true
        AppLanguage.EN -> false
        AppLanguage.SYSTEM -> context.resources.configuration.locales[0]?.language == "es"
    }
}
