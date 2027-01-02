package com.example.util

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
import androidx.core.content.edit
import com.example.MainActivity
import com.example.R
import com.example.domain.model.BloodCampaignItem
import com.example.domain.model.ExamInfo
import com.example.domain.model.Notice
import com.example.domain.model.UserPreferences

/**
 * Manages user-filtered notification channels for:
 * - Urgent Notices
 * - General Notices
 * - Exam Updates
 * - Blood Donation Requests
 * - Class & Exam Reminders
 *
 * Uses a local seen-ID baseline so first sync never floods the user with historical alerts.
 */
object AcademicAlertNotificationManager {

    const val CHANNEL_URGENT_NOTICES = "ahc_urgent_notices"
    const val CHANNEL_GENERAL_NOTICES = "ahc_general_notices"
    const val CHANNEL_EXAM_UPDATES = "ahc_exam_updates"
    const val CHANNEL_BLOOD_REQUESTS = "ahc_blood_requests"
    const val CHANNEL_REMINDERS = "ahc_class_exam_reminders"

    private const val PREFS_SEEN = "ahc_seen_alert_ids"
    private const val KEY_INITIALIZED = "baseline_initialized"
    private const val KEY_SEEN_NOTICES = "seen_notices"
    private const val KEY_SEEN_EXAMS = "seen_exams"
    private const val KEY_SEEN_BLOOD = "seen_blood"
    private const val MAX_TRACKED_IDS = 120

    fun hasPostNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channels = listOf(
            NotificationChannel(
                CHANNEL_URGENT_NOTICES,
                "Urgent Notices",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "জরুরি বিভাগীয় নোটিশ"
            },
            NotificationChannel(
                CHANNEL_GENERAL_NOTICES,
                "General Notices",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "সাধারণ নোটিশ ও ঘোষণা"
            },
            NotificationChannel(
                CHANNEL_EXAM_UPDATES,
                "Exam Updates",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "পরীক্ষার রুটিন ও আপডেট"
            },
            NotificationChannel(
                CHANNEL_BLOOD_REQUESTS,
                "Blood Donation Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "জরুরি রক্তদানের আবেদন ও ক্যাম্পেইন"
            },
            NotificationChannel(
                CHANNEL_REMINDERS,
                "Class & Exam Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "ক্লাস ও পরীক্ষা শুরুর পূর্বের রিমাইন্ডার"
            }
        )
        channels.forEach { nm.createNotificationChannel(it) }
    }

    fun notifyNewItemsAfterSync(
        context: Context,
        prefs: UserPreferences,
        notices: List<Notice>,
        exams: List<ExamInfo>,
        bloodCampaigns: List<BloodCampaignItem>
    ) {
        val sp = context.getSharedPreferences(PREFS_SEEN, Context.MODE_PRIVATE)
        val initialized = sp.getBoolean(KEY_INITIALIZED, false)

        val currentNoticeIds = notices.map { it.id }.take(MAX_TRACKED_IDS).toSet()
        val currentExamIds = exams.map { it.id }.take(MAX_TRACKED_IDS).toSet()
        val currentBloodIds = bloodCampaigns.map { it.id }.take(MAX_TRACKED_IDS).toSet()

        if (!initialized) {
            sp.edit {
                putBoolean(KEY_INITIALIZED, true)
                putStringSet(KEY_SEEN_NOTICES, currentNoticeIds)
                putStringSet(KEY_SEEN_EXAMS, currentExamIds)
                putStringSet(KEY_SEEN_BLOOD, currentBloodIds)
            }
            return
        }

        val seenNotices = sp.getStringSet(KEY_SEEN_NOTICES, emptySet()).orEmpty()
        val seenExams = sp.getStringSet(KEY_SEEN_EXAMS, emptySet()).orEmpty()
        val seenBlood = sp.getStringSet(KEY_SEEN_BLOOD, emptySet()).orEmpty()

        val newNotices = notices.filter { it.id !in seenNotices }
        val newExams = exams.filter { it.id !in seenExams }
        val newBlood = bloodCampaigns.filter { it.id !in seenBlood }

        // Save updated baseline first so repeated failures never double-notify.
        sp.edit {
            putStringSet(KEY_SEEN_NOTICES, (seenNotices + currentNoticeIds).toList().takeLast(MAX_TRACKED_IDS).toSet())
            putStringSet(KEY_SEEN_EXAMS, (seenExams + currentExamIds).toList().takeLast(MAX_TRACKED_IDS).toSet())
            putStringSet(KEY_SEEN_BLOOD, (seenBlood + currentBloodIds).toList().takeLast(MAX_TRACKED_IDS).toSet())
        }

        if (!hasPostNotificationPermission(context)) return
        ensureChannels(context)

        newNotices.take(2).forEachIndexed { idx, notice ->
            val isUrgent = notice.category == com.example.domain.model.NoticeCategory.IMPORTANT
            val allowed = if (isUrgent) prefs.notifyUrgentNotices else prefs.notifyGeneralNotices
            if (!allowed) return@forEachIndexed
            val channel = if (isUrgent) CHANNEL_URGENT_NOTICES else CHANNEL_GENERAL_NOTICES
            val header = if (isUrgent) "জরুরি নোটিশ" else "নতুন নোটিশ"
            postNotification(
                context = context,
                notificationId = 8100 + idx + (notice.id.hashCode() and 0xFF),
                channelId = channel,
                title = "$header • ${notice.title}",
                body = notice.summary.ifBlank { notice.body.ifBlank { notice.title } },
                route = DeepLinkContract.noticeDetailRoute(notice.id),
                highPriority = isUrgent
            )
        }

        if (prefs.notifyExamUpdates) {
            newExams.take(1).forEach { exam ->
                postNotification(
                    context = context,
                    notificationId = 8400 + (exam.id.hashCode() and 0xFF),
                    channelId = CHANNEL_EXAM_UPDATES,
                    title = "পরীক্ষার আপডেট • ${exam.title}",
                    body = exam.description.ifBlank { exam.venue.ifBlank { "নতুন পরীক্ষার সময়সূচি যুক্ত হয়েছে" } },
                    route = DeepLinkContract.ROUTE_EXAM,
                    highPriority = true
                )
            }
        }

        if (prefs.notifyBloodRequests) {
            newBlood.take(1).forEach { campaign ->
                postNotification(
                    context = context,
                    notificationId = 8600 + (campaign.id.hashCode() and 0xFF),
                    channelId = CHANNEL_BLOOD_REQUESTS,
                    title = "রক্তদানের আবেদন • ${campaign.title}",
                    body = campaign.description.ifBlank { campaign.startDate.ifBlank { "বিস্তারিত জানতে অ্যাপ খুলুন" } },
                    route = DeepLinkContract.ROUTE_BLOOD_SEARCH,
                    highPriority = true
                )
            }
        }
    }

    fun postReminderNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        route: String
    ): Boolean {
        if (!hasPostNotificationPermission(context)) return false
        ensureChannels(context)
        return postNotification(
            context = context,
            notificationId = notificationId,
            channelId = CHANNEL_REMINDERS,
            title = title,
            body = body,
            route = route,
            highPriority = true
        )
    }

    private fun postNotification(
        context: Context,
        notificationId: Int,
        channelId: String,
        title: String,
        body: String,
        route: String,
        highPriority: Boolean
    ): Boolean {
        return runCatching {
            val tapIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(DeepLinkContract.EXTRA_ROUTE, route)
            }
            val pi = PendingIntent.getActivity(
                context,
                notificationId,
                tapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_ahc_logo_square)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(if (highPriority) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return false
            }
            try {
                NotificationManagerCompat.from(context).notify(notificationId, notification)
                true
            } catch (_: SecurityException) {
                false
            }
        }.getOrDefault(false)
    }
}
