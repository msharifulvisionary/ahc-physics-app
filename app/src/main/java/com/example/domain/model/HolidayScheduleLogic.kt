package com.example.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class OfficialHolidayKind(val isMandatoryClosure: Boolean) {
    GENERAL(true),
    EXECUTIVE(true),
    OPTIONAL_MUSLIM(false),
    OPTIONAL_HINDU(false)
}

data class OfficialHolidayEntry(
    val dateIso: String,
    val title: String,
    val kind: OfficialHolidayKind
)

data class DayHolidayStatus(
    val date: LocalDate,
    val isWeekend: Boolean,
    val isClosedDay: Boolean,
    val homeClosureReason: String,
    val optionalHolidayNote: String?,
    val fullDayReasons: List<String>,
    val partialHolidays: List<AcademicHoliday>
)

enum class WeatherConditionKind {
    SUNNY,
    CLOUDY,
    RAINY
}

data class WeatherMeta(
    val labelBn: String,
    val kind: WeatherConditionKind
)

object HolidayScheduleLogic {

    private val official2027Holidays = listOf(
        // Bangladesh General & Executive Mandatory Holidays (2027 fallback set synced with website)
        OfficialHolidayEntry("2027-01-24", "পবিত্র শবে বরাত", OfficialHolidayKind.EXECUTIVE),
        OfficialHolidayEntry("2027-02-21", "শহীদ দিবস ও আন্তর্জাতিক মাতৃভাষা দিবস", OfficialHolidayKind.GENERAL),
        OfficialHolidayEntry("2027-03-04", "শব-ই-কদর", OfficialHolidayKind.EXECUTIVE),
        OfficialHolidayEntry("2027-03-09", "জুমাতুল বিদা", OfficialHolidayKind.GENERAL),
        OfficialHolidayEntry("2027-03-10", "ঈদ-উল-ফিতর (সম্ভাব্য)", OfficialHolidayKind.GENERAL),
        OfficialHolidayEntry("2027-03-11", "ঈদ-উল-ফিতর (সম্ভাব্য)", OfficialHolidayKind.GENERAL),
        OfficialHolidayEntry("2027-03-12", "ঈদ-উল-ফিতর (সম্ভাব্য)", OfficialHolidayKind.EXECUTIVE),
        OfficialHolidayEntry("2027-03-26", "স্বাধীনতা ও জাতীয় দিবস", OfficialHolidayKind.GENERAL),
        OfficialHolidayEntry("2027-04-14", "বাংলা নববর্ষ (পহেলা বৈশাখ)", OfficialHolidayKind.GENERAL),
        OfficialHolidayEntry("2027-05-01", "মে দিবস", OfficialHolidayKind.GENERAL),
        OfficialHolidayEntry("2027-05-11", "বুদ্ধ পূর্ণিমা (বৈশাখী পূর্ণিমা)", OfficialHolidayKind.GENERAL),
        OfficialHolidayEntry("2027-05-17", "ঈদ-উল-আযহা (সম্ভাব্য)", OfficialHolidayKind.GENERAL),
        OfficialHolidayEntry("2027-05-18", "ঈদ-উল-আযহা (সম্ভাব্য)", OfficialHolidayKind.GENERAL),
        OfficialHolidayEntry("2027-05-19", "ঈদ-উল-আযহা (সম্ভাব্য)", OfficialHolidayKind.EXECUTIVE),
        OfficialHolidayEntry("2027-06-16", "পবিত্র আশুরা (মহররম)", OfficialHolidayKind.EXECUTIVE),
        OfficialHolidayEntry("2027-07-16", "পবিত্র ঈদ-ই-মিলাদুন্নবী (সা.)", OfficialHolidayKind.GENERAL),
        OfficialHolidayEntry("2027-08-15", "জন্মাষ্টমী / জাতীয় শোক দিবস", OfficialHolidayKind.GENERAL),
        OfficialHolidayEntry("2027-10-10", "দুর্গাপূজা (বিজয়া দশমী)", OfficialHolidayKind.GENERAL),
        OfficialHolidayEntry("2027-12-16", "বিজয় দিবস", OfficialHolidayKind.GENERAL),
        OfficialHolidayEntry("2027-12-25", "যিশু খ্রিস্টের জন্মদিন (বড়দিন)", OfficialHolidayKind.GENERAL)
    )

    fun getOfficial2027Holidays(): List<OfficialHolidayEntry> = official2027Holidays

    fun isWeeklyOffDay(dayOfWeek: DayOfWeek): Boolean =
        dayOfWeek == DayOfWeek.FRIDAY || dayOfWeek == DayOfWeek.SATURDAY

    fun resolveDayHolidayStatus(
        date: LocalDate,
        dbHolidays: List<AcademicHoliday>
    ): DayHolidayStatus {
        val targetIso = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val isWeekend = isWeeklyOffDay(date.dayOfWeek)
        val dayBn = AcademicScheduleLogic.dayOnlyBn(date.dayOfWeek)

        val matchingDb = dbHolidays.filter { holiday ->
            val start = holiday.startDate.trim().take(10)
            val end = holiday.endDate.trim().take(10).ifBlank { start }
            start.isNotBlank() && targetIso >= start && targetIso <= end
        }

        val fullDayDb = matchingDb.filter {
            it.startTime.isBlank() && it.endTime.isBlank()
        }
        val partialDb = matchingDb.filter {
            it.startTime.isNotBlank() || it.endTime.isNotBlank()
        }

        val officialMatches = official2027Holidays.filter { it.dateIso == targetIso }
        val mandatoryOfficial = officialMatches.firstOrNull { it.kind.isMandatoryClosure }
        val optionalOfficial = officialMatches.firstOrNull { !it.kind.isMandatoryClosure }

        val mergedFullReasons = buildList {
            fullDayDb.forEach { h ->
                val t = h.title.trim()
                if (t.isNotEmpty()) add(t)
            }
            officialMatches.filter { it.kind.isMandatoryClosure }.forEach { o ->
                val t = o.title.trim()
                if (t.isNotEmpty()) add(t)
            }
        }.distinct()

        val isClosed = isWeekend || mandatoryOfficial != null || fullDayDb.isNotEmpty()
        val closureReason = when {
            mandatoryOfficial != null -> mandatoryOfficial.title
            fullDayDb.isNotEmpty() -> fullDayDb.first().title
            isWeekend -> "সাপ্তাহিক ছুটি ($dayBn)"
            else -> ""
        }

        val optionalNote = if (optionalOfficial != null && !isClosed) {
            "ঐচ্ছিক ছুটি: ${optionalOfficial.title} (ক্লাস স্বাভাবিক চলবে)"
        } else null

        return DayHolidayStatus(
            date = date,
            isWeekend = isWeekend,
            isClosedDay = isClosed,
            homeClosureReason = closureReason,
            optionalHolidayNote = optionalNote,
            fullDayReasons = mergedFullReasons,
            partialHolidays = partialDb
        )
    }

    /**
     * Matches RoutineViewer.tsx partial-day cancellation logic:
     * A class is cancelled if classStart < holidayEnd && classEnd > holidayStart.
     */
    fun findOverlappingPartialHoliday(
        routine: ClassRoutine,
        partialHolidays: List<AcademicHoliday>
    ): AcademicHoliday? {
        if (partialHolidays.isEmpty()) return null
        val classStart = toMinutesOfDay(AcademicScheduleLogic.parseLocalTime(routine.startTime)) ?: return null
        val classEnd = toMinutesOfDay(AcademicScheduleLogic.parseLocalTime(routine.endTime)) ?: (classStart + 45)

        return partialHolidays.firstOrNull { holiday ->
            val holidayStart = toMinutesOfDay(AcademicScheduleLogic.parseLocalTime(holiday.startTime)) ?: 0
            val holidayEnd = toMinutesOfDay(AcademicScheduleLogic.parseLocalTime(holiday.endTime)) ?: (23 * 60 + 59)
            classStart < holidayEnd && classEnd > holidayStart
        }
    }

    private fun toMinutesOfDay(time: LocalTime?): Int? =
        time?.let { it.hour * 60 + it.minute }

    /**
     * Exact Bogura weather mapping matching HomeHeroSummary.tsx getWeatherMeta.
     */
    fun getWeatherMeta(code: Int?): WeatherMeta = when {
        code == null -> WeatherMeta("স্বাভাবিক আবহাওয়া", WeatherConditionKind.SUNNY)
        code == 0 -> WeatherMeta("পরিষ্কার আকাশ", WeatherConditionKind.SUNNY)
        code <= 3 -> WeatherMeta("আংশিক মেঘলা", WeatherConditionKind.CLOUDY)
        code <= 48 -> WeatherMeta("কুয়াশাচ্ছন্ন", WeatherConditionKind.CLOUDY)
        code <= 67 -> WeatherMeta("বৃষ্টিপাত", WeatherConditionKind.RAINY)
        else -> WeatherMeta("বজ্রবৃষ্টি", WeatherConditionKind.RAINY)
    }

    fun formatSunTimeBn(isoDateTime: String): String {
        val raw = isoDateTime.trim()
        if (raw.isEmpty()) return "--:--"
        val timePart = raw.substringAfter('T', raw).take(5)
        val parsed = AcademicScheduleLogic.parseLocalTime(timePart) ?: return AcademicScheduleLogic.toBengaliDigits(timePart)
        val formatted = parsed.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.US))
        return AcademicScheduleLogic.toBengaliDigits(formatted)
    }
}
