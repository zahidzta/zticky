package org.zahidzta.project.widget

import org.junit.Assert.assertEquals
import org.junit.Test
import org.zahidzta.project.data.local.entity.TaskItemEntity

class WidgetContentSyncTest {

    @Test
    fun encodeAndDecodeTasksPreservesNewlinesSeparatorsBackslashesAndEmojis() {
        val tasks = listOf(
            TaskItemEntity(id = 10L, noteId = 1L, text = "Line 1\nLine 2\r\nDone ✅", orderIndex = 0),
            TaskItemEntity(id = 20L, noteId = 1L, text = "With\u0001separator and \\backslash", orderIndex = 1),
            TaskItemEntity(id = 30L, noteId = 1L, text = "\"Quoted\" text", orderIndex = 2)
        )

        val encoded = WidgetContentSync.encodeTasks(tasks)
        val decoded = WidgetContentSync.decodeTasks(encoded)

        assertEquals(
            listOf(
                10L to "Line 1\nLine 2\r\nDone ✅",
                20L to "With\u0001separator and \\backslash",
                30L to "\"Quoted\" text"
            ),
            decoded
        )
    }

    @Test
    fun encodeAndDecodeEmptyListReturnsEmpty() {
        val encoded = WidgetContentSync.encodeTasks(emptyList())
        assertEquals(emptyList<Pair<Long, String>>(), WidgetContentSync.decodeTasks(encoded))
        assertEquals(emptyList<Pair<Long, String>>(), WidgetContentSync.decodeTasks(null))
        assertEquals(emptyList<Pair<Long, String>>(), WidgetContentSync.decodeTasks(""))
    }

    @Test
    fun decodeTasksSupportsLegacyV1Format() {
        val legacy = "1\u0001Buy milk\n2\u0001Call mom"
        assertEquals(
            listOf(1L to "Buy milk", 2L to "Call mom"),
            WidgetContentSync.decodeTasks(legacy)
        )
    }
}
