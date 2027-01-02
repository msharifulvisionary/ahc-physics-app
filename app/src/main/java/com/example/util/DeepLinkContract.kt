package com.example.util

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.CalendarContract
import android.widget.Toast
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.ExamSubjectItem

object DeepLinkContract {
    const val EXTRA_ROUTE = "ahc_deep_link_route"

    const val EXTRA_WIDGET_ACTION = "ahc_widget_action"
    const val WIDGET_ACTION_DOWNLOAD = "download"
    const val WIDGET_ACTION_SHARE = "share"
    const val WIDGET_ACTION_CALENDAR = "calendar"
    const val EXTRA_ACTION_URL = "ahc_widget_action_url"
    const val EXTRA_ACTION_TITLE = "ahc_widget_action_title"
    const val EXTRA_ACTION_BODY = "ahc_widget_action_body"
    const val EXTRA_ACTION_DATE = "ahc_widget_action_date"
    const val EXTRA_ACTION_START_TIME = "ahc_widget_action_start_time"
    const val EXTRA_ACTION_END_TIME = "ahc_widget_action_end_time"
    const val EXTRA_ACTION_DURATION_MIN = "ahc_widget_action_duration_min"
    const val EXTRA_ACTION_LOCATION = "ahc_widget_action_location"

    // 5-tab navigation + floating More destinations
    const val ROUTE_DASHBOARD = "dashboard"
    const val ROUTE_ROUTINE = "routine"
    const val ROUTE_NOTICES = "notices"
    const val ROUTE_SETTINGS = "settings"

    // 9 More modules
    const val ROUTE_EXAM = "exam"
    const val ROUTE_UPDATES = "updates"
    const val ROUTE_MATERIALS = "materials"
    const val ROUTE_SYLLABUS = "syllabus"
    const val ROUTE_SUBJECT_INDEX = "subject_index"
    const val ROUTE_BOOKS = "books"
    const val ROUTE_PDF_BOOKS = "pdf_books"
    const val ROUTE_TEACHERS = "teachers"
    const val ROUTE_STAFF = "staff"
    const val ROUTE_PRACTICAL_INFO = "practical_info"
    const val ROUTE_QUESTION_PAPERS = "question_papers"
    const val ROUTE_BLOOD_SEARCH = "blood_search"
    const val ROUTE_SEARCH = "search"
    const val ROUTE_OFFLINE_DOWNLOADS = "offline_downloads"
    const val ROUTE_STUDENT_PORTAL = "student_portal"

    // Compatibility route for Home Screen widgets
    const val ROUTE_STUDY = ROUTE_EXAM

    // Detail & Viewer routes
    const val ROUTE_NOTICE_DETAIL_PREFIX = "notice/"
    const val ROUTE_NEWS_DETAIL_PREFIX = "news/"
    const val ROUTE_PDF_VIEWER_BASE = "pdf_viewer"
    const val ROUTE_PDF_VIEWER_PATTERN = "pdf_viewer?url={url}&title={title}"
    const val ROUTE_ATTACHMENT_VIEWER_BASE = "attachment_viewer"
    const val ROUTE_ATTACHMENT_VIEWER_PATTERN = "attachment_viewer?url={url}&title={title}&video={video}"

    val moreChildRoutes: Set<String> = setOf(
        ROUTE_SETTINGS,
        ROUTE_EXAM,
        ROUTE_UPDATES,
        ROUTE_MATERIALS,
        ROUTE_SYLLABUS,
        ROUTE_SUBJECT_INDEX,
        ROUTE_BOOKS,
        ROUTE_PDF_BOOKS,
        ROUTE_TEACHERS,
        ROUTE_STAFF,
        ROUTE_PRACTICAL_INFO,
        ROUTE_QUESTION_PAPERS,
        ROUTE_BLOOD_SEARCH,
        ROUTE_SEARCH,
        ROUTE_OFFLINE_DOWNLOADS
    )

    fun noticeDetailRoute(noticeId: String): String =
        "$ROUTE_NOTICE_DETAIL_PREFIX${Uri.encode(noticeId)}"

    fun newsDetailRoute(newsId: String): String =
        "$ROUTE_NEWS_DETAIL_PREFIX${Uri.encode(newsId)}"

    fun pdfViewerRoute(url: String, title: String): String =
        "$ROUTE_PDF_VIEWER_BASE?url=${Uri.encode(url)}&title=${Uri.encode(title)}"

    fun attachmentViewerRoute(url: String, title: String, isVideoHint: Boolean = false): String =
        "$ROUTE_ATTACHMENT_VIEWER_BASE?url=${Uri.encode(url)}&title=${Uri.encode(title)}&video=$isVideoHint"
}

sealed class VideoTarget {
    data class YouTube(val videoId: String, val embedUrl: String, val watchUrl: String) : VideoTarget()
    data class GoogleDrive(val fileId: String, val previewUrl: String) : VideoTarget()
    data class DirectStream(val streamUrl: String) : VideoTarget()
    data class WebPage(val pageUrl: String) : VideoTarget()
}

object ExternalLinks {

    private val driveFileIdRegex = Regex("""drive\.google\.com/(?:file/d/|open\?id=|uc\?(?:[^&]+&)*id=|thumbnail\?(?:[^&]+&)*id=)([a-zA-Z0-9_-]+)""")
    private val youtubeWatchRegex = Regex("""(?:youtube\.com/(?:watch\?(?:.*&)?v=|embed/|shorts/|live/)|youtu\.be/)([a-zA-Z0-9_-]{11})""")

    fun extractGoogleDriveId(rawUrl: String?): String? {
        val safe = AcademicScheduleLogic.safeHttpsUrlOrNull(rawUrl) ?: return null
        return driveFileIdRegex.find(safe)?.groupValues?.getOrNull(1)
    }

    fun extractYouTubeVideoId(rawUrl: String?): String? {
        val safe = AcademicScheduleLogic.safeHttpsUrlOrNull(rawUrl) ?: return null
        return youtubeWatchRegex.find(safe)?.groupValues?.getOrNull(1)
    }

    fun resolveVideoTarget(rawUrl: String?, forceVideoHint: Boolean = false): VideoTarget? {
        val safe = AcademicScheduleLogic.safeHttpsUrlOrNull(rawUrl) ?: return null
        val lower = safe.lowercase()
        val path = lower.substringBefore("?")

        val ytId = extractYouTubeVideoId(safe)
        if (ytId != null) {
            return VideoTarget.YouTube(
                videoId = ytId,
                embedUrl = "https://www.youtube-nocookie.com/embed/$ytId?autoplay=1&playsinline=1&rel=0",
                watchUrl = "https://www.youtube.com/watch?v=$ytId"
            )
        }

        val isDirectStream = path.endsWith(".mp4") ||
            path.endsWith(".webm") ||
            path.endsWith(".mov") ||
            path.endsWith(".m4v") ||
            path.endsWith(".m3u8") ||
            path.endsWith(".3gp") ||
            lower.contains("/video/upload/")
        if (isDirectStream) {
            return VideoTarget.DirectStream(safe)
        }

        val driveId = extractGoogleDriveId(safe)
        if (driveId != null && (forceVideoHint || lower.contains("type=video"))) {
            return VideoTarget.GoogleDrive(
                fileId = driveId,
                previewUrl = "https://drive.google.com/file/d/$driveId/preview"
            )
        }

        val isWebVideoHost = lower.contains("facebook.com/watch") ||
            lower.contains("fb.watch/") ||
            lower.contains("/videos/") ||
            lower.contains("/reel/") ||
            lower.contains("vimeo.com/") ||
            lower.contains("dailymotion.com/")
        if (forceVideoHint || isWebVideoHost) {
            return VideoTarget.WebPage(safe)
        }

        return null
    }

    fun normalizeDirectDownloadUrl(rawUrl: String?): String? {
        val safe = AcademicScheduleLogic.safeHttpsUrlOrNull(rawUrl) ?: return null
        val driveId = extractGoogleDriveId(safe)
        return if (driveId != null) {
            "https://drive.google.com/uc?export=download&id=$driveId"
        } else {
            safe
        }
    }

    fun toInAppWebPreviewUrl(rawUrl: String?): String? {
        val safe = AcademicScheduleLogic.safeHttpsUrlOrNull(rawUrl) ?: return null
        val driveId = extractGoogleDriveId(safe)
        if (driveId != null) {
            return "https://drive.google.com/file/d/$driveId/preview"
        }
        if (isPdfUrl(safe)) {
            val encoded = java.net.URLEncoder.encode(safe, Charsets.UTF_8.name())
            return "https://docs.google.com/gview?embedded=true&url=$encoded"
        }
        return safe
    }

    /**
     * Resolves an image/media URL for fast reliable display in Coil.
     * Uses Google Drive's high-resolution thumbnail endpoint to avoid HTML virus-scan interstitials.
     */
    fun resolveMediaUrl(rawUrl: String?): String? {
        val trimmed = rawUrl?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        val lower = trimmed.lowercase()
        if (
            lower.startsWith("data:") ||
            lower.startsWith("blob:") ||
            lower.startsWith("javascript:") ||
            lower.startsWith("file:") ||
            lower.startsWith("content:") ||
            lower.startsWith("mailto:") ||
            lower.startsWith("tel:") ||
            lower.startsWith("about:")
        ) {
            return null
        }
        val fullUrl = when {
            lower.startsWith("https://") -> trimmed
            lower.startsWith("http://") ->
                "https://${trimmed.substringAfter("://")}"
            trimmed.startsWith("//") -> "https:$trimmed"
            trimmed.startsWith("/") -> "${AppEndpoints.WEBSITE_BASE_URL}$trimmed"
            else -> "${AppEndpoints.WEBSITE_BASE_URL}/$trimmed"
        }
        val safe = AcademicScheduleLogic.safeHttpsUrlOrNull(fullUrl) ?: return null
        if (isPdfUrl(safe)) {
            return normalizeDirectDownloadUrl(safe)
        }
        val driveId = extractGoogleDriveId(safe)
        return if (driveId != null) {
            "https://drive.google.com/thumbnail?id=$driveId&sz=w1600"
        } else {
            safe
        }
    }

    fun isPdfUrl(rawUrl: String?): Boolean {
        val u = rawUrl?.trim()?.lowercase().orEmpty()
        if (u.isEmpty()) return false
        return u.substringBefore("?").endsWith(".pdf") ||
            u.contains(".pdf?") ||
            u.contains("type=pdf")
    }

    fun isLikelyImageUrl(rawUrl: String?): Boolean {
        val u = rawUrl?.trim()?.lowercase().orEmpty()
        if (u.isEmpty()) return false
        val path = u.substringBefore("?")
        return path.endsWith(".jpg") ||
            path.endsWith(".jpeg") ||
            path.endsWith(".png") ||
            path.endsWith(".webp") ||
            path.endsWith(".gif") ||
            path.endsWith(".bmp") ||
            path.endsWith(".heic") ||
            path.endsWith(".heif") ||
            path.endsWith(".avif") ||
            u.contains("type=image") ||
            u.contains("drive.google.com/thumbnail?")
    }

    fun isLikelyVideoUrl(rawUrl: String?): Boolean = resolveVideoTarget(rawUrl) != null

    fun shareContent(
        context: Context,
        title: String,
        body: String = "",
        url: String = ""
    ) {
        val shareBody = buildString {
            append(title.trim())
            val cleanedBody = body.trim()
            if (cleanedBody.isNotEmpty() && !cleanedBody.equals(title.trim(), ignoreCase = true)) {
                append("\n\n")
                append(cleanedBody.take(280))
            }
            val safeUrl = AcademicScheduleLogic.safeHttpsUrlOrNull(url)
            if (safeUrl != null) {
                append("\n\n")
                append(safeUrl)
            }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, shareBody)
        }
        val chooser = Intent.createChooser(intent, "Share via").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
    }

    fun openHttpsUrl(context: Context, rawUrl: String?) {
        val safeUrl = AcademicScheduleLogic.safeHttpsUrlOrNull(rawUrl)
        if (safeUrl == null) {
            Toast.makeText(context, "Invalid link", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "No browser app found", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Opens an external web link in the browser, permitting both http:// and https:// schemes
     * (required for official external portals such as http://results.nu.ac.bd/).
     */
    fun openWebUrl(context: Context, rawUrl: String?) {
        val trimmed = rawUrl?.trim().orEmpty()
        val isAllowedScheme = trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
        if (!isAllowedScheme) {
            Toast.makeText(context, "Invalid link", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "No browser app found", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Converts Bengali numerals ('০'..'৯') to ASCII digits ('0'..'9') for tel: dialer intents.
     */
    fun toAsciiDigits(raw: String): String {
        val out = StringBuilder(raw.length)
        for (ch in raw) {
            when (ch) {
                in '০'..'৯' -> out.append('0' + (ch - '০'))
                in '0'..'9' -> out.append(ch)
                '+' -> if (out.isEmpty()) out.append(ch)
            }
        }
        return out.toString()
    }

    fun dialPhoneNumber(context: Context, rawPhone: String) {
        val asciiDigits = toAsciiDigits(rawPhone)
        if (asciiDigits.isBlank()) {
            Toast.makeText(context, "Invalid phone number", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$asciiDigits")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "No dialer app found", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendEmail(context: Context, email: String) {
        val trimmed = email.trim()
        if (trimmed.isBlank() || !trimmed.contains("@")) {
            Toast.makeText(context, "Invalid email address", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$trimmed")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "No email app found", Toast.LENGTH_SHORT).show()
        }
    }


    /**
     * Initiates a secure HTTPS APK download using Android DownloadManager with a visible
     * system notification so the user can manually tap to install. Never auto-installs.
     */
    fun downloadApkUserInitiated(context: Context, rawUrl: String, versionName: String) {
        val safeUrl = AppUpdateDownloadManager.normalizeApkDownloadUrl(rawUrl)
        if (safeUrl == null) {
            Toast.makeText(context, "Invalid download URL", Toast.LENGTH_SHORT).show()
            return
        }
        val fileName = AppUpdateDownloadManager.buildSafeApkFileName(
            versionName,
            (System.currentTimeMillis() % 10000L).toString()
        )

        runCatching {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val request = DownloadManager.Request(Uri.parse(safeUrl))
                .setTitle("AHC Physics $versionName")
                .setDescription("Downloading app update")
                .addRequestHeader("User-Agent", "AHCPhysicsAndroid (Android)")
                .addRequestHeader("Accept", "*/*")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)
            dm.enqueue(request)
            Toast.makeText(
                context,
                "Download started — tap notification when complete to install",
                Toast.LENGTH_LONG
            ).show()
        }.onFailure {
            openHttpsUrl(context, safeUrl)
        }
    }

    /**
     * Downloads a PDF, image, or academic attachment via DownloadManager cleanly over HTTPS.
     */
    fun downloadFileUserInitiated(
        context: Context,
        rawUrl: String?,
        title: String,
        mimeType: String = "*/*",
        defaultExtension: String = ""
    ) {
        val safeUrl = normalizeDirectDownloadUrl(rawUrl)
        if (safeUrl == null) {
            Toast.makeText(context, "Invalid download link", Toast.LENGTH_SHORT).show()
            return
        }

        val urlPathName = safeUrl.substringBefore("?").substringAfterLast("/", "")
        val sanitizedTitle = title
            .replace(Regex("[^\\p{L}\\p{N}._-]"), "_")
            .trim('_')
            .take(40)
            .ifBlank { "ahc_physics_file" }
        val resolvedMime = when {
            mimeType != "*/*" -> mimeType
            isPdfUrl(rawUrl) -> "application/pdf"
            isLikelyImageUrl(rawUrl) -> "image/jpeg"
            else -> "*/*"
        }
        val ext = when {
            urlPathName.contains('.') -> urlPathName.substringAfterLast('.').take(5)
            defaultExtension.isNotBlank() -> defaultExtension.trimStart('.')
            resolvedMime == "application/pdf" -> "pdf"
            resolvedMime.startsWith("image/") -> "jpg"
            else -> "pdf"
        }
        val fileName = "$sanitizedTitle.$ext"

        runCatching {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val request = DownloadManager.Request(Uri.parse(safeUrl))
                .setTitle(title.ifBlank { "AHC Physics Download" })
                .setDescription("Downloading from ahcphysics.pro.bd")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .apply {
                    if (resolvedMime != "*/*") setMimeType(resolvedMime)
                }
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)
            dm.enqueue(request)
            if (resolvedMime == "application/pdf" || isPdfUrl(rawUrl)) {
                val appCtx = context.applicationContext
                val lowerTitle = title.lowercase()
                val category = when {
                    lowerTitle.contains("question") || lowerTitle.contains("প্রশ্ন") -> OfflineDocCategory.QUESTION
                    lowerTitle.contains("note") || lowerTitle.contains("নোট") || lowerTitle.contains("sheet") -> OfflineDocCategory.NOTE
                    else -> OfflineDocCategory.BOOK
                }
                Thread {
                    kotlinx.coroutines.runBlocking {
                        OfflineDownloadRepository.saveFromUrl(appCtx, safeUrl, title, category)
                    }
                }.apply { isDaemon = true; start() }
            }
            Toast.makeText(
                context,
                "Downloading $fileName",
                Toast.LENGTH_SHORT
            ).show()
        }.onFailure {
            openHttpsUrl(context, safeUrl)
        }
    }

    fun addExamToCalendar(
        context: Context,
        title: String,
        dateIso: String,
        startTime: String,
        endTime: String,
        durationMinutes: Int,
        location: String,
        description: String = ""
    ) {
        val startInstant = ExamExportUtils.parseBstExamInstant(dateIso, startTime, 9)
        val endInstant = startInstant?.let {
            ExamExportUtils.parseBstExamInstant(dateIso, endTime, 13)
                ?: it.plusSeconds((durationMinutes.takeIf { d -> d > 0 } ?: 180) * 60L)
        }
        val insertIntent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title)
            if (location.isNotBlank()) {
                putExtra(CalendarContract.Events.EVENT_LOCATION, location)
            }
            if (description.isNotBlank()) {
                putExtra(CalendarContract.Events.DESCRIPTION, description)
            }
            if (startInstant != null) {
                putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startInstant.toEpochMilli())
            }
            if (endInstant != null) {
                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endInstant.toEpochMilli())
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(insertIntent)
        }.onFailure {
            val dummySubject = ExamSubjectItem(
                id = "widget_exam",
                examId = "",
                subjectName = title,
                subjectCode = "",
                subjectType = "",
                examDate = dateIso,
                examDay = "",
                startTime = startTime,
                endTime = endTime,
                durationMinutes = durationMinutes,
                roomNo = location,
                fullMarks = "",
                syllabusJson = "",
                slug = ""
            )
            ExamExportUtils.exportIcsCalendar(context, title, listOf(dummySubject))
        }
    }
}
