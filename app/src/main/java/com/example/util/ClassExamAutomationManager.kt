package com.example.util

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.edit
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.local.toDomain
import com.example.domain.model.AcademicHoliday
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.ClassRoutine
import com.example.domain.model.ExamSubjectItem
import com.example.domain.model.HolidayScheduleLogic
import com.example.domain.model.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant

data class PlannedReminderEvent(
    val triggerAtEpochMs: Long,
    val title: String,
    val body: String,
    val route: String,
    val requestTag: String
)

data class PlannedDndTransition(
    val triggerAtEpochMs: Long,
    val enterQuietMode: Boolean,
    val mode: String,
    val classTitle: String
)

/**
 * Schedules offline AlarmManager triggers for:
 * 1. Class reminders (5 / 10 / 15 minutes before class start)
 * 2. Exam reminders (3 hours and/or 1 day before exam start)
 * 3. Auto Silent / Vibrate (DND) during class hours with safe restoration after class ends
 */
object ClassExamAutomationManager {

    const val ACTION_REMINDER = "bd.pro.ahcphysics.action.CLASS_EXAM_REMINDER"
    const val ACTION_DND_TRANSITION = "bd.pro.ahcphysics.action.CLASS_DND_TRANSITION"

    private const val EXTRA_TITLE = "extra_title"
    private const val EXTRA_BODY = "extra_body"
    private const val EXTRA_ROUTE = "extra_route"
    private const val EXTRA_REQ_TAG = "extra_req_tag"
    private const val EXTRA_DND_ENTER = "extra_dnd_enter"
    private const val EXTRA_DND_MODE = "extra_dnd_mode"
    private const val EXTRA_DND_CLASS_TITLE = "extra_dnd_class_title"

    private const val REQ_CODE_REMINDER = 6201
    private const val REQ_CODE_DND = 6202
    private const val WINDOW_FALLBACK_MS = 60_000L

    private const val PREFS_DND = "ahc_auto_dnd_state"
    private const val KEY_ACTIVE = "dnd_active_by_app"
    private const val KEY_PREV_RINGER = "prev_ringer_mode"
    private const val KEY_PREV_FILTER = "prev_interruption_filter"

    fun hasDndPolicyAccess(context: Context): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return false
        return nm.isNotificationPolicyAccessGranted
    }

    fun openAppInfoSettings(context: Context): Boolean {
        val appDetailsIntent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(appDetailsIntent) }.isSuccess) return true
        val fallback = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(fallback) }.isSuccess
    }

    fun openDndPolicySettings(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(intent) }.isSuccess) return true
        return openAppInfoSettings(context)
    }

    fun computeNextReminder(
        nowInstant: Instant,
        allRoutines: List<ClassRoutine>,
        holidays: List<AcademicHoliday>,
        examSubjects: List<ExamSubjectItem>,
        prefs: UserPreferences
    ): PlannedReminderEvent? {
        val bst = AcademicScheduleLogic.BST_ZONE
        val todayBst = AcademicScheduleLogic.todayBst(nowInstant)
        val minFuture = nowInstant.plusSeconds(10)
        val candidates = mutableListOf<PlannedReminderEvent>()

        // 1. Class reminders (today & tomorrow)
        if (prefs.classReminderMinutes > 0) {
            val yearRoutines = allRoutines.filter {
                it.academicYear.equals(prefs.academicYear.code, ignoreCase = true) ||
                    it.academicYear.equals("all", ignoreCase = true)
            }.filter {
                prefs.academicSession.equals("All", ignoreCase = true) ||
                    it.session.isBlank() ||
                    it.session.equals(prefs.academicSession, ignoreCase = true)
            }

            for (dayOffset in 0L..2L) {
                val date = todayBst.plusDays(dayOffset)
                val holidayStatus = HolidayScheduleLogic.resolveDayHolidayStatus(date, holidays)
                if (holidayStatus.isClosedDay) continue

                val dayRoutines = yearRoutines.filter { it.dayOfWeek == date.dayOfWeek.value }
                for (routine in dayRoutines) {
                    val start = AcademicScheduleLogic.parseLocalTime(routine.startTime) ?: continue
                    val classStart = date.atTime(start).atZone(bst).toInstant()
                    val trigger = classStart.minusSeconds(prefs.classReminderMinutes * 60L)
                    if (!trigger.isAfter(minFuture)) continue

                    val roomText = routine.roomNumber.takeIf { it.isNotBlank() }?.let { " • রুম: $it" }.orEmpty()
                    val leadBn = AcademicScheduleLogic.toBengaliDigits(prefs.classReminderMinutes.toString())
                    candidates += PlannedReminderEvent(
                        triggerAtEpochMs = trigger.toEpochMilli(),
                        title = "${leadBn} মিনিট পর ক্লাস • ${routine.subjectName}",
                        body = "সময়: ${routine.startTime}$roomText",
                        route = DeepLinkContract.ROUTE_ROUTINE,
                        requestTag = "cls_${date}_${routine.id}"
                    )
                }
            }
        }

        // 2. Exam reminders (3 hours & 1 day before)
        if (prefs.examReminder3hEnabled || prefs.examReminder1dEnabled) {
            for (subject in examSubjects) {
                val startInstant = ExamExportUtils.parseBstExamInstant(subject.examDate, subject.startTime, 9)
                    ?: continue
                val roomText = subject.roomNo.takeIf { it.isNotBlank() }?.let { " • হল: $it" }.orEmpty()

                if (prefs.examReminder3hEnabled) {
                    val trigger3h = startInstant.minusSeconds(3 * 60 * 60L)
                    if (trigger3h.isAfter(minFuture)) {
                        candidates += PlannedReminderEvent(
                            triggerAtEpochMs = trigger3h.toEpochMilli(),
                            title = "৩ ঘণ্টা পর পরীক্ষা • ${subject.subjectName}",
                            body = "শুরু: ${subject.startTime}$roomText",
                            route = DeepLinkContract.ROUTE_EXAM,
                            requestTag = "ex3h_${subject.id}"
                        )
                    }
                }
                if (prefs.examReminder1dEnabled) {
                    val trigger1d = startInstant.minusSeconds(24 * 60 * 60L)
                    if (trigger1d.isAfter(minFuture)) {
                        candidates += PlannedReminderEvent(
                            triggerAtEpochMs = trigger1d.toEpochMilli(),
                            title = "আগামীকাল পরীক্ষা • ${subject.subjectName}",
                            body = "তারিখ: ${subject.examDate} • শুরু: ${subject.startTime}$roomText",
                            route = DeepLinkContract.ROUTE_EXAM,
                            requestTag = "ex1d_${subject.id}"
                        )
                    }
                }
            }
        }

        return candidates.minByOrNull { it.triggerAtEpochMs }
    }

    fun computeNextDndTransition(
        nowInstant: Instant,
        allRoutines: List<ClassRoutine>,
        holidays: List<AcademicHoliday>,
        prefs: UserPreferences
    ): Pair<Boolean, PlannedDndTransition?> {
        if (!prefs.autoDndEnabled) return false to null

        val bst = AcademicScheduleLogic.BST_ZONE
        val todayBst = AcademicScheduleLogic.todayBst(nowInstant)
        val minFuture = nowInstant.plusSeconds(2)

        val yearRoutines = allRoutines.filter {
            it.academicYear.equals(prefs.academicYear.code, ignoreCase = true) ||
                it.academicYear.equals("all", ignoreCase = true)
        }.filter {
            prefs.academicSession.equals("All", ignoreCase = true) ||
                it.session.isBlank() ||
                it.session.equals(prefs.academicSession, ignoreCase = true)
        }

        var insideClassNow = false
        var currentClassEnd: Instant? = null
        val upcomingStarts = mutableListOf<Pair<Instant, String>>()

        for (dayOffset in 0L..2L) {
            val date = todayBst.plusDays(dayOffset)
            val holidayStatus = HolidayScheduleLogic.resolveDayHolidayStatus(date, holidays)
            if (holidayStatus.isClosedDay) continue

            for (routine in yearRoutines.filter { it.dayOfWeek == date.dayOfWeek.value }) {
                val start = AcademicScheduleLogic.parseLocalTime(routine.startTime) ?: continue
                val end = AcademicScheduleLogic.parseLocalTime(routine.endTime) ?: start.plusMinutes(45)
                if (!end.isAfter(start)) continue

                val startInstant = date.atTime(start).atZone(bst).toInstant()
                val endInstant = date.atTime(end).atZone(bst).toInstant()

                if (!nowInstant.isBefore(startInstant) && nowInstant.isBefore(endInstant)) {
                    insideClassNow = true
                    if (currentClassEnd == null || endInstant.isAfter(currentClassEnd)) {
                        currentClassEnd = endInstant
                    }
                } else if (startInstant.isAfter(minFuture)) {
                    upcomingStarts += startInstant to routine.subjectName
                }
            }
        }

        if (insideClassNow && currentClassEnd != null) {
            return true to PlannedDndTransition(
                triggerAtEpochMs = currentClassEnd.toEpochMilli(),
                enterQuietMode = false,
                mode = prefs.autoDndMode,
                classTitle = ""
            )
        }

        val nextStart = upcomingStarts.minByOrNull { it.first }
        return false to nextStart?.let { (startAt, title) ->
            PlannedDndTransition(
                triggerAtEpochMs = startAt.toEpochMilli(),
                enterQuietMode = true,
                mode = prefs.autoDndMode,
                classTitle = title
            )
        }
    }

    suspend fun rescheduleAll(context: Context) = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val db = AppDatabase.getInstance(appContext)
        val prefs = PreferencesRepository(appContext).getSnapshot()
        val now = Instant.now()

        val routines = db.academicDao().getAllRoutinesSnapshot().map { it.toDomain() }
        val holidays = db.academicDao().getHolidaysSnapshot().map { it.toDomain() }
        val exams = db.academicDao().getExamSubjectsSnapshot().map { it.toDomain() }

        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return@withContext

        // 1. Schedule next class/exam reminder
        val nextReminder = computeNextReminder(now, routines, holidays, exams, prefs)
        val reminderIntent = Intent(appContext, ClassExamAlarmReceiver::class.java).apply {
            action = ACTION_REMINDER
        }
        if (nextReminder != null) {
            reminderIntent.putExtra(EXTRA_TITLE, nextReminder.title)
            reminderIntent.putExtra(EXTRA_BODY, nextReminder.body)
            reminderIntent.putExtra(EXTRA_ROUTE, nextReminder.route)
            reminderIntent.putExtra(EXTRA_REQ_TAG, nextReminder.requestTag)
            val pi = PendingIntent.getBroadcast(
                appContext,
                REQ_CODE_REMINDER,
                reminderIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            scheduleSafe(alarmManager, nextReminder.triggerAtEpochMs, pi)
        } else {
            val pi = PendingIntent.getBroadcast(
                appContext,
                REQ_CODE_REMINDER,
                reminderIntent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) alarmManager.cancel(pi)
        }

        // 2. Sync immediate DND state & schedule next transition
        val (insideNow, nextDnd) = computeNextDndTransition(now, routines, holidays, prefs)
        if (!prefs.autoDndEnabled) {
            restorePreviousRingerIfNeeded(appContext)
        } else if (hasDndPolicyAccess(appContext)) {
            if (insideNow) {
                enterQuietMode(appContext, prefs.autoDndMode)
            } else {
                restorePreviousRingerIfNeeded(appContext)
            }
        }

        val dndIntent = Intent(appContext, ClassExamAlarmReceiver::class.java).apply {
            action = ACTION_DND_TRANSITION
        }
        if (nextDnd != null && hasDndPolicyAccess(appContext)) {
            dndIntent.putExtra(EXTRA_DND_ENTER, nextDnd.enterQuietMode)
            dndIntent.putExtra(EXTRA_DND_MODE, nextDnd.mode)
            dndIntent.putExtra(EXTRA_DND_CLASS_TITLE, nextDnd.classTitle)
            val pi = PendingIntent.getBroadcast(
                appContext,
                REQ_CODE_DND,
                dndIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            scheduleSafe(alarmManager, nextDnd.triggerAtEpochMs, pi)
        } else {
            val pi = PendingIntent.getBroadcast(
                appContext,
                REQ_CODE_DND,
                dndIntent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) alarmManager.cancel(pi)
        }
    }

    internal fun enterQuietMode(context: Context, mode: String) {
        if (!hasDndPolicyAccess(context)) return
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val sp = context.getSharedPreferences(PREFS_DND, Context.MODE_PRIVATE)

        if (!sp.getBoolean(KEY_ACTIVE, false)) {
            sp.edit {
                putBoolean(KEY_ACTIVE, true)
                putInt(KEY_PREV_RINGER, audioManager.ringerMode)
                putInt(KEY_PREV_FILTER, nm.currentInterruptionFilter)
            }
        }

        if (mode == UserPreferences.DND_MODE_SILENT) {
            runCatching {
                nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
            }.onFailure {
                runCatching { audioManager.ringerMode = AudioManager.RINGER_MODE_VIBRATE }
            }
        } else {
            runCatching {
                audioManager.ringerMode = AudioManager.RINGER_MODE_VIBRATE
            }
        }
    }

    internal fun restorePreviousRingerIfNeeded(context: Context) {
        val sp = context.getSharedPreferences(PREFS_DND, Context.MODE_PRIVATE)
        if (!sp.getBoolean(KEY_ACTIVE, false)) return

        val prevRinger = sp.getInt(KEY_PREV_RINGER, AudioManager.RINGER_MODE_NORMAL)
        val prevFilter = sp.getInt(KEY_PREV_FILTER, NotificationManager.INTERRUPTION_FILTER_ALL)
        sp.edit { putBoolean(KEY_ACTIVE, false) }

        if (!hasDndPolicyAccess(context)) return
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        runCatching {
            nm?.setInterruptionFilter(prevFilter)
            audioManager?.ringerMode = prevRinger
        }
    }

    private fun scheduleSafe(alarmManager: AlarmManager, triggerAtMs: Long, pi: PendingIntent) {
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
        runCatching {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
            } else {
                alarmManager.setWindow(AlarmManager.RTC_WAKEUP, triggerAtMs, WINDOW_FALLBACK_MS, pi)
            }
        }.onFailure {
            runCatching {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
            }
        }
    }
}

class ClassExamAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val appContext = context.applicationContext
        val pendingResult = goAsync()

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                when (action) {
                    ClassExamAutomationManager.ACTION_REMINDER -> {
                        val title = intent.getStringExtra("extra_title").orEmpty()
                        val body = intent.getStringExtra("extra_body").orEmpty()
                        val route = intent.getStringExtra("extra_route").orEmpty().ifBlank { DeepLinkContract.ROUTE_ROUTINE }
                        val tag = intent.getStringExtra("extra_req_tag").orEmpty()
                        if (title.isNotBlank()) {
                            AcademicAlertNotificationManager.postReminderNotification(
                                context = appContext,
                                notificationId = 9100 + (tag.hashCode() and 0xFF),
                                title = title,
                                body = body,
                                route = route
                            )
                        }
                    }
                    ClassExamAutomationManager.ACTION_DND_TRANSITION -> {
                        val enter = intent.getBooleanExtra("extra_dnd_enter", false)
                        val mode = intent.getStringExtra("extra_dnd_mode") ?: UserPreferences.DND_MODE_VIBRATE
                        if (enter) {
                            ClassExamAutomationManager.enterQuietMode(appContext, mode)
                        } else {
                            ClassExamAutomationManager.restorePreviousRingerIfNeeded(appContext)
                        }
                    }
                }
                ClassExamAutomationManager.rescheduleAll(appContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
