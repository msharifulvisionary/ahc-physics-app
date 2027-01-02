package com.example.util

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.AppUpdateDownloadState
import com.example.domain.model.Sha256Status
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

enum class ApkInstallLaunchResult {
    LAUNCHED,
    NEEDS_UNKNOWN_SOURCE_PERMISSION,
    SHA_MISMATCH,
    FILE_MISSING,
    FAILED
}

/**
 * Coordinates safe, reliable HTTPS APK downloads into internal `filesDir/apk_updates/`
 * and launches Android's native PackageInstaller directly via [FileProvider].
 *
 * Streams via OkHttp across all supported Android versions (API 26–37+) to avoid OEM
 * DownloadManager failures on GitHub 302 redirects and APK MIME restrictions, while
 * validating HTTP status, Content-Type, ZIP/APK magic bytes, SHA-256 digest, and
 * parsed APK packageName/versionCode before launching the installer.
 */
object AppUpdateDownloadManager {

    private const val APK_UPDATES_DIR = "apk_updates"
    private val bstZone: ZoneId = ZoneId.of("Asia/Dhaka")

    private val githubBlobRegex = Regex(
        """^https://github\.com/([^/]+)/([^/]+)/blob/(.+)$""",
        RegexOption.IGNORE_CASE
    )

    private val apkHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()
    }

    /**
     * Normalizes common GitHub & Google Drive links into direct HTTPS download endpoints.
     */
    fun normalizeApkDownloadUrl(rawUrl: String?): String? {
        val safe = AcademicScheduleLogic.safeHttpsUrlOrNull(rawUrl) ?: return null
        val blobMatch = githubBlobRegex.find(safe)
        if (blobMatch != null) {
            val owner = blobMatch.groupValues[1]
            val repo = blobMatch.groupValues[2]
            val rest = blobMatch.groupValues[3].substringBefore("?")
            return "https://raw.githubusercontent.com/$owner/$repo/$rest"
        }
        val driveId = ExternalLinks.extractGoogleDriveId(safe)
        if (driveId != null) {
            return "https://drive.google.com/uc?export=download&id=$driveId"
        }
        return safe
    }

    /**
     * Verifies the first 2 bytes match the ZIP/APK signature ('P', 'K').
     */
    fun isValidApkHeader(header: ByteArray, length: Int): Boolean {
        return length >= 2 && header[0] == 0x50.toByte() && header[1] == 0x4B.toByte()
    }

    fun buildSafeApkFileName(versionName: String, uniqueSuffix: String = ""): String {
        val safeVersion = versionName
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .trim('_', '.')
            .take(28)
            .ifBlank { "latest" }
        val cleanSuffix = uniqueSuffix.replace(Regex("[^a-zA-Z0-9_-]"), "").take(10)
        return if (cleanSuffix.isNotBlank()) {
            "ahc-physics-$safeVersion-$cleanSuffix.apk"
        } else {
            "ahc-physics-$safeVersion.apk"
        }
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
        val today = Instant.ofEpochMilli(nowMs).atZone(bstZone).toLocalDate()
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

    fun getApkUpdatesDir(context: Context): File {
        return File(context.filesDir, APK_UPDATES_DIR).apply {
            if (!exists()) mkdirs()
        }
    }

    fun cleanupDownloadedApks(context: Context) {
        val dir = File(context.filesDir, APK_UPDATES_DIR)
        if (!dir.exists()) return
        runCatching {
            dir.listFiles()?.forEach { file ->
                if (file.isFile && file.name.endsWith(".apk", ignoreCase = true)) {
                    file.delete()
                }
            }
        }
    }

    fun readArchivePackageInfo(context: Context, apkFile: File): PackageInfo? {
        if (!apkFile.exists()) return null
        return runCatching {
            val pm = context.packageManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.PackageInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(apkFile.absolutePath, 0)
            }
        }.getOrNull()
    }

    fun extractArchiveVersionCode(info: PackageInfo?): Int {
        if (info == null) return 0
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode.toInt()
        } else {
            @Suppress("DEPRECATION")
            info.versionCode
        }
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching { context.packageManager.canRequestPackageInstalls() }.getOrDefault(false)
        } else {
            true
        }
    }

    fun createUnknownAppSourcesIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            )
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS)
        }
    }

    fun createInstallApkIntent(context: Context, localApkPath: String): Intent? {
        if (localApkPath.isBlank()) return null
        val apkFile = File(localApkPath)
        if (!apkFile.exists() || apkFile.length() < 1024L) return null
        val uri = runCatching {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        }.getOrNull() ?: return null

        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
            putExtra(Intent.EXTRA_RETURN_RESULT, true)
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    fun launchApkInstaller(
        context: Context,
        localApkPath: String,
        sha256Status: Sha256Status = Sha256Status.NOT_PROVIDED
    ): ApkInstallLaunchResult {
        if (sha256Status == Sha256Status.MISMATCH) {
            Toast.makeText(
                context,
                "সতর্কতা: ডাউনলোড করা ফাইলের SHA-256 মেলেনি। আবার ডাউনলোড করুন।",
                Toast.LENGTH_LONG
            ).show()
            return ApkInstallLaunchResult.SHA_MISMATCH
        }

        val apkFile = File(localApkPath)
        if (localApkPath.isBlank() || !apkFile.exists() || apkFile.length() < 1024L) {
            return ApkInstallLaunchResult.FILE_MISSING
        }

        if (!canRequestPackageInstalls(context)) {
            return ApkInstallLaunchResult.NEEDS_UNKNOWN_SOURCE_PERMISSION
        }

        val installIntent = createInstallApkIntent(context, localApkPath)
            ?: return ApkInstallLaunchResult.FAILED

        val primaryStarted = runCatching {
            context.startActivity(installIntent)
        }.isSuccess
        if (primaryStarted) return ApkInstallLaunchResult.LAUNCHED

        // Fallback to ACTION_INSTALL_PACKAGE for older/customized OEM installers
        val apkUri = runCatching {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        }.getOrNull()
        if (apkUri != null) {
            @Suppress("DEPRECATION")
            val fallbackIntent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
                data = apkUri
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
                putExtra(Intent.EXTRA_RETURN_RESULT, true)
                if (context !is Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            if (runCatching { context.startActivity(fallbackIntent) }.isSuccess) {
                return ApkInstallLaunchResult.LAUNCHED
            }
        }

        Toast.makeText(
            context,
            "Package Installer চালু করা যায়নি — Browser দিয়ে ডাউনলোড করে ইনস্টল করুন।",
            Toast.LENGTH_LONG
        ).show()
        return ApkInstallLaunchResult.FAILED
    }

    /**
     * Streams APK directly via OkHttp into `filesDir/apk_updates/` (accessible to [FileProvider]
     * across all Android versions 8–16+ without storage permission), validates APK signature
     * + SHA-256 + parsed archive packageName/versionCode, and readies direct PackageInstaller launch.
     */
    suspend fun downloadApkDirect(
        context: Context,
        rawUrl: String,
        versionName: String,
        expectedSha256: String,
        targetVersionCode: Int = 0,
        onStateChange: (AppUpdateDownloadState) -> Unit
    ): AppUpdateDownloadState = withContext(Dispatchers.IO) {
        val normalizedUrl = normalizeApkDownloadUrl(rawUrl)
            ?: return@withContext AppUpdateDownloadState.Failed(
                message = "সঠিক HTTPS ডাউনলোড লিংক পাওয়া যায়নি",
                versionName = versionName,
                apkUrl = rawUrl
            )

        val requestId = System.currentTimeMillis()
        onStateChange(
            AppUpdateDownloadState.Downloading(
                downloadId = requestId,
                bytesDownloaded = 0L,
                totalBytes = 0L,
                progressPercent = 0,
                versionName = versionName
            )
        )

        val request = Request.Builder()
            .url(normalizedUrl)
            .header("User-Agent", "AHCPhysicsAndroid/${BuildConfig.VERSION_NAME} (Android ${Build.VERSION.RELEASE})")
            .header("Accept", "application/vnd.android.package-archive, application/octet-stream, */*")
            .build()

        cleanupDownloadedApks(context)
        val fileName = buildSafeApkFileName(versionName, (requestId % 10000L).toString())
        val outDir = getApkUpdatesDir(context)
        val targetFile = File(outDir, fileName)

        try {
            val call = apkHttpClient.newCall(request)
            call.execute().use { response ->
                if (!response.isSuccessful) {
                    val errMsg = when (response.code) {
                        404 -> "GitHub লিংকে APK ফাইল পাওয়া যায়নি (HTTP 404)"
                        401, 403 -> "ফাইল ডাউনলোড ব্লক করা হয়েছে (HTTP ${response.code}) — GitHub repo public আছে কি না দেখুন"
                        else -> "সার্ভার থেকে ডাউনলোড ব্যর্থ হয়েছে (HTTP ${response.code})"
                    }
                    return@withContext AppUpdateDownloadState.Failed(
                        message = errMsg,
                        versionName = versionName,
                        apkUrl = normalizedUrl
                    )
                }

                val body = response.body ?: return@withContext AppUpdateDownloadState.Failed(
                    message = "সার্ভার থেকে খালি রেসপন্স এসেছে",
                    versionName = versionName,
                    apkUrl = normalizedUrl
                )

                val contentType = response.header("Content-Type").orEmpty().lowercase()
                if (contentType.contains("text/html")) {
                    return@withContext AppUpdateDownloadState.Failed(
                        message = "লিংকটি সরাসরি APK ফাইল নয় (HTML পেজ এসেছে) — Browser দিয়ে খুলুন বা GitHub direct release APK link দিন",
                        versionName = versionName,
                        apkUrl = normalizedUrl
                    )
                }

                val totalBytes = body.contentLength().coerceAtLeast(0L)
                val normalizedExpected = expectedSha256.trim().lowercase()
                val computeSha = normalizedExpected.matches(Regex("^[0-9a-f]{64}$"))
                val digest = if (computeSha) MessageDigest.getInstance("SHA-256") else null

                var bytesReadTotal = 0L
                var lastEmitTimeMs = 0L
                var lastEmitPct = -1
                var headerChecked = false
                val buffer = ByteArray(16 * 1024)

                FileOutputStream(targetFile).use { out ->
                    body.byteStream().use { input ->
                        while (true) {
                            coroutineContext.ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            if (!headerChecked) {
                                headerChecked = true
                                if (!isValidApkHeader(buffer, read)) {
                                    throw IOException("INVALID_APK_HEADER")
                                }
                            }
                            out.write(buffer, 0, read)
                            digest?.update(buffer, 0, read)
                            bytesReadTotal += read

                            val now = System.currentTimeMillis()
                            val pct = if (totalBytes > 0L) {
                                ((bytesReadTotal * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            } else {
                                0
                            }
                            if (now - lastEmitTimeMs >= 160L || pct != lastEmitPct) {
                                lastEmitTimeMs = now
                                lastEmitPct = pct
                                onStateChange(
                                    AppUpdateDownloadState.Downloading(
                                        downloadId = requestId,
                                        bytesDownloaded = bytesReadTotal,
                                        totalBytes = totalBytes,
                                        progressPercent = pct,
                                        versionName = versionName
                                    )
                                )
                            }
                        }
                        out.flush()
                    }
                }

                if (bytesReadTotal < 1024L) {
                    throw IOException("INVALID_APK_HEADER")
                }

                // Validate archive packageName & versionCode before offering PackageInstaller
                val archiveInfo = readArchivePackageInfo(context, targetFile)
                val archivePkg = archiveInfo?.packageName.orEmpty()
                if (archivePkg.isNotBlank() && archivePkg != context.packageName) {
                    targetFile.delete()
                    return@withContext AppUpdateDownloadState.Failed(
                        message = "ডাউনলোড করা APK এই অ্যাপের প্যাকেজের সাথে মেলে না ($archivePkg)",
                        versionName = versionName,
                        apkUrl = normalizedUrl
                    )
                }
                val archiveVersionCode = extractArchiveVersionCode(archiveInfo)
                if (archiveVersionCode > 0 && archiveVersionCode <= BuildConfig.VERSION_CODE) {
                    targetFile.delete()
                    return@withContext AppUpdateDownloadState.Failed(
                        message = "সার্ভারের APK ফাইলটি বর্তমান ভার্সনের সমান বা পুরোনো (Build $archiveVersionCode)",
                        versionName = versionName,
                        apkUrl = normalizedUrl
                    )
                }

                val resolvedVersionCode = if (archiveVersionCode > 0) archiveVersionCode else targetVersionCode
                val shaStatus = when {
                    !computeSha && normalizedExpected.isBlank() -> Sha256Status.NOT_PROVIDED
                    !computeSha -> Sha256Status.UNAVAILABLE
                    digest != null -> {
                        val actualHex = digest.digest().joinToString("") { b -> "%02x".format(b) }
                        if (actualHex == normalizedExpected) Sha256Status.VERIFIED else Sha256Status.MISMATCH
                    }
                    else -> Sha256Status.UNAVAILABLE
                }

                AppUpdateNotificationManager.showDownloadCompletedNotification(
                    context = context,
                    fileName = fileName,
                    versionName = versionName
                )

                AppUpdateDownloadState.Completed(
                    downloadId = requestId,
                    fileName = fileName,
                    versionName = versionName,
                    sha256Status = shaStatus,
                    localApkPath = targetFile.absolutePath,
                    targetVersionCode = resolvedVersionCode
                )
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            runCatching { targetFile.delete() }
            throw e
        } catch (e: IOException) {
            runCatching { targetFile.delete() }
            val msg = if (e.message == "INVALID_APK_HEADER") {
                "ডাউনলোড করা ফাইলটি সঠিক APK নয় — GitHub release direct APK link যাচাই করুন"
            } else {
                "নেটওয়ার্ক সমস্যার কারণে ডাউনলোড ব্যর্থ হয়েছে — আবার চেষ্টা করুন বা Browser ব্যবহার করুন"
            }
            AppUpdateDownloadState.Failed(
                message = msg,
                versionName = versionName,
                apkUrl = normalizedUrl
            )
        } catch (e: Exception) {
            runCatching { targetFile.delete() }
            AppUpdateDownloadState.Failed(
                message = "ডাউনলোড ব্যর্থ হয়েছে — Browser দিয়ে চেষ্টা করুন",
                versionName = versionName,
                apkUrl = normalizedUrl
            )
        }
    }

    /**
     * Hardened DownloadManager fallback retained for backward-compatible DownloadManager queries.
     */
    fun enqueueLegacyDownloadManager(
        context: Context,
        rawUrl: String,
        versionName: String
    ): Long {
        val safeUrl = normalizeApkDownloadUrl(rawUrl)
        if (safeUrl == null) {
            Toast.makeText(context, "সঠিক HTTPS ডাউনলোড লিংক পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
            return -1L
        }
        val fileName = buildSafeApkFileName(versionName, (System.currentTimeMillis() % 10000L).toString())
        return runCatching {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val request = DownloadManager.Request(Uri.parse(safeUrl))
                .setTitle("AHC Physics $versionName")
                .setDescription("নতুন আপডেট ডাউনলোড হচ্ছে")
                .addRequestHeader("User-Agent", "AHCPhysicsAndroid/${BuildConfig.VERSION_NAME} (Android)")
                .addRequestHeader("Accept", "*/*")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)
            dm.enqueue(request)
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
