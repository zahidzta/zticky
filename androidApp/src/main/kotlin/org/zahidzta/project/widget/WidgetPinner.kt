package org.zahidzta.project.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build

class WidgetPinner(private val context: Context) {

    fun requestPin(noteId: Long): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false

        val appWidgetManager = AppWidgetManager.getInstance(context)
        val provider = ComponentName(context, ZtickyWidgetReceiver::class.java)

        if (!appWidgetManager.isRequestPinAppWidgetSupported) return false

        val callbackIntent = Intent(context, WidgetPinResultReceiver::class.java).apply {
            action = ACTION_WIDGET_PINNED
            putExtra(EXTRA_NOTE_ID, noteId)
        }

        val flags = PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT

        val successCallback = PendingIntent.getBroadcast(
            context, noteId.toInt(), callbackIntent, flags
        )

        return appWidgetManager.requestPinAppWidget(provider, null, successCallback)
    }

    companion object {
        const val ACTION_WIDGET_PINNED = "org.zahidzta.project.ACTION_WIDGET_PINNED"
        const val EXTRA_NOTE_ID = "extra_note_id"
    }
}