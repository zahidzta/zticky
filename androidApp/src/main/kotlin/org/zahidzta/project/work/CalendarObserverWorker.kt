package org.zahidzta.project.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class CalendarObserverWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val hasConnected = CalendarSyncCoordinator.syncConnectedNotes(applicationContext)
            if (hasConnected) {
                CalendarObserverScheduler.rescheduleAfterRun(applicationContext)
            } else {
                CalendarObserverScheduler.cancel(applicationContext)
            }
            Result.success()
        } catch (_: SecurityException) {
            CalendarObserverScheduler.cancel(applicationContext)
            Result.success()
        } catch (_: Exception) {
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                CalendarObserverScheduler.rescheduleAfterRun(applicationContext)
                Result.failure()
            }
        }
    }
}
