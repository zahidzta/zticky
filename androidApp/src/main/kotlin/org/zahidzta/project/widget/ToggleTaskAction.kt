package org.zahidzta.project.widget

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import org.zahidzta.project.ZtickyApp

class ToggleTaskAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[TaskIdKey] ?: return
        val appContainer = (context.applicationContext as ZtickyApp).appContainer
        val repository = appContainer.notesRepository

        // 1. Toggle atómico en base de datos; si la tarea ya no existe, no hacer nada
        val newValue = repository.toggleTaskCompleted(taskId) ?: return

        // 2. Sincronizar todos los widgets vinculados a la misma nota (o al menos este widget)
        val prefs = getAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId)
        val noteId = prefs[WidgetContentSync.NoteIdKey]

        if (noteId != null && noteId != -1L) {
            WidgetContentSync.syncTaskCompleted(
                context = context,
                noteId = noteId,
                taskId = taskId,
                completed = newValue
            )
        } else {
            updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { current ->
                current.toMutablePreferences().apply {
                    this[taskCompletedKey(taskId)] = newValue
                }
            }
            ZtickyWidget().update(context, glanceId)
        }
    }

    companion object {
        val TaskIdKey = ActionParameters.Key<Long>("task_id")

        fun taskCompletedKey(taskId: Long) =
            booleanPreferencesKey("task_completed_$taskId")
    }
}
