package com.example.worker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.AHCPhysicsApplication
import com.example.domain.model.SyncOutcome
import com.example.widget.WidgetUpdater
import java.util.concurrent.TimeUnit

class AcademicSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? AHCPhysicsApplication
            ?: return Result.failure()

        return when (val outcome = app.container.academicRepository.syncAll()) {
            is SyncOutcome.Success -> {
                WidgetUpdater.updateAllWidgets(applicationContext)
                Result.success()
            }
            is SyncOutcome.Unconfigured -> {
                // Nothing to retry until credentials are added; refresh widgets to reflect status
                WidgetUpdater.updateAllWidgets(applicationContext)
                Result.success()
            }
            is SyncOutcome.Offline -> Result.retry()
            is SyncOutcome.Error -> if (outcome.isRetryable && runAttemptCount < 3) {
                Result.retry()
            } else {
                WidgetUpdater.updateAllWidgets(applicationContext)
                Result.failure()
            }
        }
    }
}

object SyncScheduler {
    private const val PERIODIC_WORK_NAME = "ahc_physics_periodic_sync"
    private const val MANUAL_WORK_NAME = "ahc_physics_manual_sync"
    private const val HOLIDAY_WORK_NAME = "ahc_physics_holiday_sync"

    fun schedulePeriodicSync(
        context: Context,
        enabled: Boolean,
        intervalHours: Int
    ) {
        val wm = runCatching { WorkManager.getInstance(context.applicationContext) }.getOrNull() ?: return
        if (!enabled) {
            runCatching { wm.cancelUniqueWork(PERIODIC_WORK_NAME) }
            return
        }

        val safeHours = intervalHours.coerceAtLeast(1).toLong()
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        val request = PeriodicWorkRequestBuilder<AcademicSyncWorker>(safeHours, TimeUnit.HOURS)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .build()

        runCatching {
            wm.enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }
    }

    fun enqueueManualSync(context: Context) {
        val wm = runCatching { WorkManager.getInstance(context.applicationContext) }.getOrNull() ?: return
        val request = OneTimeWorkRequestBuilder<AcademicSyncWorker>()
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
            .build()

        runCatching {
            wm.enqueueUniqueWork(
                MANUAL_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }

    /**
     * Triggered when an admin holiday/calendar push or manual widget refresh requests
     * immediate sync of Calendar, Routine, and Master Hub widgets.
     */
    fun enqueueHolidayPrioritySync(context: Context) {
        val wm = runCatching { WorkManager.getInstance(context.applicationContext) }.getOrNull() ?: return
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<AcademicSyncWorker>()
            .setConstraints(constraints)
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .build()

        runCatching {
            wm.enqueueUniqueWork(
                HOLIDAY_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
