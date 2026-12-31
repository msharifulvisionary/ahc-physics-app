package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.local.parseChaptersJson
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.ExamSubjectItem
import com.example.domain.model.SyllabusChapter
import com.example.ui.components.stripMarkdownMarks
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

enum class ExamSubjectStatus {
    COMPLETED,
    ONGOING,
    UPCOMING
}

object ExamExportUtils {

    private val bstZone: ZoneId = ZoneId.of("Asia/Dhaka")
    private val icsDateTimeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'", Locale.US).withZone(ZoneOffset.UTC)
    private val shortMonthFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMM", Locale.US)

    /**
     * Converts BST (UTC+6) `examDate` ("YYYY-MM-DD") + `timeRaw` ("1:30 PM" / "13:30")
     * into an exact UTC [Instant] matching website `parseDateTime` logic.
     */
    fun parseBstExamInstant(examDate: String, timeRaw: String, defaultHour: Int = 9): Instant? {
        val dateStr = examDate.trim().take(10)
        if (dateStr.isEmpty()) return null
        val date = runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: return null
        val time = AcademicScheduleLogic.parseLocalTime(timeRaw) ?: LocalTime.of(defaultHour, 0)
        return LocalDateTime.of(date, time).atZone(bstZone).toInstant()
    }

    fun resolveSubjectStatus(
        subject: ExamSubjectItem,
        now: Instant = Instant.now()
    ): ExamSubjectStatus {
        val start = parseBstExamInstant(subject.examDate, subject.startTime, defaultHour = 9)
            ?: return ExamSubjectStatus.UPCOMING
        val end = parseBstExamInstant(subject.examDate, subject.endTime, defaultHour = 13)
            ?: start.plusSeconds((subject.durationMinutes.takeIf { it > 0 } ?: 240) * 60L)
        return when {
            now.isAfter(end) -> ExamSubjectStatus.COMPLETED
            !now.isBefore(start) && !now.isAfter(end) -> ExamSubjectStatus.ONGOING
            else -> ExamSubjectStatus.UPCOMING
        }
    }

    fun isEntireExamCompleted(
        subjects: List<ExamSubjectItem>,
        now: Instant = Instant.now()
    ): Boolean {
        if (subjects.isEmpty()) return false
        return subjects.all { resolveSubjectStatus(it, now) == ExamSubjectStatus.COMPLETED }
    }

    fun formatDateBox(examDate: String): Pair<String, String> {
        val date = runCatching { LocalDate.parse(examDate.trim().take(10)) }.getOrNull()
            ?: return "--" to ""
        val day = date.dayOfMonth.toString().padStart(2, '0')
        val month = date.format(shortMonthFormatter).uppercase(Locale.US)
        return day to month
    }

    fun formatDayGapLabel(previousDateStr: String?, currentDateStr: String): String? {
        val prev = previousDateStr?.trim()?.take(10)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            ?: return null
        val curr = runCatching { LocalDate.parse(currentDateStr.trim().take(10)) }.getOrNull()
            ?: return null
        val diffDays = ChronoUnit.DAYS.between(prev, curr)
        return when {
            diffDays <= 0L -> "একই দিনে"
            diffDays == 1L -> "কোনো ছুটি নেই"
            else -> "${AcademicScheduleLogic.toBengaliDigits((diffDays - 1L).toString())} দিন ছুটি"
        }
    }

    fun formatDaysRemainingLabel(subject: ExamSubjectItem, now: Instant = Instant.now()): String {
        val status = resolveSubjectStatus(subject, now)
        if (status == ExamSubjectStatus.COMPLETED) return "সম্পন্ন হয়েছে"
        if (status == ExamSubjectStatus.ONGOING) return "চলমান পরীক্ষা"
        val start = parseBstExamInstant(subject.examDate, subject.startTime, defaultHour = 9)
            ?: return "আসন্ন"
        val todayBst = now.atZone(bstZone).toLocalDate()
        val examDayBst = start.atZone(bstZone).toLocalDate()
        val days = ChronoUnit.DAYS.between(todayBst, examDayBst)
        return when {
            days <= 0L -> "আজ পরীক্ষা"
            days == 1L -> "আগামীকাল"
            else -> "${AcademicScheduleLogic.toBengaliDigits(days.toString())} দিন বাকি"
        }
    }

    fun computeLiveExamProgressFraction(
        subject: ExamSubjectItem,
        now: Instant = Instant.now()
    ): Float? {
        val start = parseBstExamInstant(subject.examDate, subject.startTime, defaultHour = 9) ?: return null
        val end = parseBstExamInstant(subject.examDate, subject.endTime, defaultHour = 13)
            ?: start.plusSeconds((subject.durationMinutes.takeIf { it > 0 } ?: 240) * 60L)
        val totalSeconds = java.time.Duration.between(start, end).seconds.toFloat()
        if (totalSeconds <= 0f) return null
        if (now.isBefore(start) || now.isAfter(end)) return null
        val elapsedSeconds = java.time.Duration.between(start, now).seconds.toFloat()
        return (elapsedSeconds / totalSeconds).coerceIn(0.05f, 0.98f)
    }

    fun resolveDistinctExamDates(subjects: List<ExamSubjectItem>): List<String> =
        subjects.mapNotNull { sub ->
            val raw = sub.examDate.trim().take(10)
            runCatching { LocalDate.parse(raw).toString() }.getOrNull()
        }.distinct().sorted()

    fun resolveDefaultExamDateIndex(
        distinctDates: List<String>,
        now: Instant = Instant.now()
    ): Int {
        if (distinctDates.isEmpty()) return 0
        val todayStr = now.atZone(bstZone).toLocalDate().toString()
        val exactOrNext = distinctDates.indexOfFirst { it >= todayStr }
        return if (exactOrNext >= 0) exactOrNext else distinctDates.lastIndex
    }

    /**
     * Parses `exam_subjects.syllabus` supporting BOTH website array format
     * `[{ "chapter": "...", "topics": "a, b, c" }]` (comma-separated string or array)
     * and `{ "Chapter": ["Topic 1"] }`, stripping raw markdown stars cleanly.
     */
    fun parseExamSyllabusChapters(raw: String): List<SyllabusChapter> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed == "null") return emptyList()

        val result = mutableListOf<SyllabusChapter>()
        runCatching {
            if (trimmed.startsWith("[")) {
                val arr = JSONArray(trimmed)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val chapter = stripMarkdownMarks(
                        obj.optString("chapter", "")
                            .ifBlank { obj.optString("title", "অধ্যায় ${i + 1}") }
                    )
                    val rawTopics = obj.opt("topics")
                    val topics = when (rawTopics) {
                        is JSONArray -> buildList {
                            for (j in 0 until rawTopics.length()) {
                                val item = stripMarkdownMarks(rawTopics.optString(j))
                                if (item.isNotBlank()) add(item)
                            }
                        }
                        is String -> rawTopics.split(",")
                            .map { stripMarkdownMarks(it) }
                            .filter { it.isNotBlank() }
                        else -> emptyList()
                    }
                    if (chapter.isNotBlank() || topics.isNotEmpty()) {
                        result += SyllabusChapter(title = chapter, topics = topics)
                    }
                }
            }
        }
        if (result.isNotEmpty()) return result

        // Fallback to shared chapter parser
        return parseChaptersJson(trimmed).map { ch ->
            SyllabusChapter(
                title = stripMarkdownMarks(ch.title),
                topics = ch.topics.flatMap { t ->
                    t.split(",").map { stripMarkdownMarks(it) }.filter { it.isNotBlank() }
                }
            )
        }
    }

    fun buildBulkIcsContent(examTitle: String, subjects: List<ExamSubjectItem>): String {
        val nowStamp = icsDateTimeFormatter.format(Instant.now())
        return buildString {
            append("BEGIN:VCALENDAR\r\n")
            append("VERSION:2.0\r\n")
            append("PRODID:-//AHC Physics//Exam Routine//BN\r\n")
            append("CALSCALE:GREGORIAN\r\n")
            append("METHOD:PUBLISH\r\n")
            subjects.forEach { sub ->
                val start = parseBstExamInstant(sub.examDate, sub.startTime, 9) ?: return@forEach
                val end = parseBstExamInstant(sub.examDate, sub.endTime, 13)
                    ?: start.plusSeconds((sub.durationMinutes.takeIf { it > 0 } ?: 240) * 60L)
                val location = listOfNotNull(
                    sub.roomNo.takeIf { it.isNotBlank() },
                    "পদার্থবিজ্ঞান বিভাগ, সরকারি আজিজুল হক কলেজ, বগুড়া"
                ).joinToString(", ")
                val uid = "exam-${sub.id}-${sub.subjectCode}-${start.toEpochMilli()}@ahc-physics.com"
                append("BEGIN:VEVENT\r\n")
                append("UID:$uid\r\n")
                append("DTSTAMP:$nowStamp\r\n")
                append("DTSTART:${icsDateTimeFormatter.format(start)}\r\n")
                append("DTEND:${icsDateTimeFormatter.format(end)}\r\n")
                append("SUMMARY:${escapeIcsText("$examTitle - ${sub.subjectName} (${sub.subjectCode})")}\r\n")
                append("DESCRIPTION:${escapeIcsText("${sub.subjectType} • পূর্ণমান: ${sub.fullMarks}")}\r\n")
                append("LOCATION:${escapeIcsText(location)}\r\n")
                append("END:VEVENT\r\n")
            }
            append("END:VCALENDAR\r\n")
        }
    }

    private fun escapeIcsText(raw: String): String =
        raw.replace("\\", "\\\\")
            .replace(";", "\\;")
            .replace(",", "\\,")
            .replace("\n", "\\n")

    fun buildSingleGoogleCalendarUrl(examTitle: String, subject: ExamSubjectItem): String {
        val start = parseBstExamInstant(subject.examDate, subject.startTime, 9)
        val end = start?.let {
            parseBstExamInstant(subject.examDate, subject.endTime, 13)
                ?: it.plusSeconds((subject.durationMinutes.takeIf { d -> d > 0 } ?: 240) * 60L)
        }
        val title = Uri.encode("$examTitle - ${subject.subjectName} (${subject.subjectCode})")
        val details = Uri.encode("${subject.subjectType} | পূর্ণমান: ${subject.fullMarks}")
        val location = Uri.encode(
            listOfNotNull(
                subject.roomNo.takeIf { it.isNotBlank() },
                "পদার্থবিজ্ঞান বিভাগ, সরকারি আজিজুল হক কলেজ, বগুড়া"
            ).joinToString(", ")
        )
        return if (start != null && end != null) {
            val dates = "${icsDateTimeFormatter.format(start)}/${icsDateTimeFormatter.format(end)}"
            "https://calendar.google.com/calendar/render?action=TEMPLATE&text=$title&dates=$dates&details=$details&location=$location"
        } else {
            "https://calendar.google.com/calendar/render?action=TEMPLATE&text=$title&details=$details&location=$location"
        }
    }

    fun generateQrBitmap(url: String, sizePx: Int = 720): Bitmap {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
            EncodeHintType.MARGIN to 2,
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )
        val matrix = QRCodeWriter().encode(url.ifBlank { "https://ahcphysics.pro.bd" }, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                bitmap.setPixel(x, y, if (matrix[x, y]) Color.rgb(11, 23, 42) else Color.WHITE)
            }
        }
        // Center brand '+' badge matching QRCodeModal.tsx
        val canvas = Canvas(bitmap)
        val center = sizePx / 2f
        val boxRadius = sizePx * 0.11f
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(
            RectF(center - boxRadius, center - boxRadius, center + boxRadius, center + boxRadius),
            boxRadius * 0.4f,
            boxRadius * 0.4f,
            bgPaint
        )
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(13, 148, 136) }
        val innerR = boxRadius * 0.8f
        canvas.drawRoundRect(
            RectF(center - innerR, center - innerR, center + innerR, center + innerR),
            innerR * 0.35f,
            innerR * 0.35f,
            badgePaint
        )
        val plusPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            strokeWidth = sizePx * 0.018f
            strokeCap = Paint.Cap.ROUND
        }
        val arm = innerR * 0.5f
        canvas.drawLine(center - arm, center, center + arm, center, plusPaint)
        canvas.drawLine(center, center - arm, center, center + arm, plusPaint)
        return bitmap
    }

    fun renderHdExamRoutineBitmap(examTitle: String, subjects: List<ExamSubjectItem>): Bitmap {
        val width = 1240
        val rowHeight = 148
        val headerHeight = 230
        val footerHeight = 72
        val totalHeight = (headerHeight + (subjects.size.coerceAtLeast(1) * rowHeight) + footerHeight).coerceAtLeast(640)
        val bmp = Bitmap.createBitmap(width, totalHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)

        // Header banner
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(11, 34, 68) }
        canvas.drawRect(0f, 0f, width.toFloat(), 170f, headerPaint)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(examTitle.take(46), 44f, 76f, titlePaint)

        val subHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(209, 250, 245)
            textSize = 24f
        }
        canvas.drawText("পদার্থবিজ্ঞান বিভাগ • সরকারি আজিজুল হক কলেজ, বগুড়া", 44f, 124f, subHeaderPaint)

        // Table column header bar
        val colBarPaint = Paint().apply { color = Color.rgb(240, 245, 252) }
        canvas.drawRect(0f, 170f, width.toFloat(), headerHeight.toFloat(), colBarPaint)
        val colTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(11, 34, 68)
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("তারিখ ও বার", 44f, 208f, colTitlePaint)
        canvas.drawText("সময়", 300f, 208f, colTitlePaint)
        canvas.drawText("বিষয় ও কোড", 560f, 208f, colTitlePaint)
        canvas.drawText("হল / পূর্ণমান", 990f, 208f, colTitlePaint)

        val dividerPaint = Paint().apply {
            color = Color.rgb(196, 212, 232)
            strokeWidth = 2f
        }
        val rowTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(11, 23, 42)
            textSize = 22f
        }
        val boldRowPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(11, 23, 42)
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(62, 82, 109)
            textSize = 20f
        }

        subjects.forEachIndexed { idx, sub ->
            val topY = headerHeight + idx * rowHeight
            if (idx % 2 == 1) {
                val altPaint = Paint().apply { color = Color.rgb(248, 250, 252) }
                canvas.drawRect(0f, topY.toFloat(), width.toFloat(), (topY + rowHeight).toFloat(), altPaint)
            }
            val dateText = AcademicScheduleLogic.formatBengaliDate(sub.examDate)
            canvas.drawText(dateText, 44f, topY + 52f, boldRowPaint)
            canvas.drawText(sub.examDay, 44f, topY + 88f, mutedPaint)

            val timeRange = listOfNotNull(
                sub.startTime.takeIf { it.isNotBlank() },
                sub.endTime.takeIf { it.isNotBlank() }
            ).joinToString(" - ")
            canvas.drawText(timeRange.ifBlank { "নির্ধারিত" }, 300f, topY + 52f, rowTextPaint)
            if (sub.durationMinutes > 0) {
                val hours = AcademicScheduleLogic.toBengaliDigits((sub.durationMinutes / 60).toString())
                canvas.drawText("($hours ঘণ্টা)", 300f, topY + 88f, mutedPaint)
            }

            drawWrappedText(canvas, sub.subjectName, 560f, topY + 26f, 405, boldRowPaint, 2)
            val metaLine = "${sub.subjectCode} • ${sub.subjectType.ifBlank { "Major" }}"
            canvas.drawText(metaLine, 560f, topY + 114f, mutedPaint)

            canvas.drawText(sub.roomNo.ifBlank { "নির্ধারিত নয়" }, 990f, topY + 52f, rowTextPaint)
            if (sub.fullMarks.isNotBlank()) {
                canvas.drawText("পূর্ণমান: ${sub.fullMarks}", 990f, topY + 88f, mutedPaint)
            }
            canvas.drawLine(32f, (topY + rowHeight).toFloat(), (width - 32).toFloat(), (topY + rowHeight).toFloat(), dividerPaint)
        }

        canvas.drawText("ahcphysics.pro.bd • AHC Physics App", 44f, (totalHeight - 26).toFloat(), mutedPaint)
        return bmp
    }

    fun renderHdExamSyllabusBitmap(examTitle: String, subjects: List<ExamSubjectItem>): Bitmap {
        val width = 1240
        val cardGap = 24
        val headerHeight = 160
        val approxHeight = (headerHeight + subjects.size * 260 + 90).coerceIn(720, 4200)
        val bmp = Bitmap.createBitmap(width, approxHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(240, 245, 252))

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(15, 118, 110) }
        canvas.drawRect(0f, 0f, width.toFloat(), headerHeight.toFloat(), headerPaint)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("$examTitle — সিলেবাস", 40f, 70f, titlePaint)
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(209, 250, 245)
            textSize = 22f
        }
        canvas.drawText("পদার্থবিজ্ঞান বিভাগ • সরকারি আজিজুল হক কলেজ, বগুড়া", 40f, 116f, subPaint)

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(11, 34, 68)
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(62, 82, 109)
            textSize = 20f
        }

        var cursorY = headerHeight + 24f
        for (sub in subjects) {
            if (cursorY > approxHeight - 160f) break
            val chapters = parseExamSyllabusChapters(sub.syllabusJson)
            val blockHeight = (120f + chapters.size.coerceAtMost(4) * 44f).coerceAtMost(240f)
            canvas.drawRoundRect(
                RectF(36f, cursorY, (width - 36).toFloat(), cursorY + blockHeight),
                20f,
                20f,
                cardPaint
            )
            canvas.drawText("${sub.subjectCode} • ${sub.subjectName}".take(56), 60f, cursorY + 46f, namePaint)
            if (chapters.isEmpty()) {
                canvas.drawText("পূর্ণাঙ্গ পাঠ্যসূচি ও মানবণ্টন অনুযায়ী", 60f, cursorY + 90f, bodyPaint)
            } else {
                chapters.take(4).forEachIndexed { idx, ch ->
                    val summary = if (ch.topics.isNotEmpty()) {
                        "${ch.title}: ${ch.topics.joinToString(", ")}"
                    } else {
                        ch.title
                    }
                    canvas.drawText("• ${summary.take(88)}", 60f, cursorY + 90f + idx * 34f, bodyPaint)
                }
            }
            cursorY += blockHeight + cardGap
        }
        return bmp
    }

    fun renderExamDiagramBitmap(examTitle: String, subjects: List<ExamSubjectItem>): Bitmap {
        val width = 1240
        val rowHeight = 140
        val headerHeight = 170
        val height = (headerHeight + subjects.size.coerceAtLeast(1) * rowHeight + 80).coerceIn(600, 3600)
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(248, 250, 252))

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(190, 24, 93) }
        canvas.drawRect(0f, 0f, width.toFloat(), headerHeight.toFloat(), headerPaint)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("$examTitle — রুটিন ডায়াগ্রাম", 40f, 74f, titlePaint)
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(252, 231, 243)
            textSize = 22f
        }
        canvas.drawText("মোট বিষয়: ${AcademicScheduleLogic.toBengaliDigits(subjects.size.toString())}টি", 40f, 122f, subPaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(236, 72, 153)
            strokeWidth = 6f
        }
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(190, 24, 93) }
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(11, 23, 42)
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(62, 82, 109)
            textSize = 20f
        }

        val lineX = 90f
        if (subjects.size > 1) {
            canvas.drawLine(
                lineX,
                headerHeight + 70f,
                lineX,
                headerHeight + (subjects.size - 1) * rowHeight + 70f,
                linePaint
            )
        }

        subjects.forEachIndexed { idx, sub ->
            val topY = headerHeight + 22f + idx * rowHeight
            canvas.drawCircle(lineX, topY + 46f, 14f, dotPaint)
            canvas.drawRoundRect(
                RectF(132f, topY, (width - 40).toFloat(), topY + 112f),
                18f,
                18f,
                cardPaint
            )
            val gap = formatDayGapLabel(subjects.getOrNull(idx - 1)?.examDate, sub.examDate)
            val dateLine = buildString {
                append(AcademicScheduleLogic.formatBengaliDate(sub.examDate))
                if (sub.examDay.isNotBlank()) append(" (${sub.examDay})")
                if (!gap.isNullOrBlank()) append("  •  $gap")
            }
            canvas.drawText(dateLine, 160f, topY + 38f, metaPaint)
            canvas.drawText("${sub.subjectCode} — ${sub.subjectName}".take(62), 160f, topY + 78f, namePaint)
        }
        return bmp
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Int,
        paint: TextPaint,
        maxLines: Int
    ) {
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, maxWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setMaxLines(maxLines)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    fun saveBitmapPngToDownloads(context: Context, bitmap: Bitmap, fileBaseName: String) {
        val safeName = "${sanitizeFileName(fileBaseName)}.png"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, safeName)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/AHCPhysics")
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                runCatching {
                    resolver.openOutputStream(uri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    Toast.makeText(context, "$safeName ডাউনলোড ফোল্ডারে সেভ হয়েছে", Toast.LENGTH_LONG).show()
                    return
                }
            }
        }
        // Fallback: share PNG via FileProvider
        shareBitmapPng(context, bitmap, fileBaseName, "Save or Share PNG")
    }

    fun shareBitmapPng(
        context: Context,
        bitmap: Bitmap,
        fileBaseName: String,
        chooserTitle: String = "Share Image"
    ) {
        runCatching {
            val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(exportsDir, "${sanitizeFileName(fileBaseName)}.png")
            FileOutputStream(outFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }.onFailure {
            Toast.makeText(context, "ইমেজ শেয়ার করা যায়নি", Toast.LENGTH_SHORT).show()
        }
    }

    fun exportIcsCalendar(context: Context, examTitle: String, subjects: List<ExamSubjectItem>) {
        val ics = buildBulkIcsContent(examTitle, subjects)
        val safeName = "${sanitizeFileName(examTitle)}_routine.ics"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, safeName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "text/calendar")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/AHCPhysics")
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { it.write(ics.toByteArray(Charsets.UTF_8)) }
                }
            }
        }
        runCatching {
            val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportsDir, safeName)
            file.writeText(ics, Charsets.UTF_8)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "text/calendar")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(viewIntent, "ক্যালেন্ডারে যোগ করুন (.ics)").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }.onFailure {
            Toast.makeText(context, "$safeName ডাউনলোড হয়েছে", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sanitizeFileName(raw: String): String =
        raw.replace(Regex("[^\\p{L}\\p{N}._-]"), "_")
            .trim('_')
            .take(48)
            .ifBlank { "ahc_physics" }
}
