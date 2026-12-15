package org.zahidzta.project.work

import android.content.Context
import android.provider.CalendarContract
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import org.zahidzta.project.ZtickyApp
import java.util.concurrent.TimeUnit

object CalendarObserverScheduler {
    private const val WORK_NAME = "calendar_observer_work"

    private fun buildRequest(): OneTimeWorkRequest {
        val constraints = Constraints.Builder()
            .addContentUriTrigger(CalendarContract.Events.CONTENT_URI, true)
            .setTriggerContentUpdateDelay(5, TimeUnit.SECONDS)
            .setTriggerContentMaxDelay(30, TimeUnit.SECONDS)
            .build()

        return OneTimeWorkRequestBuilder<CalendarObserverWorker>()
            .setConstraints(constraints)
            .build()
    }

    fun schedule(context: Context) {
        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            WORK_NAME,
            ExistingWorkPolicy.KEEP,
            buildRequest()
        )
    }

    fun rescheduleAfterRun(context: Context) {
        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            WORK_NAME,
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            buildRequest()
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(WORK_NAME)
    }

    suspend fun syncRegistration(context: Context) {
        val appContext = context.applicationContext
        val appContainer = (appContext as ZtickyApp).appContainer
        val hasPermission = appContainer.calendarReader.hasCalendarPermission()
        val hasConnectedNotes = appContainer.notesRepository.getCalendarConnectedNotes().isNotEmpty()
        if (hasPermission && hasConnectedNotes) {
            schedule(appContext)
        } else {
            cancel(appContext)
        }
    }
}
