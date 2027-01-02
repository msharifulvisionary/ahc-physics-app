package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.domain.model.AcademicYear
import com.example.domain.model.UserPreferences
import com.example.domain.model.WidgetThemeMode
import com.example.domain.model.WidgetType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

enum class OfflineDocCategory(val code: String, val labelBn: String) {
    BOOK("book", "PDF বই"),
    QUESTION("question", "প্রশ্নপত্র"),
    NOTE("note", "নোটস"),
    OTHER("other", "অন্যান্য");

    companion object {
        fun fromCode(code: String?): OfflineDocCategory =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OTHER
    }
}

data class OfflineDownloadEntry(
    val id: String,
    val title: String,
    val category: OfflineDocCategory,
    val fileName: String,
    val sizeBytes: Long,
    val savedAtEpochMs: Long,
    val sourceUrl: String = ""
)

data class StorageUsageStats(
    val cacheBytes: Long,
    val offlineDownloadsBytes: Long,
    val offlineFileCount: Int
) {
    val totalBytes: Long get() = cacheBytes + offlineDownloadsBytes
}

/**
 * Manages private, zero-permission offline storage for saved PDF books, question papers,
 * and study notes, plus app cache inspection/clearing.
 */
object OfflineDownloadRepository {

    private const val DIR_NAME = "offline_downloads"
    private const val INDEX_FILE = "index.json"

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    fun downloadsDir(context: Context): File =
        File(context.filesDir, DIR_NAME).apply { if (!exists()) mkdirs() }

    private fun indexFile(context: Context): File = File(downloadsDir(context), INDEX_FILE)

    fun listDownloads(context: Context): List<OfflineDownloadEntry> {
        val dir = downloadsDir(context)
        val idxFile = indexFile(context)
        val entries = mutableListOf<OfflineDownloadEntry>()

        if (idxFile.exists()) {
            runCatching {
                val arr = JSONArray(idxFile.readText(Charsets.UTF_8))
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val fileName = obj.optString("fileName").trim()
                    if (fileName.isBlank()) continue
                    val file = File(dir, fileName)
                    if (!file.exists()) continue
                    entries += OfflineDownloadEntry(
                        id = obj.optString("id").ifBlank { fileName },
                        title = obj.optString("title").ifBlank { fileName },
                        category = OfflineDocCategory.fromCode(obj.optString("category")),
                        fileName = fileName,
                        sizeBytes = file.length(),
                        savedAtEpochMs = obj.optLong("savedAtEpochMs", file.lastModified()),
                        sourceUrl = obj.optString("sourceUrl")
                    )
                }
            }
        }
        return entries.sortedByDescending { it.savedAtEpochMs }
    }

    private fun saveIndex(context: Context, entries: List<OfflineDownloadEntry>) {
        val arr = JSONArray()
        entries.forEach { entry ->
            arr.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("title", entry.title)
                    put("category", entry.category.code)
                    put("fileName", entry.fileName)
                    put("sizeBytes", entry.sizeBytes)
                    put("savedAtEpochMs", entry.savedAtEpochMs)
                    put("sourceUrl", entry.sourceUrl)
                }
            )
        }
        indexFile(context).writeText(arr.toString(), Charsets.UTF_8)
    }

    suspend fun saveFromUrl(
        context: Context,
        rawUrl: String,
        title: String,
        category: OfflineDocCategory
    ): Result<OfflineDownloadEntry> = withContext(Dispatchers.IO) {
        runCatching {
            val safeUrl = ExternalLinks.normalizeDirectDownloadUrl(rawUrl)
                ?: throw IllegalArgumentException("অবৈধ লিংক")
            val request = Request.Builder()
                .url(safeUrl)
                .header("User-Agent", "AHCPhysicsAndroid (Android)")
                .build()

            val response = httpClient.newCall(request).execute()
            response.use { resp ->
                if (!resp.isSuccessful) {
                    throw IllegalStateException("ডাউনলোড ব্যর্থ (HTTP ${resp.code})")
                }
                val body = resp.body ?: throw IllegalStateException("ফাইলটি খালি")
                val safeTitle = title
                    .replace(Regex("[^\\p{L}\\p{N}._-]"), "_")
                    .trim('_')
                    .take(40)
                    .ifBlank { "ahc_doc" }
                val ext = when {
                    resp.header("Content-Type")?.contains("pdf", ignoreCase = true) == true -> "pdf"
                    safeUrl.substringBefore("?").lowercase().endsWith(".pdf") -> "pdf"
                    safeUrl.substringBefore("?").lowercase().endsWith(".png") -> "png"
                    safeUrl.substringBefore("?").lowercase().endsWith(".jpg") -> "jpg"
                    safeUrl.substringBefore("?").lowercase().endsWith(".jpeg") -> "jpg"
                    else -> "pdf"
                }
                val id = UUID.randomUUID().toString().take(8)
                val fileName = "${safeTitle}_$id.$ext"
                val dest = File(downloadsDir(context), fileName)

                body.byteStream().use { input ->
                    FileOutputStream(dest).use { output ->
                        input.copyTo(output, bufferSize = 16 * 1024)
                    }
                }

                val entry = OfflineDownloadEntry(
                    id = id,
                    title = title.ifBlank { fileName },
                    category = category,
                    fileName = fileName,
                    sizeBytes = dest.length(),
                    savedAtEpochMs = System.currentTimeMillis(),
                    sourceUrl = safeUrl
                )
                val existing = listDownloads(context).toMutableList()
                existing.removeAll { it.sourceUrl.isNotBlank() && it.sourceUrl == safeUrl }
                existing.add(0, entry)
                saveIndex(context, existing)
                entry
            }
        }
    }

    fun deleteEntry(context: Context, entry: OfflineDownloadEntry): Boolean {
        val file = File(downloadsDir(context), entry.fileName)
        val deleted = !file.exists() || file.delete()
        val updated = listDownloads(context).filterNot { it.id == entry.id }
        saveIndex(context, updated)
        return deleted
    }

    fun openEntry(context: Context, entry: OfflineDownloadEntry) {
        val file = File(downloadsDir(context), entry.fileName)
        if (!file.exists()) {
            Toast.makeText(context, "ফাইলটি পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
            return
        }
        val mime = when (file.extension.lowercase(Locale.US)) {
            "pdf" -> "application/pdf"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            else -> "*/*"
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "ফাইল খোলার অ্যাপ পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareEntry(context: Context, entry: OfflineDownloadEntry) {
        val file = File(downloadsDir(context), entry.fileName)
        if (!file.exists()) {
            Toast.makeText(context, "ফাইলটি পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
            return
        }
        val mime = when (file.extension.lowercase(Locale.US)) {
            "pdf" -> "application/pdf"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            else -> "*/*"
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, entry.title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, entry.title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
    }

    fun getStorageStats(context: Context): StorageUsageStats {
        val cacheBytes = dirSizeBytes(context.cacheDir)
        val downloads = listDownloads(context)
        val offlineBytes = downloads.sumOf { it.sizeBytes }
        return StorageUsageStats(
            cacheBytes = cacheBytes,
            offlineDownloadsBytes = offlineBytes,
            offlineFileCount = downloads.size
        )
    }

    fun clearAppCache(context: Context): Long {
        val before = dirSizeBytes(context.cacheDir)
        context.cacheDir?.listFiles()?.forEach { child ->
            runCatching { child.deleteRecursively() }
        }
        val after = dirSizeBytes(context.cacheDir)
        return (before - after).coerceAtLeast(0L)
    }

    private fun dirSizeBytes(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var total = 0L
        dir.walkTopDown().forEach { f ->
            if (f.isFile) total += f.length()
        }
        return total
    }

    fun formatBytes(bytes: Long): String {
        val safe = bytes.coerceAtLeast(0L)
        return when {
            safe >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", safe / (1024.0 * 1024.0))
            safe >= 1024L -> String.format(Locale.US, "%.0f KB", safe / 1024.0)
            else -> "$safe B"
        }
    }
}

/**
 * Exports and imports all user settings as a portable JSON file via Storage Access Framework.
 */
object SettingsBackupManager {

    private const val SCHEMA_VERSION = 1

    fun exportToJson(prefs: UserPreferences): String {
        val overridesObj = JSONObject()
        prefs.widgetThemeOverrides.forEach { (type, mode) ->
            overridesObj.put(type.key, mode.code)
        }
        return JSONObject().apply {
            put("app", "AHC Physics")
            put("schemaVersion", SCHEMA_VERSION)
            put("exportedAtEpochMs", System.currentTimeMillis())
            put("academicYear", prefs.academicYear.code)
            put("academicSession", prefs.academicSession)
            put("showPracticalSeparately", prefs.showPracticalSeparately)
            put("showTeacherAndRoom", prefs.showTeacherAndRoom)
            put("importantNoticesOnly", prefs.importantNoticesOnly)
            put("autoSyncEnabled", prefs.autoSyncEnabled)
            put("syncIntervalHours", prefs.syncIntervalHours)
            put("compactWidgetMode", prefs.compactWidgetMode)
            put("widgetTheme", prefs.widgetTheme.code)
            put("widgetOpacity", prefs.widgetOpacity.toDouble())
            put("liveClassNotificationEnabled", prefs.liveClassNotificationEnabled)
            put("autoExamModeEnabled", prefs.autoExamModeEnabled)
            put("widgetThemeOverrides", overridesObj)
            put("appIconStyleCode", prefs.appIconStyleCode)
            put("notifyUrgentNotices", prefs.notifyUrgentNotices)
            put("notifyGeneralNotices", prefs.notifyGeneralNotices)
            put("notifyExamUpdates", prefs.notifyExamUpdates)
            put("notifyBloodRequests", prefs.notifyBloodRequests)
            put("classReminderMinutes", prefs.classReminderMinutes)
            put("examReminder3hEnabled", prefs.examReminder3hEnabled)
            put("examReminder1dEnabled", prefs.examReminder1dEnabled)
            put("autoDndEnabled", prefs.autoDndEnabled)
            put("autoDndMode", prefs.autoDndMode)
        }.toString(2)
    }

    fun importFromJson(rawJson: String): Result<UserPreferences> = runCatching {
        val obj = JSONObject(rawJson)
        val schema = obj.optInt("schemaVersion", 0)
        if (schema <= 0) {
            throw IllegalArgumentException("অবৈধ ব্যাকআপ ফাইল")
        }

        val overridesMap = mutableMapOf<WidgetType, WidgetThemeMode>()
        val overridesObj = obj.optJSONObject("widgetThemeOverrides")
        if (overridesObj != null) {
            WidgetType.entries.forEach { type ->
                val rawMode = overridesObj.optString(type.key, "")
                if (rawMode.isNotBlank()) {
                    overridesMap[type] = WidgetThemeMode.fromCode(rawMode)
                }
            }
        }

        val sessionRaw = obj.optString("academicSession", UserPreferences.DEFAULT_SESSION)
        val safeSession = if (sessionRaw in UserPreferences.AVAILABLE_SESSIONS) {
            sessionRaw
        } else {
            UserPreferences.DEFAULT_SESSION
        }

        val intervalRaw = obj.optInt("syncIntervalHours", 2)
        val safeInterval = if (intervalRaw in UserPreferences.SYNC_INTERVAL_OPTIONS) intervalRaw else 2

        val classRemRaw = obj.optInt("classReminderMinutes", 0)
        val safeClassRem = if (classRemRaw in UserPreferences.CLASS_REMINDER_OPTIONS) classRemRaw else 0

        val dndModeRaw = obj.optString("autoDndMode", UserPreferences.DND_MODE_VIBRATE)
        val safeDndMode = if (dndModeRaw == UserPreferences.DND_MODE_SILENT) {
            UserPreferences.DND_MODE_SILENT
        } else {
            UserPreferences.DND_MODE_VIBRATE
        }

        UserPreferences(
            academicYear = AcademicYear.fromCode(obj.optString("academicYear", AcademicYear.FIRST.code)),
            academicSession = safeSession,
            showPracticalSeparately = obj.optBoolean("showPracticalSeparately", true),
            showTeacherAndRoom = obj.optBoolean("showTeacherAndRoom", true),
            importantNoticesOnly = obj.optBoolean("importantNoticesOnly", false),
            autoSyncEnabled = obj.optBoolean("autoSyncEnabled", true),
            syncIntervalHours = safeInterval,
            compactWidgetMode = obj.optBoolean("compactWidgetMode", false),
            widgetTheme = WidgetThemeMode.fromCode(obj.optString("widgetTheme", WidgetThemeMode.LAVENDER_PAPER.code)),
            widgetOpacity = obj.optDouble("widgetOpacity", 0.96).toFloat().coerceIn(0.40f, 1.0f),
            liveClassNotificationEnabled = obj.optBoolean("liveClassNotificationEnabled", false),
            autoExamModeEnabled = obj.optBoolean("autoExamModeEnabled", true),
            widgetThemeOverrides = overridesMap,
            appIconStyleCode = AppIconStyle.fromCode(obj.optString("appIconStyleCode", "default")).code,
            notifyUrgentNotices = obj.optBoolean("notifyUrgentNotices", true),
            notifyGeneralNotices = obj.optBoolean("notifyGeneralNotices", true),
            notifyExamUpdates = obj.optBoolean("notifyExamUpdates", true),
            notifyBloodRequests = obj.optBoolean("notifyBloodRequests", true),
            classReminderMinutes = safeClassRem,
            examReminder3hEnabled = obj.optBoolean("examReminder3hEnabled", false),
            examReminder1dEnabled = obj.optBoolean("examReminder1dEnabled", false),
            autoDndEnabled = obj.optBoolean("autoDndEnabled", false),
            autoDndMode = safeDndMode
        )
    }

    suspend fun writeBackupToUri(context: Context, uri: Uri, prefs: UserPreferences): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val json = exportToJson(prefs)
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(json.toByteArray(Charsets.UTF_8))
                } ?: throw IllegalStateException("ফাইলে লেখা যায়নি")
            }
        }

    suspend fun readBackupFromUri(context: Context, uri: Uri): Result<UserPreferences> =
        withContext(Dispatchers.IO) {
            runCatching {
                val text = context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.bufferedReader(Charsets.UTF_8).readText()
                } ?: throw IllegalStateException("ফাইল পড়া যায়নি")
                importFromJson(text).getOrThrow()
            }
        }
}
