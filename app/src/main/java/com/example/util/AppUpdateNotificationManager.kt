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
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.model.UpdateCheckResult

/**
 * Posts a single clean notification when a newer version of AHC Physics is detected
 * from ahcphysics.pro.bd/app-update.json. Tapping opens the Settings update card directly.
 */
object AppUpdateNotificationManager {

    const val CHANNEL_ID = "ahc_app_updates"
    const val NOTIFICATION_ID = 4208

    data class UpdateNotificationCopy(
        val title: String,
        val shortText: String,
        val expandedText: String
    )

    fun resolveNotificationCopy(update: UpdateCheckResult.UpdateAvailable): UpdateNotificationCopy {
        val versionLabel = update.latestVersionName.ifBlank { "v${update.latestVersionCode}" }
        val title = "নতুন আপডেট পাওয়া গেছে ($versionLabel)"
        val notesClean = update.releaseNotes
            .replace(Regex("[\\r\\n]+"), " • ")
            .replace(Regex("[*★☆✨🔥🚀🎉]+"), "")
            .trim()
            .take(160)
        val upgradeHint = "আগের অ্যাপ uninstall না করেই সরাসরি আপডেট করতে ট্যাপ করুন।"
        val shortText = if (update.forceUpdate) {
            "জরুরি আপডেট · $upgradeHint"
        } else {
            upgradeHint
        }
        val expandedText = if (notesClean.isNotBlank()) {
            "$notesClean\n\n$upgradeHint"
        } else {
            upgradeHint
        }
        return UpdateNotificationCopy(
            title = title,
            shortText = shortText,
            expandedText = expandedText
        )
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

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.update_notif_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.update_notif_channel_desc)
            enableVibration(true)
            setShowBadge(true)
        }
        manager.createNotificationChannel(channel)
    }

    fun showUpdateAvailableNotification(
        context: Context,
        update: UpdateCheckResult.UpdateAvailable
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return false
        val copy = resolveNotificationCopy(update)

        val openSettingsIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(DeepLinkContract.EXTRA_ROUTE, DeepLinkContract.ROUTE_SETTINGS)
        }
        val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val contentIntent = PendingIntent.getActivity(context, 4208, openSettingsIntent, pendingFlags)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_ahc_logo_square)
            .setContentTitle(copy.title)
            .setContentText(copy.shortText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(copy.expandedText))
            .setPriority(if (update.forceUpdate) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(contentIntent)
            .addAction(
                R.drawable.ic_ahc_logo_square,
                "আপডেট দেখুন",
                contentIntent
            )
            .build()

        return runCatching {
            manager.notify(NOTIFICATION_ID, notification)
            true
        }.getOrDefault(false)
    }

    fun showDownloadCompletedNotification(
        context: Context,
        fileName: String,
        versionName: String
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return false

        val openSettingsIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(DeepLinkContract.EXTRA_ROUTE, DeepLinkContract.ROUTE_SETTINGS)
        }
        val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val contentIntent = PendingIntent.getActivity(context, 4209, openSettingsIntent, pendingFlags)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_ahc_logo_square)
            .setContentTitle("আপডেট ডাউনলোড সম্পন্ন ($versionName)")
            .setContentText("$fileName — সরাসরি ইনস্টল করতে ট্যাপ করুন (uninstall করতে হবে না)")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(contentIntent)
            .addAction(
                R.drawable.ic_ahc_logo_square,
                "ইনস্টল করুন",
                contentIntent
            )
            .build()

        return runCatching {
            manager.notify(NOTIFICATION_ID + 1, notification)
            true
        }.getOrDefault(false)
    }

    fun clearNotification(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        runCatching {
            manager.cancel(NOTIFICATION_ID)
            manager.cancel(NOTIFICATION_ID + 1)
        }
    }
}
