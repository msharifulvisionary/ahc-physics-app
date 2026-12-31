package com.example.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

/**
 * Matches components/CalendarWidget.tsx event types & badges exactly.
 */
enum class CalendarEventType(
    val badgeLabelBn: String,
    val isMandatoryHoliday: Boolean = false,
    val isOptionalHoliday: Boolean = false
) {
    GENERAL("সাধারণ ছুটি", isMandatoryHoliday = true),
    GOOGLE("সরকারি ছুটি", isMandatoryHoliday = true),
    EXECUTIVE("নির্বাহী ছুটি", isMandatoryHoliday = true),
    OPTIONAL_MUSLIM("ঐচ্ছিক • মুসলিম", isOptionalHoliday = true),
    OPTIONAL_HINDU("ঐচ্ছিক • হিন্দু", isOptionalHoliday = true),
    COLLEGE("কলেজ ছুটি", isMandatoryHoliday = true),
    EXAM("পরীক্ষার সূচি"),
    WEEKEND("সাপ্তাহিক ছুটি")
}

data class CalendarDayEvent(
    val title: String,
    val type: CalendarEventType,
    val description: String = "",
    val examName: String = "",
    val subjectCode: String = "",
    val startTime: String = "",
    val roomNo: String = "",
    val fullMarks: String = ""
)

data class GoogleHolidayItem(
    val id: String,
    val dateIso: String,
    val title: String
)

data class MonthCalendarData(
    val yearMonth: YearMonth,
    val eventsByDate: Map<String, List<CalendarDayEvent>>,
    val holidayCount: Int,
    val examDateCount: Int
)

object AcademicCalendarLogic {

    private val bengaliMonths = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    val dayHeadersBn = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহস্পতি", "শুক্র", "শনি")

    private val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun formatMonthYearBn(yearMonth: YearMonth): String {
        val mName = bengaliMonths.getOrElse(yearMonth.monthValue - 1) { "" }
        val yBn = AcademicScheduleLogic.toBengaliDigits(yearMonth.year.toString())
        return "$mName $yBn"
    }

    fun formatDayMonthBn(date: LocalDate): String {
        val dBn = AcademicScheduleLogic.toBengaliDigits(date.dayOfMonth.toString())
        val mName = bengaliMonths.getOrElse(date.monthValue - 1) { "" }
        return "$dBn $mName"
    }

    fun formatFullDateWithWeekdayBn(date: LocalDate): String {
        val dBn = AcademicScheduleLogic.toBengaliDigits(date.dayOfMonth.toString())
        val mName = bengaliMonths.getOrElse(date.monthValue - 1) { "" }
        val yBn = AcademicScheduleLogic.toBengaliDigits(date.year.toString())
        val weekdayBn = AcademicScheduleLogic.dayOnlyBn(date.dayOfWeek)
        return "$dBn $mName $yBn • $weekdayBn"
    }

    /**
     * Normalizes Bengali digits, ISO timestamps, YYYY-MM-DD, or DD-MM-YYYY strings to LocalDate.
     */
    fun normalizeToLocalDate(raw: String?): LocalDate? {
        if (raw.isNullOrBlank()) return null
        val ascii = raw.trim()
            .replace('০', '0').replace('১', '1').replace('২', '2')
            .replace('৩', '3').replace('৪', '4').replace('৫', '5')
            .replace('৬', '6').replace('৭', '7').replace('৮', '8')
            .replace('৯', '9')
        val datePart = ascii.substringBefore('T').substringBefore(' ').trim()
        if (datePart.isEmpty()) return null
        // YYYY-MM-DD
        runCatching { return LocalDate.parse(datePart.take(10), isoFormatter) }
        // DD-MM-YYYY or DD/MM/YYYY
        val dmy = Regex("""^(\d{1,2})[-/](\d{1,2})[-/](\d{4})$""").find(datePart)
        if (dmy != null) {
            val d = dmy.groupValues[1].toIntOrNull()
            val m = dmy.groupValues[2].toIntOrNull()
            val y = dmy.groupValues[3].toIntOrNull()
            if (d != null && m != null && y != null) {
                runCatching { return LocalDate.of(y, m, d) }
            }
        }
        return null
    }

    /**
     * Builds the Sunday-first grid rows for a YearMonth (nulls represent leading/trailing blanks).
     */
    fun buildMonthCells(yearMonth: YearMonth): List<LocalDate?> {
        val firstDay = yearMonth.atDay(1)
        // Sunday = 0, Monday = 1, ..., Saturday = 6
        val leadingBlanks = firstDay.dayOfWeek.value % 7
        val totalDays = yearMonth.lengthOfMonth()
        val cells = mutableListOf<LocalDate?>()
        repeat(leadingBlanks) { cells += null }
        for (day in 1..totalDays) {
            cells += yearMonth.atDay(day)
        }
        while (cells.size % 7 != 0) {
            cells += null
        }
        return cells
    }

    /**
     * Merges all 5 calendar layers using the exact CalendarWidget.tsx rules:
     * 0) Official 2027 Bangladesh holidays
     * 1) Google Calendar API public holidays (skipped if date is in official 2027 set)
     * 2) Supabase `holidays` (expanded multi-day, partial-suspension description, deduped vs official)
     * 3) Supabase `exams` + `exam_subjects` (joined by exam_id, deduped per date)
     * 4) Client-side weekends (Friday & Saturday)
     */
    fun buildMonthCalendar(
        yearMonth: YearMonth,
        dbHolidays: List<AcademicHoliday>,
        googleHolidays: List<GoogleHolidayItem>,
        examGroups: List<ExamGroup>,
        examSubjects: List<ExamSubjectItem>
    ): MonthCalendarData {
        val map = mutableMapOf<String, MutableList<CalendarDayEvent>>()
        val official2027Dates = mutableSetOf<String>()

        fun addEvent(dateIso: String, event: CalendarDayEvent) {
            map.getOrPut(dateIso) { mutableListOf() }.add(event)
        }

        // Layer 0: Official 2027 Holidays
        HolidayScheduleLogic.getOfficial2027Holidays().forEach { entry ->
            official2027Dates += entry.dateIso
            val type = when (entry.kind) {
                OfficialHolidayKind.GENERAL -> CalendarEventType.GENERAL
                OfficialHolidayKind.EXECUTIVE -> CalendarEventType.EXECUTIVE
                OfficialHolidayKind.OPTIONAL_MUSLIM -> CalendarEventType.OPTIONAL_MUSLIM
                OfficialHolidayKind.OPTIONAL_HINDU -> CalendarEventType.OPTIONAL_HINDU
            }
            val desc = when (entry.kind) {
                OfficialHolidayKind.GENERAL -> "সরকারি সাধারণ ছুটি"
                OfficialHolidayKind.EXECUTIVE -> "নির্বাহী আদেশে ছুটি"
                OfficialHolidayKind.OPTIONAL_MUSLIM -> "ঐচ্ছিক ছুটি (মুসলিম)"
                OfficialHolidayKind.OPTIONAL_HINDU -> "ঐচ্ছিক ছুটি (হিন্দু)"
            }
            addEvent(
                entry.dateIso,
                CalendarDayEvent(title = entry.title, type = type, description = desc)
            )
        }

        // Layer 1: Google Calendar Public Holidays (skip dates already covered by official 2027 JSON)
        googleHolidays.forEach { gh ->
            val date = normalizeToLocalDate(gh.dateIso) ?: return@forEach
            val iso = date.format(isoFormatter)
            if (official2027Dates.contains(iso)) return@forEach
            val title = gh.title.trim()
            if (title.isEmpty()) return@forEach
            val existing = map[iso].orEmpty()
            if (existing.none { it.type == CalendarEventType.GOOGLE && it.title == title }) {
                addEvent(
                    iso,
                    CalendarDayEvent(
                        title = title,
                        type = CalendarEventType.GOOGLE,
                        description = "সরকারি ছুটি (জাতীয় ক্যালেন্ডার)"
                    )
                )
            }
        }

        // Layer 2: Supabase `holidays` (expanded multi-day with partial-suspension labels)
        val officialTypes = setOf(
            CalendarEventType.GENERAL,
            CalendarEventType.EXECUTIVE,
            CalendarEventType.OPTIONAL_MUSLIM,
            CalendarEventType.OPTIONAL_HINDU
        )
        dbHolidays.forEach { holiday ->
            val start = normalizeToLocalDate(holiday.startDate) ?: return@forEach
            val end = normalizeToLocalDate(holiday.endDate) ?: start
            val actualEnd = if (end.isBefore(start)) start else end
            val title = holiday.title.trim()
            if (title.isEmpty()) return@forEach

            val st = holiday.startTime.trim()
            val et = holiday.endTime.trim()
            val description = when {
                st.isNotEmpty() && et.isNotEmpty() -> "আংশিক স্থগিত ($st – $et)"
                st.isNotEmpty() -> "আংশিক স্থগিত ($st থেকে)"
                et.isNotEmpty() -> "আংশিক স্থগিত ($et পর্যন্ত)"
                else -> "কলেজ নির্ধারিত ছুটি"
            }

            var cursor = start
            var guard = 0
            while (!cursor.isAfter(actualEnd) && guard < 370) {
                val iso = cursor.format(isoFormatter)
                val existing = map[iso].orEmpty()
                val duplicate = existing.any { ev ->
                    ev.title.trim() == title &&
                        (ev.description == description || ev.type in officialTypes)
                }
                if (!duplicate) {
                    addEvent(
                        iso,
                        CalendarDayEvent(
                            title = title,
                            type = CalendarEventType.COLLEGE,
                            description = description
                        )
                    )
                }
                cursor = cursor.plusDays(1)
                guard++
            }
        }

        // Layer 3: Supabase `exams` & `exam_subjects`
        val examNameMap = examGroups.associate { it.id to it.examName.trim().ifBlank { "বিভাগীয় পরীক্ষা" } }
        examSubjects.forEach { subject ->
            val date = normalizeToLocalDate(subject.examDate) ?: return@forEach
            val iso = date.format(isoFormatter)
            val title = subject.subjectName.trim().ifBlank { return@forEach }
            val examName = examNameMap[subject.examId] ?: "বিভাগীয় পরীক্ষা"
            val code = subject.subjectCode.trim()
            val existing = map[iso].orEmpty()
            val duplicate = existing.any { ev ->
                ev.type == CalendarEventType.EXAM &&
                    ev.title == title &&
                    ev.subjectCode == code
            }
            if (!duplicate) {
                val timeRange = listOf(subject.startTime.trim(), subject.endTime.trim())
                    .filter { it.isNotEmpty() }
                    .joinToString(" – ")
                addEvent(
                    iso,
                    CalendarDayEvent(
                        title = title,
                        type = CalendarEventType.EXAM,
                        examName = examName,
                        subjectCode = code,
                        startTime = timeRange,
                        roomNo = subject.roomNo.trim(),
                        fullMarks = subject.fullMarks.trim()
                    )
                )
            }
        }

        // Layer 4: Weekends (Friday & Saturday) for the visible month
        for (day in 1..yearMonth.lengthOfMonth()) {
            val d = yearMonth.atDay(day)
            if (d.dayOfWeek == DayOfWeek.FRIDAY || d.dayOfWeek == DayOfWeek.SATURDAY) {
                val iso = d.format(isoFormatter)
                addEvent(
                    iso,
                    CalendarDayEvent(
                        title = "সাপ্তাহিক ছুটি (${AcademicScheduleLogic.dayOnlyBn(d.dayOfWeek)})",
                        type = CalendarEventType.WEEKEND,
                        description = "সাপ্তাহিক ছুটি"
                    )
                )
            }
        }

        val monthPrefix = "%04d-%02d-".format(yearMonth.year, yearMonth.monthValue)
        var uniqueHolidayDates = 0
        var uniqueExamDates = 0
        map.forEach { (iso, events) ->
            if (!iso.startsWith(monthPrefix)) return@forEach
            if (events.any { it.type != CalendarEventType.WEEKEND && it.type != CalendarEventType.EXAM }) {
                uniqueHolidayDates++
            }
            if (events.any { it.type == CalendarEventType.EXAM }) {
                uniqueExamDates++
            }
        }

        return MonthCalendarData(
            yearMonth = yearMonth,
            eventsByDate = map,
            holidayCount = uniqueHolidayDates,
            examDateCount = uniqueExamDates
        )
    }

    data class CalendarDayBannerInfo(
        val dateHeaderBn: String,
        val primaryType: CalendarEventType?,
        val badgeLabel: String,
        val mainReasonText: String,
        val resumeLineText: String
    )

    fun findNextClassResumeDate(
        fromDate: LocalDate,
        dbHolidays: List<AcademicHoliday>
    ): LocalDate? {
        for (offset in 1L..45L) {
            val candidate = fromDate.plusDays(offset)
            val status = HolidayScheduleLogic.resolveDayHolidayStatus(candidate, dbHolidays)
            if (!status.isClosedDay) return candidate
        }
        return null
    }

    fun resolveDayBannerSummary(
        date: LocalDate,
        events: List<CalendarDayEvent>,
        dbHolidays: List<AcademicHoliday>
    ): CalendarDayBannerInfo {
        val dateHeaderBn = formatFullDateWithWeekdayBn(date)
        val priorityOrder = listOf(
            CalendarEventType.EXAM,
            CalendarEventType.GENERAL,
            CalendarEventType.GOOGLE,
            CalendarEventType.EXECUTIVE,
            CalendarEventType.COLLEGE,
            CalendarEventType.OPTIONAL_MUSLIM,
            CalendarEventType.OPTIONAL_HINDU,
            CalendarEventType.WEEKEND
        )
        val primary = priorityOrder.firstNotNullOfOrNull { type ->
            events.firstOrNull { it.type == type }
        }
        val dayStatus = HolidayScheduleLogic.resolveDayHolidayStatus(date, dbHolidays)
        val resumeDate = if (dayStatus.isClosedDay) {
            findNextClassResumeDate(date, dbHolidays)
        } else {
            null
        }
        val resumeText = if (resumeDate != null) {
            val dayName = AcademicScheduleLogic.dayOnlyBn(resumeDate.dayOfWeek)
            val dateStr = formatDayMonthBn(resumeDate)
            val yearBn = AcademicScheduleLogic.toBengaliDigits(resumeDate.year.toString())
            "নিয়মিত ক্লাস শুরু: $dayName, $dateStr $yearBn"
        } else {
            ""
        }

        return when {
            primary == null -> CalendarDayBannerInfo(
                dateHeaderBn = dateHeaderBn,
                primaryType = null,
                badgeLabel = "নিয়মিত দিন",
                mainReasonText = "বিভাগীয় ক্লাস ও একাডেমিক কার্যক্রম স্বাভাবিক চলবে",
                resumeLineText = ""
            )
            primary.type == CalendarEventType.EXAM -> {
                val timePart = if (primary.startTime.isNotBlank()) " · ${primary.startTime}" else ""
                val hallPart = if (primary.roomNo.isNotBlank()) " (${primary.roomNo})" else ""
                CalendarDayBannerInfo(
                    dateHeaderBn = dateHeaderBn,
                    primaryType = CalendarEventType.EXAM,
                    badgeLabel = primary.type.badgeLabelBn,
                    mainReasonText = "${primary.title}$timePart$hallPart",
                    resumeLineText = resumeText
                )
            }
            else -> CalendarDayBannerInfo(
                dateHeaderBn = dateHeaderBn,
                primaryType = primary.type,
                badgeLabel = primary.type.badgeLabelBn,
                mainReasonText = primary.title.ifBlank { primary.description },
                resumeLineText = resumeText
            )
        }
    }
}
