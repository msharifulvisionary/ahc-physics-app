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

    fun nextDateForDay(day: DayOfWeek, today: LocalDate = LocalDate.now()): LocalDate {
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
            .atZone(ZoneId.of("Asia/Dhaka"))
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
        now: LocalTime = LocalTime.now()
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
            return LocalDateTime.parse(trimmed).atZone(ZoneId.systemDefault()).toInstant()
        }
        runCatching {
            return LocalDate.parse(trimmed).atStartOfDay(ZoneId.systemDefault()).toInstant()
        }
        return null
    }

    fun formatDisplayDate(iso: String): String {
        val instant = parseInstant(iso) ?: return iso.take(10)
        return instant.atZone(ZoneId.systemDefault()).toLocalDate().format(displayDateFormatter)
    }

    fun formatBengaliDate(iso: String): String {
        val instant = parseInstant(iso)
        val date = instant?.atZone(ZoneId.systemDefault())?.toLocalDate()
            ?: runCatching { LocalDate.parse(iso.trim().take(10)) }.getOrNull()
            ?: return toBengaliDigits(iso.take(10))
        return formatBengaliFullDate(date)
    }

    fun formatSyncTimestamp(epochMs: Long): String {
        if (epochMs <= 0L) return "Not synced yet • এখনো সিঙ্ক হয়নি"
        return Instant.ofEpochMilli(epochMs)
            .atZone(ZoneId.systemDefault())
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
            formattedDate = target.atZone(ZoneId.systemDefault()).toLocalDate().format(displayDateFormatter)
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

    fun containsBengaliScript(text: String): Boolean =
        text.any { it in '\u0980'..'\u09FF' }

    fun computeLiveClassProgressFraction(
        routine: ClassRoutine,
        now: LocalTime = LocalTime.now()
    ): Float? {
        val start = parseLocalTime(routine.startTime) ?: return null
        val end = parseLocalTime(routine.endTime) ?: start.plusMinutes(45)
        val totalMinutes = Duration.between(start, end).toMinutes().toFloat()
        if (totalMinutes <= 0f) return null
        if (now.isBefore(start) || !now.isBefore(end)) return null
        val elapsedMinutes = Duration.between(start, now).toMinutes().toFloat()
        return (elapsedMinutes / totalMinutes).coerceIn(0.05f, 0.98f)
    }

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
        fromDate: LocalDate = LocalDate.now(),
        now: LocalTime = LocalTime.now()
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
        today: LocalDate = LocalDate.now()
    ): Boolean {
        val horizon = today.plusDays(7)
        val hasNearSubject = examSubjects.any { sub ->
            val d = runCatching { LocalDate.parse(sub.examDate.trim().take(10)) }.getOrNull()
            d != null && !d.isBefore(today) && !d.isAfter(horizon)
        }
        if (hasNearSubject) return true
        return exams.any { ex ->
            val d = parseInstant(ex.examDateIso)?.atZone(ZoneId.systemDefault())?.toLocalDate()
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
}
