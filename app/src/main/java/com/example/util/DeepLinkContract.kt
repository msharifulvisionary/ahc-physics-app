package com.example.util

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicScheduleLogic

object DeepLinkContract {
    const val EXTRA_ROUTE = "ahc_deep_link_route"

    // 5-tab navigation + floating More destinations
    const val ROUTE_DASHBOARD = "dashboard"
    const val ROUTE_ROUTINE = "routine"
    const val ROUTE_NOTICES = "notices"
    const val ROUTE_SETTINGS = "settings"

    // 7 More modules
    const val ROUTE_EXAM = "exam"
    const val ROUTE_UPDATES = "updates"
    const val ROUTE_MATERIALS = "materials"
    const val ROUTE_SYLLABUS = "syllabus"
    const val ROUTE_SUBJECT_INDEX = "subject_index"
    const val ROUTE_BOOKS = "books"
    const val ROUTE_PDF_BOOKS = "pdf_books"

    // Compatibility route for Home Screen widgets
    const val ROUTE_STUDY = ROUTE_EXAM

    // Detail & Viewer routes
    const val ROUTE_NOTICE_DETAIL_PREFIX = "notice/"
    const val ROUTE_NEWS_DETAIL_PREFIX = "news/"
    const val ROUTE_PDF_VIEWER_BASE = "pdf_viewer"
    const val ROUTE_PDF_VIEWER_PATTERN = "pdf_viewer?url={url}&title={title}"
    const val ROUTE_ATTACHMENT_VIEWER_BASE = "attachment_viewer"
    const val ROUTE_ATTACHMENT_VIEWER_PATTERN = "attachment_viewer?url={url}&title={title}"

    val moreChildRoutes: Set<String> = setOf(
        ROUTE_EXAM,
        ROUTE_UPDATES,
        ROUTE_MATERIALS,
        ROUTE_SYLLABUS,
        ROUTE_SUBJECT_INDEX,
        ROUTE_BOOKS,
        ROUTE_PDF_BOOKS
    )

    fun noticeDetailRoute(noticeId: String): String =
        "$ROUTE_NOTICE_DETAIL_PREFIX${Uri.encode(noticeId)}"

    fun newsDetailRoute(newsId: String): String =
        "$ROUTE_NEWS_DETAIL_PREFIX${Uri.encode(newsId)}"

    fun pdfViewerRoute(url: String, title: String): String =
        "$ROUTE_PDF_VIEWER_BASE?url=${Uri.encode(url)}&title=${Uri.encode(title)}"

    fun attachmentViewerRoute(url: String, title: String): String =
        "$ROUTE_ATTACHMENT_VIEWER_BASE?url=${Uri.encode(url)}&title=${Uri.encode(title)}"
}

object ExternalLinks {

    private val driveFileIdRegex = Regex("""drive\.google\.com/(?:file/d/|open\?id=|uc\?(?:[^&]+&)*id=)([a-zA-Z0-9_-]+)""")

    fun extractGoogleDriveId(rawUrl: String?): String? {
        val safe = AcademicScheduleLogic.safeHttpsUrlOrNull(rawUrl) ?: return null
        return driveFileIdRegex.find(safe)?.groupValues?.getOrNull(1)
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
        return if (driveId != null) {
            "https://drive.google.com/file/d/$driveId/preview"
        } else {
            safe
        }
    }

    fun resolveMediaUrl(rawUrl: String?): String? {
        val trimmed = rawUrl?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        val fullUrl = when {
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.startsWith("http://", ignoreCase = true) ->
                "https://${trimmed.substringAfter("://")}"
            trimmed.startsWith("//") -> "https:$trimmed"
            trimmed.startsWith("/") -> "${AppEndpoints.WEBSITE_BASE_URL}$trimmed"
            else -> "${AppEndpoints.WEBSITE_BASE_URL}/$trimmed"
        }
        return normalizeDirectDownloadUrl(fullUrl)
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
            u.contains("type=image")
    }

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
     * Initiates a secure HTTPS APK download using Android DownloadManager with a visible
     * system notification so the user can manually tap to install. Never auto-installs.
     */
    fun downloadApkUserInitiated(context: Context, rawUrl: String, versionName: String) {
        val safeUrl = AcademicScheduleLogic.safeHttpsUrlOrNull(rawUrl)
        if (safeUrl == null) {
            Toast.makeText(context, "Invalid download URL", Toast.LENGTH_SHORT).show()
            return
        }
        val safeVersion = versionName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val fileName = "ahc-physics-$safeVersion.apk"

        runCatching {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val request = DownloadManager.Request(Uri.parse(safeUrl))
                .setTitle("AHC Physics $versionName")
                .setDescription("Downloading app update")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setMimeType("application/vnd.android.package-archive")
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
            Toast.makeText(
                context,
                "Downloading $fileName",
                Toast.LENGTH_SHORT
            ).show()
        }.onFailure {
            openHttpsUrl(context, safeUrl)
        }
    }
}
