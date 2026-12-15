package org.zahidzta.project.wallpaper

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.activeWallpaperDataStore by preferencesDataStore(name = "active_wallpaper_prefs")
private val ACTIVE_WALLPAPER_NOTE_ID_KEY = longPreferencesKey("active_wallpaper_note_id")

class ActiveWallpaperPreferences(private val context: Context) {

    suspend fun getActiveWallpaperNoteId(): Long? =
        context.activeWallpaperDataStore.data
            .map { prefs -> prefs[ACTIVE_WALLPAPER_NOTE_ID_KEY] }
            .first()

    suspend fun setActiveWallpaperNoteId(noteId: Long) {
        context.activeWallpaperDataStore.edit { prefs ->
            prefs[ACTIVE_WALLPAPER_NOTE_ID_KEY] = noteId
        }
    }

    suspend fun clearIfMatches(noteId: Long) {
        context.activeWallpaperDataStore.edit { prefs ->
            if (prefs[ACTIVE_WALLPAPER_NOTE_ID_KEY] == noteId) {
                prefs.remove(ACTIVE_WALLPAPER_NOTE_ID_KEY)
            }
        }
    }
}
