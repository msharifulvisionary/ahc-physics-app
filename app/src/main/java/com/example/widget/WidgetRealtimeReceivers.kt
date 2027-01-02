package com.example.widget

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.domain.model.AcademicScheduleLogic
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Receives offline boundary alarms, live 5-minute progress ticks, and midnight 00:01 BST
 * rollover alarms scheduled by [WidgetRealtimeAlarmScheduler].
 *
 * Works with ZERO network connectivity — re-renders widgets purely from cached Room DB.
 */
class WidgetAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != WidgetRealtimeAlarmScheduler.ACTION_WIDGET_ALARM_TRIGGER) return

        val appContext = context.applicationContext
        val reason = WidgetAlarmReason.fromCode(
            intent.getStringExtra(WidgetRealtimeAlarmScheduler.EXTRA_ALARM_REASON)
        )
        val scheduledDateBst = intent.getStringExtra(WidgetRealtimeAlarmScheduler.EXTRA_SCHEDULED_DATE_BST)
        val currentDateBst = AcademicScheduleLogic.todayBst().toString()
        val isDateRollover = reason == WidgetAlarmReason.MIDNIGHT_ROLLOVER ||
            (!scheduledDateBst.isNullOrBlank() && scheduledDateBst != currentDateBst)

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                WidgetUpdater.updateAllWidgets(
                    context = appContext,
                    resetOffsetsOnNewDay = true,
                    forceResetOffsets = isDateRollover,
                    rescheduleAlarm = true
                )
            } catch (_: Throwable) {
                // Best-effort alarm recovery: still re-arm the next trigger even if a widget update failed.
                runCatching { WidgetRealtimeAlarmScheduler.scheduleNext(appContext) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

/**
 * Listens for device lifecycle and clock events so widget alarms & midnight rollovers
 * never stay stale or stuck on yesterday's routine:
 * - BOOT_COMPLETED
 * - TIME_SET (ACTION_TIME_CHANGED)
 * - TIMEZONE_CHANGED
 * - DATE_CHANGED
 * - MY_PACKAGE_REPLACED
 * - SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED (Android 12+)
 */
class WidgetSystemEventReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action !in SUPPORTED_ACTIONS) return

        val appContext = context.applicationContext
        val forceResetOffsets = action == Intent.ACTION_DATE_CHANGED
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                if (action == Intent.ACTION_MY_PACKAGE_REPLACED) {
                    runCatching {
                        com.example.util.AppUpdateNotificationManager.clearNotification(appContext)
                        com.example.util.AppUpdateDownloadManager.cleanupDownloadedApks(appContext)
                        val prefsRepo = com.example.data.local.PreferencesRepository(appContext)
                        val prevSeen = prefsRepo.getLastSeenAppVersionCode()
                        if (com.example.BuildConfig.VERSION_CODE > prevSeen) {
                            prefsRepo.setLastSeenAppVersionCode(com.example.BuildConfig.VERSION_CODE)
                            prefsRepo.setLastNotifiedUpdateVersionCode(com.example.BuildConfig.VERSION_CODE)
                            if (prevSeen > 0) {
                                prefsRepo.setJustUpdatedVersionName(com.example.BuildConfig.VERSION_NAME)
                            }
                            prefsRepo.clearActiveUpdateDownload()
                        }
                    }
                }
                WidgetUpdater.updateAllWidgets(
                    context = appContext,
                    resetOffsetsOnNewDay = true,
                    forceResetOffsets = forceResetOffsets,
                    rescheduleAlarm = true
                )
                runCatching { com.example.util.ClassExamAutomationManager.rescheduleAll(appContext) }
            } catch (_: Throwable) {
                runCatching { WidgetRealtimeAlarmScheduler.scheduleNext(appContext) }
                runCatching { com.example.util.ClassExamAutomationManager.rescheduleAll(appContext) }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private val SUPPORTED_ACTIONS = buildSet {
            add(Intent.ACTION_BOOT_COMPLETED)
            add(Intent.ACTION_TIME_CHANGED)
            add(Intent.ACTION_TIMEZONE_CHANGED)
            add(Intent.ACTION_DATE_CHANGED)
            add(Intent.ACTION_MY_PACKAGE_REPLACED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED)
            }
        }
    }
}
