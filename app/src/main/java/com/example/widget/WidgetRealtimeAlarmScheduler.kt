package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.edit
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.local.toDomain
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.ClassRoutine
import com.example.domain.model.ExamSubjectItem
import com.example.domain.model.HolidayScheduleLogic
import com.example.util.ExamExportUtils
import com.example.util.ExamSubjectStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class WidgetAlarmReason(val code: String, val labelBn: String) {
    CLASS_START("class_start", "ক্লাস শুরু"),
    CLASS_END("class_end", "ক্লাস শেষ"),
    EXAM_START("exam_start", "পরীক্ষা শুরু"),
    EXAM_END("exam_end", "পরীক্ষা শেষ"),
    LIVE_PROGRESS_TICK("live_progress_tick", "লাইভ প্রোগ্রেস টিক"),
    MIDNIGHT_ROLLOVER("midnight_rollover", "মধ্যরাত অটো-রিসেট");

    companion object {
        fun fromCode(code: String?): WidgetAlarmReason =
            entries.firstOrNull { it.code == code } ?: MIDNIGHT_ROLLOVER
    }
}

data class NextWidgetAlarmPlan(
    val triggerAtEpochMs: Long,
    val reason: WidgetAlarmReason,
    val isLiveNow: Boolean
)

data class WidgetRealtimeStatus(
    val canScheduleExactAlarms: Boolean,
    val isIgnoringBatteryOptimizations: Boolean,
    val nextTriggerEpochMs: Long,
    val nextReason: WidgetAlarmReason?,
    val nextTriggerLabelBn: String
)

/**
 * Fully offline, zero-network scheduler for home-screen widgets.
 *
 * - Reads today's routines, holidays, and exams strictly from local Room DB in Asia/Dhaka (BST).
 * - Schedules exact AlarmManager wakeups (with safe setWindow fallback on Android 12+ when exact
 *   alarm permission is not granted) for:
 *     1. Every class start & end boundary
 *     2. Every exam start & end boundary
 *     3. A lightweight 5-minute progress tick ONLY while a class or exam is currently live
 *     4. Midnight 00:01 BST day rollover (auto-resets widget day/exam/month switchers)
 */
object WidgetRealtimeAlarmScheduler {

    const val ACTION_WIDGET_ALARM_TRIGGER = "bd.pro.ahcphysics.action.WIDGET_REALTIME_ALARM"
    const val EXTRA_ALARM_REASON = "extra_widget_alarm_reason"
    const val EXTRA_SCHEDULED_DATE_BST = "extra_scheduled_date_bst"

    private const val REQUEST_CODE_BOUNDARY_ALARM = 4101
    private const val PREFS_NAME = "ahc_widget_realtime_prefs"
    private const val KEY_NEXT_TRIGGER_MS = "next_trigger_epoch_ms"
    private const val KEY_NEXT_REASON = "next_trigger_reason"
    private const val KEY_LAST_LIVE_TICK_ACTIVE = "last_live_tick_active"
    private const val LIVE_TICK_INTERVAL_MINUTES = 5L
    private const val BOUNDARY_MIN_LEAD_SECONDS = 2L
    private const val TICK_BOUNDARY_GUARD_SECONDS = 20L
    private const val WINDOW_FALLBACK_LENGTH_MS = 60_000L

    private val statusTimeFormatter = DateTimeFormatter.ofPattern("d MMM, h:mm a", Locale.US)

    /**
     * Pure scheduling planner (BST-normalized) so JVM/Robolectric tests can validate every edge case.
     */
    fun computeNextAlarmPlan(
        nowInstant: Instant,
        todayRoutines: List<ClassRoutine>,
        todayHolidayClosed: Boolean,
        examSubjects: List<ExamSubjectItem>,
        liveTickIntervalMinutes: Long = LIVE_TICK_INTERVAL_MINUTES
    ): NextWidgetAlarmPlan {
        val bst = AcademicScheduleLogic.BST_ZONE
        val todayBst = AcademicScheduleLogic.todayBst(nowInstant)
        val nowTimeBst = AcademicScheduleLogic.nowTimeBst(nowInstant)
        val minFuture = nowInstant.plusSeconds(BOUNDARY_MIN_LEAD_SECONDS)

        val candidates = mutableListOf<Pair<Instant, WidgetAlarmReason>>()

        // Always include midnight rollover (00:01 BST next day) so day/exam/month switchers reset cleanly.
        val midnightRollover = todayBst.plusDays(1).atTime(0, 1).atZone(bst).toInstant()
        candidates += midnightRollover to WidgetAlarmReason.MIDNIGHT_ROLLOVER

        var hasLiveClass = false
        if (!todayHolidayClosed) {
            for (routine in todayRoutines) {
                val start = AcademicScheduleLogic.parseLocalTime(routine.startTime) ?: continue
                val end = AcademicScheduleLogic.parseLocalTime(routine.endTime) ?: start.plusMinutes(45)
                if (!end.isAfter(start)) continue

                if (!nowTimeBst.isBefore(start) && nowTimeBst.isBefore(end)) {
                    hasLiveClass = true
                }

                val startInstant = todayBst.atTime(start).atZone(bst).toInstant()
                val endInstant = todayBst.atTime(end).atZone(bst).toInstant()
                if (startInstant.isAfter(minFuture)) {
                    candidates += startInstant to WidgetAlarmReason.CLASS_START
                }
                if (endInstant.isAfter(minFuture)) {
                    candidates += endInstant to WidgetAlarmReason.CLASS_END
                }
            }
        }

        val todayBstIso = todayBst.toString()
        var hasLiveExam = false
        for (subject in examSubjects) {
            val subjectDateIso = subject.examDate.trim().take(10)
            if (subjectDateIso != todayBstIso) continue

            val status = ExamExportUtils.resolveSubjectStatus(subject, nowInstant)
            if (status == ExamSubjectStatus.ONGOING) {
                hasLiveExam = true
            }

            val startInstant = ExamExportUtils.parseBstExamInstant(subject.examDate, subject.startTime, 9)
            val endInstant = ExamExportUtils.parseBstExamInstant(subject.examDate, subject.endTime, 13)
                ?: startInstant?.plusSeconds((subject.durationMinutes.takeIf { it > 0 } ?: 240) * 60L)

            if (startInstant != null && startInstant.isAfter(minFuture)) {
                candidates += startInstant to WidgetAlarmReason.EXAM_START
            }
            if (endInstant != null && endInstant.isAfter(minFuture)) {
                candidates += endInstant to WidgetAlarmReason.EXAM_END
            }
        }

        val earliest = candidates.minByOrNull { it.first }
            ?: (midnightRollover to WidgetAlarmReason.MIDNIGHT_ROLLOVER)

        val isLiveNow = hasLiveClass || hasLiveExam
        if (isLiveNow) {
            val nextTick = nowInstant.plus(Duration.ofMinutes(liveTickIntervalMinutes.coerceAtLeast(1L)))
            val tickGuardLimit = earliest.first.minusSeconds(TICK_BOUNDARY_GUARD_SECONDS)
            if (nextTick.isBefore(tickGuardLimit)) {
                return NextWidgetAlarmPlan(
                    triggerAtEpochMs = nextTick.toEpochMilli(),
                    reason = WidgetAlarmReason.LIVE_PROGRESS_TICK,
                    isLiveNow = true
                )
            }
        }

        return NextWidgetAlarmPlan(
            triggerAtEpochMs = earliest.first.toEpochMilli(),
            reason = earliest.second,
            isLiveNow = isLiveNow
        )
    }

    /**
     * Reads cached Room schedule strictly offline and arms the next AlarmManager trigger.
     */
    suspend fun scheduleNext(context: Context): NextWidgetAlarmPlan = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val nowInstant = Instant.now()
        val todayBst = AcademicScheduleLogic.todayBst(nowInstant)

        val db = AppDatabase.getInstance(appContext)
        val dao = db.academicDao()
        val prefs = PreferencesRepository(appContext).getSnapshot()

        val holidays = runCatching { dao.getHolidaysSnapshot().map { it.toDomain() } }.getOrDefault(emptyList())
        val todayHolidayStatus = HolidayScheduleLogic.resolveDayHolidayStatus(todayBst, holidays)

        val allRoutines = runCatching { dao.getAllRoutinesSnapshot().map { it.toDomain() } }.getOrDefault(emptyList())
        val todayRoutines = allRoutines.filter { item ->
            val yearMatches = item.academicYear.equals(prefs.academicYear.code, ignoreCase = true) ||
                item.academicYear.equals("all", ignoreCase = true)
            val sessionMatches = prefs.academicSession.equals("All", ignoreCase = true) ||
                item.session.isBlank() ||
                item.session.equals(prefs.academicSession, ignoreCase = true)
            yearMatches && sessionMatches && item.dayOfWeek == todayBst.dayOfWeek.value
        }.filter { routine ->
            HolidayScheduleLogic.findOverlappingPartialHoliday(routine, todayHolidayStatus.partialHolidays) == null
        }

        val examSubjects = runCatching { dao.getExamSubjectsSnapshot().map { it.toDomain() } }.getOrDefault(emptyList())

        val plan = computeNextAlarmPlan(
            nowInstant = nowInstant,
            todayRoutines = todayRoutines,
            todayHolidayClosed = todayHolidayStatus.isClosedDay,
            examSubjects = examSubjects
        )

        armAlarm(appContext, plan, todayBst.toString())
        saveStatus(appContext, plan)
        plan
    }

    private fun armAlarm(context: Context, plan: NextWidgetAlarmPlan, scheduledDateBst: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, WidgetAlarmReceiver::class.java).apply {
            action = ACTION_WIDGET_ALARM_TRIGGER
            putExtra(EXTRA_ALARM_REASON, plan.reason.code)
            putExtra(EXTRA_SCHEDULED_DATE_BST, scheduledDateBst)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_BOUNDARY_ALARM,
            intent,
            flags
        )

        // Cancel any previous pending trigger before arming the fresh one.
        runCatching { alarmManager.cancel(pendingIntent) }

        val canExact = canScheduleExactAlarms(context)
        val armedExact = if (canExact) {
            runCatching {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    plan.triggerAtEpochMs,
                    pendingIntent
                )
            }.isSuccess
        } else {
            false
        }

        if (!armedExact) {
            // Battery-safe, Play-policy-compliant fallback window on Android 12+/14+ when exact alarm is denied.
            val windowArmed = runCatching {
                alarmManager.setWindow(
                    AlarmManager.RTC_WAKEUP,
                    plan.triggerAtEpochMs,
                    WINDOW_FALLBACK_LENGTH_MS,
                    pendingIntent
                )
            }.isSuccess
            if (!windowArmed) {
                runCatching {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        plan.triggerAtEpochMs,
                        pendingIntent
                    )
                }
            }
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, WidgetAlarmReceiver::class.java).apply {
            action = ACTION_WIDGET_ALARM_TRIGGER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_BOUNDARY_ALARM,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        runCatching { alarmManager.cancel(pendingIntent) }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching { alarmManager.canScheduleExactAlarms() }.getOrDefault(false)
        } else {
            true
        }
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return runCatching { pm.isIgnoringBatteryOptimizations(context.packageName) }.getOrDefault(false)
    }

    fun readRealtimeStatus(context: Context): WidgetRealtimeStatus {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val triggerMs = prefs.getLong(KEY_NEXT_TRIGGER_MS, 0L)
        val reasonCode = prefs.getString(KEY_NEXT_REASON, null)
        val reason = if (triggerMs > 0L) WidgetAlarmReason.fromCode(reasonCode) else null
        val formattedTime = if (triggerMs > 0L) {
            val timeStr = Instant.ofEpochMilli(triggerMs)
                .atZone(AcademicScheduleLogic.BST_ZONE)
                .format(statusTimeFormatter)
            "${reason?.labelBn ?: "আপডেট"} · $timeStr BST"
        } else {
            "সক্রিয় করা হচ্ছে…"
        }
        return WidgetRealtimeStatus(
            canScheduleExactAlarms = canScheduleExactAlarms(appContext),
            isIgnoringBatteryOptimizations = isIgnoringBatteryOptimizations(appContext),
            nextTriggerEpochMs = triggerMs,
            nextReason = reason,
            nextTriggerLabelBn = formattedTime
        )
    }

    fun openBatteryOptimizationSettings(context: Context) {
        val appDetailsIntent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val openedAppDetails = runCatching { context.startActivity(appDetailsIntent) }.isSuccess
        if (openedAppDetails) return

        val batteryListIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val openedBatteryList = runCatching { context.startActivity(batteryListIntent) }.isSuccess
        if (!openedBatteryList) {
            val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(fallback) }
        }
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            val opened = runCatching { context.startActivity(intent) }.isSuccess
            if (opened) return
        }
        openBatteryOptimizationSettings(context)
    }

    private fun saveStatus(context: Context, plan: NextWidgetAlarmPlan) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putLong(KEY_NEXT_TRIGGER_MS, plan.triggerAtEpochMs)
            putString(KEY_NEXT_REASON, plan.reason.code)
            putBoolean(KEY_LAST_LIVE_TICK_ACTIVE, plan.isLiveNow)
        }
    }
}
