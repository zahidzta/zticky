package org.zahidzta.project.widget

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import org.zahidzta.project.data.local.entity.NoteEntity
import org.zahidzta.project.data.local.entity.NoteStyle
import org.zahidzta.project.data.local.entity.TaskItemEntity
import org.zahidzta.project.data.local.entity.WidgetContentType

object WidgetContentSync {
    val CachedTitleKey = stringPreferencesKey("cached_title")
    val CachedTasksKey = stringPreferencesKey("cached_tasks")
    val CachedContentTypeKey = stringPreferencesKey("cached_content_type")
    val CachedBackgroundIdKey = stringPreferencesKey("cached_background_id")
    val CachedFontFamilyKey = stringPreferencesKey("cached_font_family")
    val CachedTextSizeKey = floatPreferencesKey("cached_text_size")
    val CachedPageBgColorKey = longPreferencesKey("cached_page_bg_color")
    val CachedNoteColorKey = longPreferencesKey("cached_note_color")
    val CachedTextColorKey = longPreferencesKey("cached_text_color")
    val CachedNoteStyleKey = stringPreferencesKey("cached_note_style")
    val NoteIdKey = longPreferencesKey("note_id")

    private const val V2_PREFIX = "v2:"
    private const val FIELD_SEPARATOR = "\u0001"
    private const val LINE_SEPARATOR = "\n"
    private const val TASK_COMPLETED_PREFIX = "task_completed_"

    suspend fun syncNote(
        context: Context,
        noteId: Long,
        title: String,
        tasks: List<TaskItemEntity>,
        contentType: WidgetContentType,
        backgroundId: String = "style_1",
        fontFamily: String = "Default",
        textSize: Float = 16f,
        pageBackgroundColor: Long = 0x00000000L,
        noteColor: Long = 0xFF1C1C22L,
        textColor: Long = 0xFFF2F2F5L,
        noteStyle: NoteStyle = NoteStyle.CLASSIC
    ) {
        val manager = GlanceAppWidgetManager(context)
        val glanceIds = manager.getGlanceIds(ZtickyWidget::class.java)

        for (glanceId in glanceIds) {
            val prefs = getAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId)
            val storedNoteId = prefs[NoteIdKey]

            if (storedNoteId == noteId) {
                updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { current ->
                    current.toMutablePreferences().apply {
                        writeNoteToPreferences(
                            prefs = this,
                            noteId = noteId,
                            title = title,
                            tasks = tasks,
                            contentType = contentType,
                            backgroundId = backgroundId,
                            fontFamily = fontFamily,
                            textSize = textSize,
                            pageBackgroundColor = pageBackgroundColor,
                            noteColor = noteColor,
                            textColor = textColor,
                            noteStyle = noteStyle
                        )
                    }
                }
                ZtickyWidget().update(context, glanceId)
            }
        }
    }

    suspend fun syncSingleWidget(
        context: Context,
        glanceId: GlanceId,
        note: NoteEntity,
        tasks: List<TaskItemEntity>
    ) {
        updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { current ->
            current.toMutablePreferences().apply {
                writeNoteToPreferences(
                    prefs = this,
                    noteId = note.id,
                    title = note.title,
                    tasks = tasks,
                    contentType = note.widgetContentType ?: WidgetContentType.LISTA,
                    backgroundId = note.backgroundId,
                    fontFamily = note.fontFamily,
                    textSize = note.textSize,
                    pageBackgroundColor = note.pageBackgroundColor,
                    noteColor = note.noteColor,
                    textColor = note.textColor,
                    noteStyle = note.noteStyle
                )
            }
        }
        ZtickyWidget().update(context, glanceId)
    }

    suspend fun syncTaskCompleted(
        context: Context,
        noteId: Long,
        taskId: Long,
        completed: Boolean
    ) {
        val manager = GlanceAppWidgetManager(context)
        val glanceIds = manager.getGlanceIds(ZtickyWidget::class.java)
        val key = ToggleTaskAction.taskCompletedKey(taskId)

        for (glanceId in glanceIds) {
            val prefs = getAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId)
            if (prefs[NoteIdKey] == noteId) {
                updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { current ->
                    current.toMutablePreferences().apply {
                        this[key] = completed
                    }
                }
                ZtickyWidget().update(context, glanceId)
            }
        }
    }

    suspend fun clearDeletedNote(context: Context, noteId: Long) {
        val manager = GlanceAppWidgetManager(context)
        val glanceIds = manager.getGlanceIds(ZtickyWidget::class.java)

        for (glanceId in glanceIds) {
            val prefs = getAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId)
            if (prefs[NoteIdKey] == noteId) {
                updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { current ->
                    current.toMutablePreferences().apply {
                        clearWidgetNoteState(this)
                    }
                }
                ZtickyWidget().update(context, glanceId)
            }
        }
    }

    internal fun clearWidgetNoteState(prefs: MutablePreferences) {
        prefs[NoteIdKey] = -1L
        prefs.remove(CachedTitleKey)
        prefs.remove(CachedTasksKey)
        prefs.remove(CachedContentTypeKey)
        prefs.remove(CachedBackgroundIdKey)
        prefs.remove(CachedFontFamilyKey)
        prefs.remove(CachedTextSizeKey)
        prefs.remove(CachedPageBgColorKey)
        prefs.remove(CachedNoteColorKey)
        prefs.remove(CachedTextColorKey)
        prefs.remove(CachedNoteStyleKey)
        prefs.asMap().keys
            .filter { it.name.startsWith(TASK_COMPLETED_PREFIX) }
            .forEach { prefs.remove(it) }
    }

    private fun writeNoteToPreferences(
        prefs: MutablePreferences,
        noteId: Long,
        title: String,
        tasks: List<TaskItemEntity>,
        contentType: WidgetContentType,
        backgroundId: String,
        fontFamily: String,
        textSize: Float,
        pageBackgroundColor: Long,
        noteColor: Long,
        textColor: Long,
        noteStyle: NoteStyle
    ) {
        prefs[NoteIdKey] = noteId
        prefs[CachedTitleKey] = title
        prefs[CachedTasksKey] = encodeTasks(tasks)
        prefs[CachedContentTypeKey] = contentType.name
        prefs[CachedBackgroundIdKey] = backgroundId
        prefs[CachedFontFamilyKey] = fontFamily
        prefs[CachedTextSizeKey] = textSize
        prefs[CachedPageBgColorKey] = pageBackgroundColor
        prefs[CachedNoteColorKey] = noteColor
        prefs[CachedTextColorKey] = textColor
        prefs[CachedNoteStyleKey] = noteStyle.name

        val validTaskKeys = tasks.mapTo(HashSet()) { ToggleTaskAction.taskCompletedKey(it.id).name }
        prefs.asMap().keys
            .filter { it.name.startsWith(TASK_COMPLETED_PREFIX) && it.name !in validTaskKeys }
            .forEach { prefs.remove(it) }

        tasks.forEach { task ->
            prefs[ToggleTaskAction.taskCompletedKey(task.id)] = task.isCompleted
        }
    }

    fun encodeTasks(tasks: List<TaskItemEntity>): String {
        if (tasks.isEmpty()) return V2_PREFIX
        val body = tasks.joinToString(LINE_SEPARATOR) { "${it.id}$FIELD_SEPARATOR${escapeText(it.text)}" }
        return "$V2_PREFIX$body"
    }

    fun decodeTasks(raw: String?): List<Pair<Long, String>> {
        if (raw.isNullOrBlank()) return emptyList()
        if (raw.startsWith(V2_PREFIX)) {
            val payload = raw.removePrefix(V2_PREFIX)
            if (payload.isEmpty()) return emptyList()
            return payload.split(LINE_SEPARATOR).mapNotNull { line ->
                val sepIdx = line.indexOf(FIELD_SEPARATOR)
                if (sepIdx <= 0) return@mapNotNull null
                val id = line.substring(0, sepIdx).toLongOrNull() ?: return@mapNotNull null
                val text = unescapeText(line.substring(sepIdx + 1))
                id to text
            }
        }
        return raw.split(LINE_SEPARATOR).mapNotNull { line ->
            val parts = line.split(FIELD_SEPARATOR)
            if (parts.size == 2) {
                val id = parts[0].toLongOrNull() ?: return@mapNotNull null
                id to parts[1]
            } else {
                null
            }
        }
    }

    private fun escapeText(text: String): String = buildString(text.length) {
        for (ch in text) {
            when (ch) {
                '\\' -> append("\\\\")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\u0001' -> append("\\1")
                else -> append(ch)
            }
        }
    }

    private fun unescapeText(encoded: String): String = buildString(encoded.length) {
        var i = 0
        while (i < encoded.length) {
            val ch = encoded[i]
            if (ch == '\\' && i + 1 < encoded.length) {
                when (encoded[i + 1]) {
                    '\\' -> append('\\')
                    'n' -> append('\n')
                    'r' -> append('\r')
                    '1' -> append('\u0001')
                    else -> append(encoded[i + 1])
                }
                i += 2
            } else {
                append(ch)
                i += 1
            }
        }
    }
}
