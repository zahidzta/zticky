package org.zahidzta.project.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class DailyRefreshWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val hasConnected = CalendarSyncCoordinator.syncConnectedNotes(applicationContext)
            if (hasConnected) {
                CalendarObserverScheduler.schedule(applicationContext)
            } else {
                CalendarObserverScheduler.cancel(applicationContext)
            }
            Result.success()
        } catch (_: SecurityException) {
            CalendarObserverScheduler.cancel(applicationContext)
            Result.success()
        } catch (_: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
