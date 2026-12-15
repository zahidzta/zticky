package org.zahidzta.project.data.local

import org.zahidzta.project.data.local.entity.NoteStyle
import org.zahidzta.project.data.local.entity.NoteType
import org.zahidzta.project.data.local.entity.StickyNotePosition
import org.zahidzta.project.data.local.entity.WallpaperPosition
import org.zahidzta.project.data.local.entity.WidgetContentType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun noteTypeRoundTripAndFallback() {
        NoteType.entries.forEach { type ->
            val raw = converters.fromNoteType(type)
            assertEquals(type, converters.toNoteType(raw))
        }
        assertEquals(NoteType.WALLPAPER, converters.toNoteType("UNKNOWN_VALUE"))
    }

    @Test
    fun wallpaperPositionRoundTripNullAndFallback() {
        assertNull(converters.fromWallpaperPosition(null))
        assertNull(converters.toWallpaperPosition(null))
        WallpaperPosition.entries.forEach { pos ->
            val raw = converters.fromWallpaperPosition(pos)
            assertEquals(pos, converters.toWallpaperPosition(raw))
        }
        assertNull(converters.toWallpaperPosition("INVALID_POS"))
    }

    @Test
    fun widgetContentTypeRoundTripNullAndFallback() {
        assertNull(converters.fromWidgetContentType(null))
        assertNull(converters.toWidgetContentType(null))
        WidgetContentType.entries.forEach { type ->
            val raw = converters.fromWidgetContentType(type)
            assertEquals(type, converters.toWidgetContentType(raw))
        }
        assertNull(converters.toWidgetContentType("INVALID_TYPE"))
    }

    @Test
    fun stickyNotePositionRoundTripAndFallback() {
        StickyNotePosition.entries.forEach { pos ->
            val raw = converters.fromStickyNotePosition(pos)
            assertEquals(pos, converters.toStickyNotePosition(raw))
        }
        assertEquals(StickyNotePosition.CENTER, converters.toStickyNotePosition("UNKNOWN"))
    }

    @Test
    fun noteStyleRoundTripAndFallback() {
        NoteStyle.entries.forEach { style ->
            val raw = converters.fromNoteStyle(style)
            assertEquals(style, converters.toNoteStyle(raw))
        }
        assertEquals(NoteStyle.FOLDED, converters.toNoteStyle("UNKNOWN"))
    }
}
