package org.zahidzta.project.widget

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.zahidzta.project.ZtickyApp

class WidgetPinResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != null && intent.action != WidgetPinner.ACTION_WIDGET_PINNED) return

        val appWidgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1)
        val noteId = intent.getLongExtra(WidgetPinner.EXTRA_NOTE_ID, -1L)

        if (appWidgetId == -1 || noteId == -1L) return

        val pendingResult = goAsync()
        val scope = CoroutineScope(
            SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, _ -> }
        )
        scope.launch {
            try {
                val glanceId = GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId)
                val appContainer = (context.applicationContext as? ZtickyApp)?.appContainer
                val note = appContainer?.notesRepository?.getNoteById(noteId)
                if (note != null) {
                    val tasks = appContainer.notesRepository.getTasksForNoteOnce(noteId)
                    WidgetContentSync.syncSingleWidget(context, glanceId, note, tasks)
                } else {
                    updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
                        prefs.toMutablePreferences().apply {
                            this[WidgetContentSync.NoteIdKey] = noteId
                        }
                    }
                    ZtickyWidget().update(context, glanceId)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
