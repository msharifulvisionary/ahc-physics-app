package com.example.util

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.AppUpdateDownloadState
import com.example.domain.model.Sha256Status
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.security.MessageDigest
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Coordinates safe HTTPS APK downloads through Android's system DownloadManager with
 * live progress querying, optional SHA-256 checksum verification, and zero-permission
 * installation handoff via the system Downloads app / notification.
 *
 * Does NOT require REQUEST_INSTALL_PACKAGES (Google Play policy compliant).
 */
object AppUpdateDownloadManager {

    private val bstZone: ZoneId = ZoneId.of("Asia/Dhaka")

    fun buildSafeApkFileName(versionName: String): String {
        val safeVersion = versionName
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .trim('_', '.')
            .take(32)
            .ifBlank { "latest" }
        return "ahc-physics-$safeVersion.apk"
    }

    fun formatFileSizeMb(bytes: Long): String {
        if (bytes <= 0L) return ""
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1.0) {
            String.format(Locale.US, "%.1f MB", mb)
        } else {
            val kb = (bytes / 1024.0).coerceAtLeast(1.0)
            String.format(Locale.US, "%.0f KB", kb)
        }
    }

    fun formatLastCheckedLabelBn(epochMs: Long, nowMs: Long = System.currentTimeMillis()): String {
        if (epochMs <= 0L) return "এখনো চেক করা হয়নি"
        val checkedZdt = Instant.ofEpochMilli(epochMs).atZone(bstZone)
        val today = LocalDate.ofInstant(Instant.ofEpochMilli(nowMs), bstZone)
        val timeText = checkedZdt.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH))
        return when (checkedZdt.toLocalDate()) {
            today -> "আজ $timeText"
            today.minusDays(1) -> "গতকাল $timeText"
            else -> checkedZdt.format(DateTimeFormatter.ofPattern("dd MMM, hh:mm a", Locale.ENGLISH))
        }
    }

    /**
     * Streams a downloaded file and compares its SHA-256 digest against the expected hex value.
     */
    fun verifyStreamSha256(input: InputStream, expectedHex: String): Sha256Status {
        val normalizedExpected = expectedHex.trim().lowercase()
        if (normalizedExpected.isBlank()) return Sha256Status.NOT_PROVIDED
        if (!normalizedExpected.matches(Regex("^[0-9a-f]{64}$"))) return Sha256Status.UNAVAILABLE
        return runCatching {
            val digest = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(8192)
            var read = input.read(buffer)
            while (read != -1) {
                digest.update(buffer, 0, read)
                read = input.read(buffer)
            }
            val actualHex = digest.digest().joinToString("") { b -> "%02x".format(b) }
            if (actualHex == normalizedExpected) Sha256Status.VERIFIED else Sha256Status.MISMATCH
        }.getOrDefault(Sha256Status.UNAVAILABLE)
    }

    /**
     * Enqueues a trusted HTTPS APK download using DownloadManager and returns the download ID,
     * or -1L if the URL was blocked or DownloadManager was unavailable.
     */
    fun enqueueApkDownload(
        context: Context,
        rawUrl: String,
        versionName: String
    ): Long {
        val safeUrl = AcademicScheduleLogic.safeHttpsUrlOrNull(rawUrl)
        if (safeUrl == null) {
            Toast.makeText(context, "সঠিক HTTPS ডাউনলোড লিংক পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
            return -1L
        }
        val fileName = buildSafeApkFileName(versionName)
        return runCatching {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val request = DownloadManager.Request(Uri.parse(safeUrl))
                .setTitle("AHC Physics $versionName")
                .setDescription("নতুন আপডেট ডাউনলোড হচ্ছে (uninstall করতে হবে না)")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setMimeType("application/vnd.android.package-archive")
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)
            val id = dm.enqueue(request)
            Toast.makeText(
                context,
                "ডাউনলোড শুরু হয়েছে — শেষ হলে নোটিফিকেশনে ট্যাপ করে আপডেট করুন",
                Toast.LENGTH_LONG
            ).show()
            id
        }.getOrElse {
            ExternalLinks.openHttpsUrl(context, safeUrl)
            -1L
        }
    }

    suspend fun queryDownloadState(
        context: Context,
        downloadId: Long,
        versionName: String,
        fileName: String,
        expectedSha256: String,
        apkUrl: String
    ): AppUpdateDownloadState = withContext(Dispatchers.IO) {
        if (downloadId <= 0L) return@withContext AppUpdateDownloadState.Idle
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
            ?: return@withContext AppUpdateDownloadState.Idle
        runCatching {
            dm.query(DownloadManager.Query().setFilterById(downloadId)).use { cursor ->
                if (cursor == null || !cursor.moveToFirst()) {
                    return@withContext AppUpdateDownloadState.Idle
                }
                val statusCol = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                val soFarCol = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                val totalCol = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                val reasonCol = cursor.getColumnIndex(DownloadManager.COLUMN_REASON)

                val status = if (statusCol >= 0) cursor.getInt(statusCol) else -1
                val bytesSoFar = if (soFarCol >= 0) cursor.getLong(soFarCol).coerceAtLeast(0L) else 0L
                val totalBytes = if (totalCol >= 0) cursor.getLong(totalCol).coerceAtLeast(0L) else 0L
                val reason = if (reasonCol >= 0) cursor.getInt(reasonCol) else 0

                when (status) {
                    DownloadManager.STATUS_PENDING,
                    DownloadManager.STATUS_PAUSED,
                    DownloadManager.STATUS_RUNNING -> {
                        val percent = if (totalBytes > 0L) {
                            ((bytesSoFar * 100L) / totalBytes).toInt().coerceIn(0, 100)
                        } else {
                            0
                        }
                        AppUpdateDownloadState.Downloading(
                            downloadId = downloadId,
                            bytesDownloaded = bytesSoFar,
                            totalBytes = totalBytes,
                            progressPercent = percent,
                            versionName = versionName
                        )
                    }
                    DownloadManager.STATUS_SUCCESSFUL -> {
                        val shaStatus = if (expectedSha256.isNotBlank()) {
                            val uri = runCatching { dm.getUriForDownloadedFile(downloadId) }.getOrNull()
                            if (uri != null) {
                                runCatching {
                                    context.contentResolver.openInputStream(uri)?.use { stream ->
                                        verifyStreamSha256(stream, expectedSha256)
                                    } ?: Sha256Status.UNAVAILABLE
                                }.getOrDefault(Sha256Status.UNAVAILABLE)
                            } else {
                                Sha256Status.UNAVAILABLE
                            }
                        } else {
                            Sha256Status.NOT_PROVIDED
                        }
                        AppUpdateDownloadState.Completed(
                            downloadId = downloadId,
                            fileName = fileName.ifBlank { buildSafeApkFileName(versionName) },
                            versionName = versionName,
                            sha256Status = shaStatus
                        )
                    }
                    DownloadManager.STATUS_FAILED -> {
                        AppUpdateDownloadState.Failed(
                            message = mapDownloadFailureReasonBn(reason),
                            versionName = versionName,
                            apkUrl = apkUrl
                        )
                    }
                    else -> AppUpdateDownloadState.Idle
                }
            }
        }.getOrDefault(AppUpdateDownloadState.Idle)
    }

    fun cancelDownload(context: Context, downloadId: Long) {
        if (downloadId <= 0L) return
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager ?: return
        runCatching { dm.remove(downloadId) }
    }

    /**
     * Opens the system Downloads app where the user taps the downloaded APK to install
     * directly over the existing version without uninstalling.
     */
    fun openDownloadsFolder(context: Context) {
        val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(
                context,
                "ফোনের Downloads ফোল্ডার খুলে AHC Physics APK ফাইলে ট্যাপ করুন",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun mapDownloadFailureReasonBn(reason: Int): String = when (reason) {
        DownloadManager.ERROR_CANNOT_RESUME -> "ডাউনলোড রিজিউম করা যায়নি"
        DownloadManager.ERROR_DEVICE_NOT_FOUND -> "স্টোরেজ পাওয়া যায়নি"
        DownloadManager.ERROR_INSUFFICIENT_SPACE -> "ফোনে পর্যাপ্ত ফাঁকা জায়গা নেই"
        DownloadManager.ERROR_FILE_ERROR -> "ফাইল সংরক্ষণে সমস্যা হয়েছে"
        DownloadManager.ERROR_HTTP_DATA_ERROR -> "সার্ভার থেকে ফাইল ডাউনলোড হয়নি"
        DownloadManager.ERROR_TOO_MANY_REDIRECTS -> "ডাউনলোড লিংকে অতিরিক্ত রিডাইরেক্ট"
        DownloadManager.ERROR_UNHANDLED_HTTP_CODE -> "সার্ভার সাড়া দেয়নি ($reason)"
        else -> "ডাউনলোড ব্যর্থ হয়েছে — আবার চেষ্টা করুন"
    }
}
