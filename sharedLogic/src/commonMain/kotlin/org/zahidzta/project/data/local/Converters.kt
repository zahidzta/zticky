package org.zahidzta.project.data.local

import androidx.room.TypeConverter
import org.zahidzta.project.data.local.entity.NoteStyle
import org.zahidzta.project.data.local.entity.NoteType
import org.zahidzta.project.data.local.entity.WallpaperPosition
import org.zahidzta.project.data.local.entity.WidgetContentType
import org.zahidzta.project.data.local.entity.StickyNotePosition

class Converters {

    // --- NoteType ---
    @TypeConverter
    fun fromNoteType(value: NoteType): String = value.name

    @TypeConverter
    fun toNoteType(value: String): NoteType =
        NoteType.entries.firstOrNull { it.name == value } ?: NoteType.WALLPAPER

    // --- WallpaperPosition (nullable) ---
    @TypeConverter
    fun fromWallpaperPosition(value: WallpaperPosition?): String? = value?.name

    @TypeConverter
    fun toWallpaperPosition(value: String?): WallpaperPosition? =
        value?.let { v -> WallpaperPosition.entries.firstOrNull { it.name == v } }

    // --- WidgetContentType (nullable) ---
    @TypeConverter
    fun fromWidgetContentType(value: WidgetContentType?): String? = value?.name

    @TypeConverter
    fun toWidgetContentType(value: String?): WidgetContentType? =
        value?.let { v -> WidgetContentType.entries.firstOrNull { it.name == v } }

    @TypeConverter
    fun fromStickyNotePosition(value: StickyNotePosition): String = value.name

    @TypeConverter
    fun toStickyNotePosition(value: String): StickyNotePosition =
        StickyNotePosition.entries.firstOrNull { it.name == value } ?: StickyNotePosition.CENTER

    @TypeConverter
    fun fromNoteStyle(style: NoteStyle): String = style.name

    @TypeConverter
    fun toNoteStyle(value: String): NoteStyle =
        NoteStyle.entries.firstOrNull { it.name == value } ?: NoteStyle.FOLDED
}