package org.zahidzta.project.ui.settings

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import org.zahidzta.project.R

enum class AppLanguage(val tag: String?, val labelRes: Int) {
    SYSTEM(null, R.string.language_system),
    SPANISH("es", R.string.language_spanish),
    ENGLISH("en", R.string.language_english)
}

object LanguageManager {

    fun currentLanguage(): AppLanguage {
        val locales = AppCompatDelegate.getApplicationLocales()
        val languageCode = if (!locales.isEmpty) locales[0]?.language else null
        return AppLanguage.entries.firstOrNull { it.tag == languageCode } ?: AppLanguage.SYSTEM
    }

    fun setLanguage(language: AppLanguage) {
        val localeList = if (language.tag == null) {
            LocaleListCompat.getEmptyLocaleList() // "Sigue al sistema"
        } else {
            LocaleListCompat.forLanguageTags(language.tag)
        }
        AppCompatDelegate.setApplicationLocales(localeList)
    }

    fun localizedContext(context: Context): Context {
        val appLocales = AppCompatDelegate.getApplicationLocales()
        if (appLocales.isEmpty) return context
        val locale = appLocales[0] ?: return context
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    fun getLocalizedString(
        context: Context,
        @StringRes resId: Int,
        vararg formatArgs: Any
    ): String {
        val ctx = localizedContext(context)
        return if (formatArgs.isEmpty()) ctx.getString(resId) else ctx.getString(resId, *formatArgs)
    }
}
