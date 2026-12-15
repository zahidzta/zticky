package org.zahidzta.project.ui.theme

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeDataStore by preferencesDataStore(name = "theme_prefs")
private val THEME_MODE_KEY = stringPreferencesKey("theme_mode")

class ThemePreferences(private val context: Context) {

    val themeMode: Flow<ThemeMode> = context.themeDataStore.data.map { prefs ->
        val stored = prefs[THEME_MODE_KEY] ?: ThemeMode.DARK.name
        runCatching { ThemeMode.valueOf(stored) }.getOrDefault(ThemeMode.DARK)
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.themeDataStore.edit { it[THEME_MODE_KEY] = mode.name }
    }
}