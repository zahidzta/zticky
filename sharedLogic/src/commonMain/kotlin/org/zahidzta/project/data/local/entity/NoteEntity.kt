package org.zahidzta.project.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notes",
    indices = [
        Index(value = ["type", "created_at"]),
        Index(value = ["calendar_connected"])
    ]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "type")
    val type: NoteType,

    @ColumnInfo(name = "created_at")
    val createdAt: Long, // timestamp epoch millis

    // --- Estilo visual ---
    @ColumnInfo(name = "font_family")
    val fontFamily: String = "Default",

    @ColumnInfo(name = "text_size")
    val textSize: Float = 16f,

    @ColumnInfo(name = "background_id")
    val backgroundId: String, // referencia a textura/color elegido

    // --- Específico de Wallpaper ---
    @ColumnInfo(name = "wallpaper_position")
    val wallpaperPosition: WallpaperPosition? = null,

    // --- Específico de Widget ---
    @ColumnInfo(name = "widget_content_type")
    val widgetContentType: WidgetContentType? = null,

    // --- Calendario ---
    @ColumnInfo(name = "calendar_connected")
    val isCalendarConnected: Boolean = false,

    @ColumnInfo(name = "sticky_note_position")
    val stickyNotePosition: StickyNotePosition = StickyNotePosition.CENTER,

    @ColumnInfo(name = "page_background_color")
    val pageBackgroundColor: Long = 0xFF0B0B0FL,

    @ColumnInfo(name = "note_color")
    val noteColor: Long = 0xFF1A1A2EL,

    @ColumnInfo(name = "text_color")
    val textColor: Long = 0xFFF2F2F5L,

    @ColumnInfo(name = "note_style")
    val noteStyle: NoteStyle = NoteStyle.FOLDED
)