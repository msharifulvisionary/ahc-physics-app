package com.example.widget

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.model.AcademicScheduleLogic
import com.example.util.DeepLinkContract
import com.example.util.ExamExportUtils
import com.example.util.ExamSubjectStatus
import java.time.Instant

data class LiveOngoingNotificationState(
    val title: String,
    val contentText: String,
    val subText: String,
    val endEpochMs: Long,
    val progressPercent: Int,
    val targetRoute: String
)

/**
 * Posts and auto-dismisses a lightweight ongoing notification while a class or exam is LIVE.
 * Uses Android's native Chronometer countdown (`setUsesChronometer` + `setChronometerCountDown`)
 * so the remaining timer updates directly on the lock screen and shade with zero CPU wakeups.
 */
object LiveClassNotificationManager {
    const val CHANNEL_ID = "ahc_live_class_status"
    const val NOTIFICATION_ID = 7101

    /**
     * Pure helper so JVM/Robolectric tests can validate notification content and dismissal logic.
     */
    fun resolveNotificationState(
        snapshot: WidgetSnapshot,
        nowInstant: Instant = Instant.now()
    ): LiveOngoingNotificationState? {
        if (!snapshot.prefs.liveClassNotificationEnabled) return null

        val nowEpochMs = nowInstant.toEpochMilli()
        val todayBst = AcademicScheduleLogic.todayBst(nowInstant)
        val nowTimeBst = AcademicScheduleLogic.nowTimeBst(nowInstant)

        // 1. Live exam takes priority over regular class
        val liveExam = snapshot.examSubjects.firstOrNull {
            ExamExportUtils.resolveSubjectStatus(it, nowInstant) == ExamSubjectStatus.ONGOING
        }
        if (liveExam != null) {
            val startInstant = ExamExportUtils.parseBstExamInstant(liveExam.examDate, liveExam.startTime, 9)
            val endInstant = ExamExportUtils.parseBstExamInstant(liveExam.examDate, liveExam.endTime, 13)
                ?: startInstant?.plusSeconds((liveExam.durationMinutes.takeIf { it > 0 } ?: 240) * 60L)
            val endMs = endInstant?.toEpochMilli() ?: return null
            if (endMs <= nowEpochMs) return null

            val frac = ExamExportUtils.computeLiveExamProgressFraction(liveExam, nowInstant) ?: 0.05f
            val remainingLabel = AcademicScheduleLogic.formatRemainingLabelBn(endMs - nowEpochMs)
            val hallText = liveExam.roomNo.takeIf { it.isNotBlank() }?.let { "Hall: $it · " }.orEmpty()
            return LiveOngoingNotificationState(
                title = liveExam.subjectName,
                contentText = "$hallText$remainingLabel",
                subText = "LIVE পরীক্ষা",
                endEpochMs = endMs,
                progressPercent = (frac * 100f).toInt().coerceIn(0, 100),
                targetRoute = DeepLinkContract.ROUTE_EXAM
            )
        }

        // 2. Live class today (only when day is not closed)
        val liveClass = if (!snapshot.todayHolidayStatus.isClosedDay) snapshot.currentClass else null
        if (liveClass != null) {
            val endMs = AcademicScheduleLogic.classEndEpochMs(liveClass, todayBst) ?: return null
            if (endMs <= nowEpochMs) return null

            val frac = AcademicScheduleLogic.computeLiveClassProgressFraction(liveClass, nowTimeBst) ?: 0.05f
            val remainingLabel = AcademicScheduleLogic.formatRemainingLabelBn(endMs - nowEpochMs)
            val teacher = AcademicScheduleLogic.cleanTeacherDisplayName(liveClass.teacherName)
            val contentText = buildString {
                if (teacher.isNotBlank() && snapshot.prefs.showTeacherAndRoom) {
                    append(teacher)
                    append(" · ")
                }
                append(remainingLabel)
            }
            return LiveOngoingNotificationState(
                title = liveClass.subjectName,
                contentText = contentText,
                subText = "LIVE ক্লাস",
                endEpochMs = endMs,
                progressPercent = (frac * 100f).toInt().coerceIn(0, 100),
                targetRoute = DeepLinkContract.ROUTE_ROUTINE
            )
        }

        return null
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun syncNotification(context: Context, snapshot: WidgetSnapshot) {
        val appContext = context.applicationContext
        val state = resolveNotificationState(snapshot)
        if (state == null || !hasNotificationPermission(appContext)) {
            cancel(appContext)
            return
        }

        ensureChannel(appContext)

        val tapIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(DeepLinkContract.EXTRA_ROUTE, state.targetRoute)
        }
        val pendingIntent = PendingIntent.getActivity(
            appContext,
            NOTIFICATION_ID,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_ahc_logo_square)
            .setContentTitle(state.title)
            .setContentText(state.contentText)
            .setSubText(state.subText)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setWhen(state.endEpochMs)
            .setShowWhen(true)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setProgress(100, state.progressPercent, false)
            .build()

        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    appContext,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification)
            }
        } catch (_: SecurityException) {
        }
    }

    fun cancel(context: Context) {
        runCatching {
            NotificationManagerCompat.from(context.applicationContext).cancel(NOTIFICATION_ID)
        }
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) != null) return
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.live_notif_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.live_notif_channel_desc)
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
                setSound(null, null)
            }
            nm.createNotificationChannel(channel)
        }
    }
}
