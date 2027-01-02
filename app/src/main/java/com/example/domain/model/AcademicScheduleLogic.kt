package com.example.domain.model

import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ClassScheduleHighlight(
    val currentClass: ClassRoutine?,
    val nextClass: ClassRoutine?,
    val orderedToday: List<ClassRoutine>
)

data class ExamCountdown(
    val exam: ExamInfo,
    val daysRemaining: Long,
    val hoursRemaining: Long,
    val minutesRemaining: Long,
    val isPast: Boolean,
    val formattedDate: String
)

object AcademicScheduleLogic {

    /**
     * Canonical Bangladesh Standard Time (Asia/Dhaka, UTC+6) zone used across
     * all routine, exam, holiday, calendar, and home-screen widget logic.
     */
    val BST_ZONE: ZoneId = ZoneId.of("Asia/Dhaka")

    fun todayBst(now: Instant = Instant.now()): LocalDate =
        now.atZone(BST_ZONE).toLocalDate()

    fun nowTimeBst(now: Instant = Instant.now()): LocalTime =
        now.atZone(BST_ZONE).toLocalTime()

    private val timeFormatters = listOf(
        DateTimeFormatter.ofPattern("HH:mm"),
        DateTimeFormatter.ofPattern("HH:mm:ss"),
        DateTimeFormatter.ofPattern("h:mm a", Locale.US)
    )

    private val displayTimeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.US)
    private val displayDateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US)
    private val syncTimeFormatter = DateTimeFormatter.ofPattern("dd MMM, h:mm a", Locale.US)

    /**
     * Converts standard Arabic digits to Bengali numerals for bilingual labels.
     */
    fun toBengaliDigits(input: String): String {
        val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        return buildString(input.length) {
            for (ch in input) {
                if (ch in '0'..'9') append(bnDigits[ch - '0']) else append(ch)
            }
        }
    }

    /**
     * Academic days ordered Saturday -> Friday (Bangladesh academic week convention).
     */
    val academicWeekOrder: List<DayOfWeek> = listOf(
        DayOfWeek.SUNDAY,
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.SATURDAY,
        DayOfWeek.FRIDAY
    )

    fun dayShortEn(day: DayOfWeek): String = when (day) {
        DayOfWeek.SATURDAY -> "Sat"
        DayOfWeek.SUNDAY -> "Sun"
        DayOfWeek.MONDAY -> "Mon"
        DayOfWeek.TUESDAY -> "Tue"
        DayOfWeek.WEDNESDAY -> "Wed"
        DayOfWeek.THURSDAY -> "Thu"
        DayOfWeek.FRIDAY -> "Fri"
    }

    fun dayShortBn(day: DayOfWeek): String = when (day) {
        DayOfWeek.SATURDAY -> "শনি"
        DayOfWeek.SUNDAY -> "রবি"
        DayOfWeek.MONDAY -> "সোম"
        DayOfWeek.TUESDAY -> "মঙ্গল"
        DayOfWeek.WEDNESDAY -> "বুধ"
        DayOfWeek.THURSDAY -> "বৃহঃ"
        DayOfWeek.FRIDAY -> "শুক্র"
    }

    fun dayFullBilingual(day: DayOfWeek): String = when (day) {
        DayOfWeek.SATURDAY -> "Saturday • শনিবার"
        DayOfWeek.SUNDAY -> "Sunday • রবিবার"
        DayOfWeek.MONDAY -> "Monday • সোমবার"
        DayOfWeek.TUESDAY -> "Tuesday • মঙ্গলবার"
        DayOfWeek.WEDNESDAY -> "Wednesday • বুধবার"
        DayOfWeek.THURSDAY -> "Thursday • বৃহস্পতিবার"
        DayOfWeek.FRIDAY -> "Friday • শুক্রবার"
    }

    fun dayOnlyBn(day: DayOfWeek): String = when (day) {
        DayOfWeek.SATURDAY -> "শনিবার"
        DayOfWeek.SUNDAY -> "রবিবার"
        DayOfWeek.MONDAY -> "সোমবার"
        DayOfWeek.TUESDAY -> "মঙ্গলবার"
        DayOfWeek.WEDNESDAY -> "বুধবার"
        DayOfWeek.THURSDAY -> "বৃহস্পতিবার"
        DayOfWeek.FRIDAY -> "শুক্রবার"
    }

    fun nextDateForDay(day: DayOfWeek, today: LocalDate = todayBst()): LocalDate {
        val diff = (day.value - today.dayOfWeek.value + 7) % 7
        return today.plusDays(diff.toLong())
    }

    fun bengaliMonthName(monthValue: Int): String = when (monthValue) {
        1 -> "জানুয়ারি"
        2 -> "ফেব্রুয়ারি"
        3 -> "মার্চ"
        4 -> "এপ্রিল"
        5 -> "মে"
        6 -> "জুন"
        7 -> "জুলাই"
        8 -> "আগস্ট"
        9 -> "সেপ্টেম্বর"
        10 -> "অক্টোবর"
        11 -> "নভেম্বর"
        12 -> "ডিসেম্বর"
        else -> ""
    }

    fun formatBengaliFullDate(date: LocalDate): String {
        val dayStr = toBengaliDigits(date.dayOfMonth.toString())
        val monthStr = bengaliMonthName(date.monthValue)
        val yearStr = toBengaliDigits(date.year.toString())
        return "$dayStr $monthStr, $yearStr"
    }

    fun parseLocalTime(raw: String): LocalTime? {
        val trimmed = raw.trim().uppercase(Locale.US).replace(Regex("\\s+"), " ")
        if (trimmed.isEmpty()) return null
        for (formatter in timeFormatters) {
            runCatching { return LocalTime.parse(trimmed, formatter) }
        }
        return null
    }

    /**
     * Combines Supabase exam_date ("YYYY-MM-DD") and optional start_time
     * ("10:00 AM" / "10:00") into a UTC ISO-8601 instant using BST (Asia/Dhaka, UTC+6).
     */
    fun combineBstDateTimeToIso(examDate: String?, startTime: String?): String {
        val dateStr = examDate?.trim().orEmpty()
        if (dateStr.isEmpty()) return ""
        val parsedDate = runCatching { LocalDate.parse(dateStr.take(10)) }.getOrNull() ?: return dateStr
        val parsedTime = startTime?.let { parseLocalTime(it) } ?: LocalTime.of(9, 0)
        return LocalDateTime.of(parsedDate, parsedTime)
            .atZone(BST_ZONE)
            .toInstant()
            .toString()
    }

    fun formatTimeRange(startRaw: String, endRaw: String): String {
        val start = parseLocalTime(startRaw)?.format(displayTimeFormatter) ?: startRaw
        val end = parseLocalTime(endRaw)?.format(displayTimeFormatter) ?: endRaw
        return "$start – $end"
    }

    fun formatShortTime(raw: String): String =
        parseLocalTime(raw)?.format(displayTimeFormatter) ?: raw

    fun resolveTodayHighlight(
        routinesForDay: List<ClassRoutine>,
        now: LocalTime = nowTimeBst()
    ): ClassScheduleHighlight {
        val sorted = routinesForDay.sortedWith(
            compareBy<ClassRoutine>(
                { parseLocalTime(it.startTime) ?: LocalTime.MAX },
                { it.sortOrder },
                { it.id }
            )
        )
        var current: ClassRoutine? = null
        var next: ClassRoutine? = null

        for (item in sorted) {
            val start = parseLocalTime(item.startTime) ?: continue
            val end = parseLocalTime(item.endTime) ?: start.plusMinutes(50)
            if (!now.isBefore(start) && now.isBefore(end)) {
                current = item
            } else if (now.isBefore(start) && next == null) {
                next = item
            }
        }
        return ClassScheduleHighlight(currentClass = current, nextClass = next, orderedToday = sorted)
    }

    fun parseInstant(iso: String): Instant? {
        val trimmed = iso.trim()
        if (trimmed.isEmpty()) return null
        runCatching { return Instant.parse(trimmed) }
        runCatching { return OffsetDateTime.parse(trimmed).toInstant() }
        runCatching {
            return LocalDateTime.parse(trimmed).atZone(BST_ZONE).toInstant()
        }
        runCatching {
            return LocalDate.parse(trimmed).atStartOfDay(BST_ZONE).toInstant()
        }
        return null
    }

    fun formatDisplayDate(iso: String): String {
        val instant = parseInstant(iso) ?: return iso.take(10)
        return instant.atZone(BST_ZONE).toLocalDate().format(displayDateFormatter)
    }

    fun formatBengaliDate(iso: String): String {
        val instant = parseInstant(iso)
        val date = instant?.atZone(BST_ZONE)?.toLocalDate()
            ?: runCatching { LocalDate.parse(iso.trim().take(10)) }.getOrNull()
            ?: return toBengaliDigits(iso.take(10))
        return formatBengaliFullDate(date)
    }

    fun formatSyncTimestamp(epochMs: Long): String {
        if (epochMs <= 0L) return "Not synced yet • এখনো সিঙ্ক হয়নি"
        return Instant.ofEpochMilli(epochMs)
            .atZone(BST_ZONE)
            .format(syncTimeFormatter)
    }

    fun computeExamCountdown(
        exam: ExamInfo,
        now: Instant = Instant.now()
    ): ExamCountdown {
        val target = parseInstant(exam.examDateIso)
        if (target == null) {
            return ExamCountdown(
                exam = exam,
                daysRemaining = 0,
                hoursRemaining = 0,
                minutesRemaining = 0,
                isPast = false,
                formattedDate = exam.examDateIso.ifBlank { "TBA" }
            )
        }
        val duration = Duration.between(now, target)
        val isPast = duration.isNegative
        val absDuration = if (isPast) duration.negated() else duration
        val days = absDuration.toDays()
        val hours = absDuration.toHours() % 24
        val minutes = absDuration.toMinutes() % 60
        return ExamCountdown(
            exam = exam,
            daysRemaining = days,
            hoursRemaining = hours,
            minutesRemaining = minutes,
            isPast = isPast,
            formattedDate = target.atZone(BST_ZONE).toLocalDate().format(displayDateFormatter)
        )
    }

    fun nextUpcomingExam(
        exams: List<ExamInfo>,
        now: Instant = Instant.now()
    ): ExamCountdown? {
        return exams
            .map { computeExamCountdown(it, now) }
            .filter { !it.isPast }
            .minByOrNull { it.daysRemaining * 24 * 60 + it.hoursRemaining * 60 + it.minutesRemaining }
    }

    /**
     * Strict HTTPS URL validation before opening external links.
     */
    fun safeHttpsUrlOrNull(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        return if (trimmed.startsWith("https://", ignoreCase = true)) trimmed else null
    }

    /**
     * Validates that an APK download URL uses HTTPS and points to ahcphysics.pro.bd
     * or official GitHub release hosts so tampered manifest links cannot redirect downloads.
     */
    fun isTrustedApkDownloadUrl(raw: String?): Boolean {
        val safe = safeHttpsUrlOrNull(raw) ?: return false
        val host = runCatching { java.net.URI(safe).host?.lowercase().orEmpty() }.getOrDefault("")
        if (host.isBlank()) return false
        return host == "ahcphysics.pro.bd" ||
            host.endsWith(".ahcphysics.pro.bd") ||
            host == "github.com" ||
            host.endsWith(".github.com") ||
            host == "githubusercontent.com" ||
            host.endsWith(".githubusercontent.com")
    }

    fun safeTrustedApkUrlOrNull(raw: String?): String? {
        val safe = safeHttpsUrlOrNull(raw) ?: return null
        return if (isTrustedApkDownloadUrl(safe)) safe else null
    }

    fun compareSemanticVersions(v1: String, v2: String): Int {
        fun parseParts(raw: String): List<Int> =
            raw.trim()
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore("-")
                .split(".")
                .mapNotNull { it.trim().toIntOrNull() }
                .ifEmpty { listOf(0) }

        val p1 = parseParts(v1)
        val p2 = parseParts(v2)
        val maxLen = maxOf(p1.size, p2.size)
        for (i in 0 until maxLen) {
            val a = p1.getOrElse(i) { 0 }
            val b = p2.getOrElse(i) { 0 }
            if (a != b) return a.compareTo(b)
        }
        return 0
    }

    fun isNewerAppVersion(
        currentVersionCode: Int,
        currentVersionName: String,
        latestVersionCode: Int,
        latestVersionName: String
    ): Boolean {
        if (latestVersionCode <= 0) return false
        if (latestVersionCode > currentVersionCode) return true
        if (latestVersionCode < currentVersionCode) return false
        if (latestVersionName.isBlank() || currentVersionName.isBlank()) return false
        return compareSemanticVersions(latestVersionName, currentVersionName) > 0
    }

    fun containsBengaliScript(text: String): Boolean =
        text.any { it in '\u0980'..'\u09FF' }

    fun computeLiveClassProgressFraction(
        routine: ClassRoutine,
        now: LocalTime = nowTimeBst()
    ): Float? {
        val start = parseLocalTime(routine.startTime) ?: return null
        val end = parseLocalTime(routine.endTime) ?: start.plusMinutes(45)
        val totalMinutes = Duration.between(start, end).toMinutes().toFloat()
        if (totalMinutes <= 0f) return null
        if (now.isBefore(start) || !now.isBefore(end)) return null
        val elapsedMinutes = Duration.between(start, now).toMinutes().toFloat()
        return (elapsedMinutes / totalMinutes).coerceIn(0.05f, 0.98f)
    }

    /**
     * Exact epoch millis when a class ends on [dateBst] in Asia/Dhaka (BST),
     * falling back to +45 minutes when endTime is missing.
     */
    fun classEndEpochMs(routine: ClassRoutine, dateBst: LocalDate = todayBst()): Long? {
        val start = parseLocalTime(routine.startTime) ?: return null
        val end = parseLocalTime(routine.endTime) ?: start.plusMinutes(45)
        if (!end.isAfter(start)) return null
        return dateBst.atTime(end).atZone(BST_ZONE).toInstant().toEpochMilli()
    }

    /**
     * Exact epoch millis when a class starts on [dateBst] in Asia/Dhaka (BST).
     */
    fun classStartEpochMs(routine: ClassRoutine, dateBst: LocalDate = todayBst()): Long? {
        val start = parseLocalTime(routine.startTime) ?: return null
        return dateBst.atTime(start).atZone(BST_ZONE).toInstant().toEpochMilli()
    }

    /**
     * Formats a duration in milliseconds into crisp Bengali countdown text
     * (e.g., "১২ মিনিট", "১ ঘ. ১৫ মি.", "১ মিনিটের কম").
     */
    fun formatCountdownDurationBn(remainingMs: Long): String {
        if (remainingMs <= 0L) return "০ মিনিট"
        val totalMinutes = ((remainingMs + 59_999L) / 60_000L).coerceAtLeast(1L)
        val hours = totalMinutes / 60L
        val mins = totalMinutes % 60L
        return when {
            hours > 0L && mins > 0L ->
                "${toBengaliDigits(hours.toString())} ঘ. ${toBengaliDigits(mins.toString())} মি."
            hours > 0L ->
                "${toBengaliDigits(hours.toString())} ঘণ্টা"
            else ->
                "${toBengaliDigits(mins.toString())} মিনিট"
        }
    }

    /**
     * Formats remaining time for a live class/exam in Bengali ("১২ মিনিট বাকি").
     */
    fun formatRemainingLabelBn(remainingMs: Long): String =
        "${formatCountdownDurationBn(remainingMs)} বাকি"

    /**
     * Formats time until an upcoming class/exam today in Bengali ("১৮ মিনিটে শুরু").
     */
    fun formatStartsInLabelBn(remainingMs: Long): String =
        "${formatCountdownDurationBn(remainingMs)} পর শুরু"

    fun cleanTeacherDisplayName(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        val parenMatch = Regex("""^[A-Za-z]{1,4}\s*\(([^)]+)\)$""").find(trimmed)
        if (parenMatch != null) {
            return parenMatch.groupValues[1].trim()
        }
        return trimmed
    }

    fun teacherInitials(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return "TD"
        val codePrefix = Regex("""^([A-Za-z]{1,3})\s*\(""").find(trimmed)?.groupValues?.getOrNull(1)
        if (!codePrefix.isNullOrBlank()) return codePrefix.uppercase(Locale.US)
        val cleaned = cleanTeacherDisplayName(trimmed)
            .replace(Regex("""^(ড\.|প্রফেসর|অধ্যাপক|মোঃ|মো\.|Dr\.|Prof\.|Md\.?)\s+""", RegexOption.IGNORE_CASE), "")
            .trim()
        val parts = cleaned.split(Regex("""\s+""")).filter { it.isNotBlank() }
        return when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase(Locale.US)
            parts.size == 1 -> parts[0].take(2).uppercase(Locale.US)
            else -> "TD"
        }
    }

    fun findNextScheduledClass(
        allYearRoutines: List<ClassRoutine>,
        holidays: List<AcademicHoliday>,
        fromDate: LocalDate = todayBst(),
        now: LocalTime = nowTimeBst()
    ): Pair<LocalDate, ClassRoutine>? {
        if (allYearRoutines.isEmpty()) return null
        for (offset in 0L..7L) {
            val candidateDate = fromDate.plusDays(offset)
            val holidayStatus = HolidayScheduleLogic.resolveDayHolidayStatus(candidateDate, holidays)
            if (holidayStatus.isClosedDay) continue
            val dayRoutines = allYearRoutines
                .filter { it.dayOfWeek == candidateDate.dayOfWeek.value }
                .sortedWith(compareBy<ClassRoutine>({ parseLocalTime(it.startTime) ?: LocalTime.MAX }, { it.sortOrder }, { it.id }))
            for (item in dayRoutines) {
                val cancelled = HolidayScheduleLogic.findOverlappingPartialHoliday(item, holidayStatus.partialHolidays) != null
                if (cancelled) continue
                val start = parseLocalTime(item.startTime)
                if (offset == 0L && start != null && !now.isBefore(start)) {
                    continue
                }
                return candidateDate to item
            }
        }
        return null
    }

    fun isExamWeekActive(
        examSubjects: List<ExamSubjectItem>,
        exams: List<ExamInfo>,
        today: LocalDate = todayBst()
    ): Boolean {
        val horizon = today.plusDays(7)
        val hasNearSubject = examSubjects.any { sub ->
            val d = runCatching { LocalDate.parse(sub.examDate.trim().take(10)) }.getOrNull()
            d != null && !d.isBefore(today) && !d.isAfter(horizon)
        }
        if (hasNearSubject) return true
        return exams.any { ex ->
            val d = parseInstant(ex.examDateIso)?.atZone(BST_ZONE)?.toLocalDate()
                ?: runCatching { LocalDate.parse(ex.examDateIso.trim().take(10)) }.getOrNull()
            d != null && !d.isBefore(today) && !d.isAfter(horizon)
        }
    }

    fun formatCacheAgeLabel(lastSyncEpochMs: Long, nowMs: Long = System.currentTimeMillis()): String {
        if (lastSyncEpochMs <= 0L) return "Cached"
        val diffMin = ((nowMs - lastSyncEpochMs).coerceAtLeast(0L)) / 60_000L
        return when {
            diffMin < 1L -> "Just now"
            diffMin < 60L -> "${diffMin}m ago"
            diffMin < 24L * 60L -> "${diffMin / 60L}h ago"
            else -> "${diffMin / (24L * 60L)}d ago"
        }
    }

    /**
     * Bengali cache age label (e.g., "২ ঘণ্টা আগে সিঙ্ক", "১৫ মিনিট আগে সিঙ্ক", "ক্যাশড").
     */
    fun formatCacheAgeLabelBn(lastSyncEpochMs: Long, nowMs: Long = System.currentTimeMillis()): String {
        if (lastSyncEpochMs <= 0L) return "ক্যাশড"
        val diffMin = ((nowMs - lastSyncEpochMs).coerceAtLeast(0L)) / 60_000L
        return when {
            diffMin < 1L -> "এইমাত্র সিঙ্ক"
            diffMin < 60L -> "${toBengaliDigits(diffMin.toString())} মিনিট আগে সিঙ্ক"
            diffMin < 24L * 60L -> "${toBengaliDigits((diffMin / 60L).toString())} ঘণ্টা আগে সিঙ্ক"
            else -> "${toBengaliDigits((diffMin / (24L * 60L)).toString())} দিন আগে সিঙ্ক"
        }
    }

    /**
     * Clear Bengali offline status badge (e.g., "অফলাইন · ২ ঘণ্টা আগে সিঙ্ক").
     */
    fun formatOfflineStatusBadgeBn(lastSyncEpochMs: Long, nowMs: Long = System.currentTimeMillis()): String =
        "অফলাইন · ${formatCacheAgeLabelBn(lastSyncEpochMs, nowMs)}"

    /**
     * Bengali holiday/weekend countdown showing when regular classes resume
     * (e.g., "ক্লাস শুরু রবিবারে · ১ দিন বাকি", "ক্লাস শুরু সোমবারে · ৩ দিন বাকি").
     */
    fun formatHolidayResumeCountdownBn(fromDate: LocalDate, nextClassDate: LocalDate): String {
        val dayBnLocative = when (nextClassDate.dayOfWeek) {
            DayOfWeek.SATURDAY -> "শনিবারে"
            DayOfWeek.SUNDAY -> "রবিবারে"
            DayOfWeek.MONDAY -> "সোমবারে"
            DayOfWeek.TUESDAY -> "মঙ্গলবারে"
            DayOfWeek.WEDNESDAY -> "বুধবারে"
            DayOfWeek.THURSDAY -> "বৃহস্পতিবারে"
            DayOfWeek.FRIDAY -> "শুক্রবারে"
        }
        val daysDiff = java.time.temporal.ChronoUnit.DAYS.between(fromDate, nextClassDate).coerceAtLeast(0L)
        return when (daysDiff) {
            0L -> "ক্লাস শুরু আজই"
            else -> "ক্লাস শুরু $dayBnLocative · ${toBengaliDigits(daysDiff.toString())} দিন বাকি"
        }
    }
}
