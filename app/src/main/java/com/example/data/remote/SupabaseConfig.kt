package com.example.data.remote

import com.example.BuildConfig

/**
 * Central configuration for AHC Physics public backend & website endpoints.
 * Verified against the live https://ahcphysics.pro.bd/ codebase routes.
 *
 * Credentials are supplied exclusively via AI Studio Secrets / `.env` and injected
 * into BuildConfig by the Secrets Gradle Plugin.
 * NEVER place a Supabase Secret or Service Role Key in this app.
 */
object AppEndpoints {
    const val WEBSITE_BASE_URL = "https://ahcphysics.pro.bd"
    const val WEBSITE_ROUTINE_BASE = "$WEBSITE_BASE_URL/routine"
    const val WEBSITE_NOTICES_URL = "$WEBSITE_BASE_URL/notices"
    const val WEBSITE_NOTICE_DETAIL_BASE = "$WEBSITE_BASE_URL/notice/"
    const val WEBSITE_NOTES_URL = "$WEBSITE_BASE_URL/notes"
    const val WEBSITE_NOTE_DETAIL_BASE = "$WEBSITE_BASE_URL/note/"
    const val WEBSITE_EXAM_ROUTINE_URL = "$WEBSITE_BASE_URL/exam-routine"
    const val WEBSITE_SYLLABUS_URL = "$WEBSITE_BASE_URL/syllabus"
    const val WEBSITE_BOOKS_BASE = "$WEBSITE_BASE_URL/books"
    const val WEBSITE_PDF_BOOKS_URL = "$WEBSITE_BASE_URL/pdf-books"
    const val WEBSITE_BOOK_IMAGE_BASE = "$WEBSITE_BASE_URL/book-image/"
    const val WEBSITE_SUBJECT_INDEX_BASE = "$WEBSITE_BASE_URL/subject-index"
    const val WEBSITE_QUESTIONS_URL = "$WEBSITE_BASE_URL/questions"
    const val WEBSITE_PRACTICAL_INFO_URL = "$WEBSITE_BASE_URL/practical-info"
    const val WEBSITE_NEWS_URL = "$WEBSITE_BASE_URL/news"
    const val WEBSITE_NEWS_DETAIL_BASE = "$WEBSITE_BASE_URL/news/"
    const val WEBSITE_TEACHERS_URL = "$WEBSITE_BASE_URL/teachers"
    const val WEBSITE_STAFF_URL = "$WEBSITE_BASE_URL/staff"
    const val WEBSITE_CAMPUS_MAP_URL = "$WEBSITE_BASE_URL/campus-map"
    const val BOGRA_MAP_IMAGE_URL = "$WEBSITE_BASE_URL/bogra_map.jpg"
    const val WEBSITE_BLOOD_SEARCH_URL = "$WEBSITE_BASE_URL/blood-search"
    const val WEBSITE_BLOOD_PROFILE_URL = "$WEBSITE_BASE_URL/blood-search/profile"
    const val DEFAULT_UPDATE_CHECK_URL = "$WEBSITE_BASE_URL/app-update.json"
    const val GOOGLE_CALENDAR_BD_ID = "en.bd#holiday@group.v.calendar.google.com"
    const val GOOGLE_CALENDAR_BASE_URL = "https://www.googleapis.com/"
    const val BOGURA_WEATHER_URL =
        "https://api.open-meteo.com/v1/forecast?latitude=24.8481&longitude=89.3730&current=temperature_2m,weather_code,wind_speed_10m&daily=sunrise,sunset&timezone=Asia%2FDhaka"

    // Compatibility aliases used across screens
    const val WEBSITE_ROUTINE_URL = WEBSITE_ROUTINE_BASE
    const val WEBSITE_STUDY_URL = WEBSITE_SYLLABUS_URL

    fun routineUrlForYear(yearCode: String): String = when (yearCode.lowercase()) {
        "1st" -> "$WEBSITE_ROUTINE_BASE/1st-year"
        "2nd" -> "$WEBSITE_ROUTINE_BASE/2nd-year"
        "3rd" -> "$WEBSITE_ROUTINE_BASE/3rd-year"
        "4th" -> "$WEBSITE_ROUTINE_BASE/4th-year"
        "masters" -> "$WEBSITE_ROUTINE_BASE/masters"
        else -> WEBSITE_ROUTINE_BASE
    }

    fun booksUrlForYear(yearCode: String): String = when (yearCode.lowercase()) {
        "1st" -> "$WEBSITE_BOOKS_BASE/1st-year"
        "2nd" -> "$WEBSITE_BOOKS_BASE/2nd-year"
        "3rd" -> "$WEBSITE_BOOKS_BASE/3rd-year"
        "4th" -> "$WEBSITE_BOOKS_BASE/4th-year"
        "masters" -> "$WEBSITE_BOOKS_BASE/masters"
        else -> WEBSITE_BOOKS_BASE
    }

    fun syllabusUrlForYear(yearCode: String): String = when (yearCode.lowercase()) {
        "1st", "2nd", "3rd", "4th" -> "$WEBSITE_SYLLABUS_URL?year=${yearCode.lowercase()}"
        else -> WEBSITE_SYLLABUS_URL
    }

    fun subjectIndexUrlForYear(yearCode: String): String = when (yearCode.lowercase()) {
        "1st", "first" -> "$WEBSITE_SUBJECT_INDEX_BASE/1st-year"
        "2nd", "second" -> "$WEBSITE_SUBJECT_INDEX_BASE/2nd-year"
        "3rd", "third" -> "$WEBSITE_SUBJECT_INDEX_BASE/3rd-year"
        "4th", "fourth" -> "$WEBSITE_SUBJECT_INDEX_BASE/4th-year"
        "masters" -> "$WEBSITE_SUBJECT_INDEX_BASE/masters"
        else -> WEBSITE_SUBJECT_INDEX_BASE
    }

    fun noticeDetailUrl(slugOrId: String): String =
        if (slugOrId.isBlank()) WEBSITE_NOTICES_URL else "$WEBSITE_NOTICE_DETAIL_BASE$slugOrId"

    fun noteDetailUrl(slugOrId: String): String =
        if (slugOrId.isBlank()) WEBSITE_NOTES_URL else "$WEBSITE_NOTE_DETAIL_BASE$slugOrId"

    fun newsDetailUrl(slug: String): String =
        if (slug.isBlank()) "$WEBSITE_BASE_URL/news" else "$WEBSITE_NEWS_DETAIL_BASE$slug"

    fun examDetailUrl(slug: String?): String =
        if (slug.isNullOrBlank()) WEBSITE_EXAM_ROUTINE_URL else "$WEBSITE_EXAM_ROUTINE_URL/$slug"

    fun examDiagramUrl(slug: String?): String =
        if (slug.isNullOrBlank()) WEBSITE_EXAM_ROUTINE_URL else "$WEBSITE_EXAM_ROUTINE_URL/$slug/diagram"

    fun examSubjectUrl(examSlug: String?, subjectCode: String): String =
        if (examSlug.isNullOrBlank()) {
            "$WEBSITE_BASE_URL/exam-subject/$subjectCode"
        } else {
            "$WEBSITE_EXAM_ROUTINE_URL/$examSlug/exam-subject/$subjectCode"
        }

    fun practicalUrlForYear(yearSlug: String? = null): String =
        if (yearSlug.isNullOrBlank()) WEBSITE_PRACTICAL_INFO_URL else "$WEBSITE_PRACTICAL_INFO_URL/$yearSlug"

    fun practicalSubjectUrl(yearSlug: String, subjectSlug: String): String =
        "$WEBSITE_PRACTICAL_INFO_URL/$yearSlug/$subjectSlug"

    fun questionExamSlug(examType: String): String = when (examType) {
        "incourse_1" -> "1st-incourse"
        "incourse_2" -> "2nd-incourse"
        "test" -> "test"
        "final" -> "final"
        else -> "1st-incourse"
    }

    fun questionYearSlug(year: Int): String = when (year) {
        1 -> "1st-year"
        2 -> "2nd-year"
        3 -> "3rd-year"
        4 -> "4th-year"
        else -> "1st-year"
    }

    fun questionExamUrl(sessionSlug: String, year: Int, examType: String): String {
        val cleanSlug = sessionSlug.trim().ifBlank { return WEBSITE_QUESTIONS_URL }
        val examSlug = questionExamSlug(examType)
        return if (year <= 1) {
            "$WEBSITE_QUESTIONS_URL/$cleanSlug/$examSlug"
        } else {
            "$WEBSITE_QUESTIONS_URL/$cleanSlug/${questionYearSlug(year)}/$examSlug"
        }
    }

    fun questionSubjectShareUrl(sessionSlug: String, year: Int, examType: String, subjectIdOrCode: String): String {
        val base = questionExamUrl(sessionSlug, year, examType)
        return if (subjectIdOrCode.isBlank()) base else "$base?subject=$subjectIdOrCode"
    }
}

data class SupabaseConfig(
    val projectUrl: String,
    val publishableKey: String,
    val updateCheckUrl: String,
    val googleCalendarApiKey: String = ""
) {
    val isSupabaseConfigured: Boolean
        get() = projectUrl.startsWith("https://", ignoreCase = true) &&
            !projectUrl.contains("YOUR_SUPABASE", ignoreCase = true) &&
            publishableKey.isNotBlank() &&
            !publishableKey.contains("YOUR_SUPABASE", ignoreCase = true)

    val isGoogleCalendarConfigured: Boolean
        get() = googleCalendarApiKey.isNotBlank() &&
            !googleCalendarApiKey.contains("YOUR_GOOGLE_CALENDAR", ignoreCase = true)

    val isUpdateCheckConfigured: Boolean
        get() = effectiveUpdateCheckUrl.startsWith("https://", ignoreCase = true)

    val effectiveUpdateCheckUrl: String
        get() = if (
            updateCheckUrl.startsWith("https://", ignoreCase = true) &&
            !updateCheckUrl.contains("YOUR_APP_UPDATE", ignoreCase = true)
        ) {
            updateCheckUrl.trim()
        } else {
            AppEndpoints.DEFAULT_UPDATE_CHECK_URL
        }

    val restBaseUrl: String
        get() {
            val cleaned = projectUrl.trim().trimEnd('/')
            return if (cleaned.endsWith("/rest/v1", ignoreCase = true)) {
                "$cleaned/"
            } else {
                "$cleaned/rest/v1/"
            }
        }

    companion object {
        fun fromBuildConfig(): SupabaseConfig {
            val rawUrl = runCatching { BuildConfig.SUPABASE_URL }.getOrDefault("").trim().trim('"', '\'')
            val rawKey = runCatching { BuildConfig.SUPABASE_PUBLISHABLE_KEY }.getOrDefault("").trim().trim('"', '\'')
            val rawUpdate = runCatching { BuildConfig.APP_UPDATE_CHECK_URL }.getOrDefault("").trim().trim('"', '\'')
            val rawGCalKey = runCatching { BuildConfig.GOOGLE_CALENDAR_API_KEY }.getOrDefault("").trim().trim('"', '\'')
            return SupabaseConfig(
                projectUrl = rawUrl,
                publishableKey = rawKey,
                updateCheckUrl = rawUpdate,
                googleCalendarApiKey = rawGCalKey
            )
        }
    }
}

/**
 * Exact Supabase PostgreSQL table names verified from the AHC Physics website repo.
 * Reuses the existing live database tables without creating duplicates.
 */
object SupabaseSchemaConfig {
    const val TABLE_CLASS_ROUTINE = "class_routine"
    const val TABLE_NOTICES = "notices"
    const val TABLE_NEWS = "news"
    const val TABLE_NOTES = "notes"
    const val TABLE_EXAMS = "exams"
    const val TABLE_EXAM_SUBJECTS = "exam_subjects"
    const val TABLE_EXAM_GALLERY = "exam_gallery"
    const val TABLE_SYLLABUS_SUBJECTS = "syllabus_subjects"
    const val TABLE_BOOK_IMAGES = "book_images"
    const val TABLE_SUBJECTS = "subjects"
    const val TABLE_SCROLLING_TEXTS = "scrolling_texts"
    const val TABLE_IMAGE_SLIDES = "image_slides"
    const val TABLE_HOLIDAYS = "holidays"
    const val TABLE_SITE_SETTINGS = "site_settings"
    const val TABLE_TEACHERS = "teachers"
    const val TABLE_STAFF = "staff"
    const val TABLE_QUESTION_SESSIONS = "question_sessions"
    const val TABLE_QUESTION_PAPERS = "question_papers"
    const val TABLE_QUESTION_PAPER_SUBJECTS = "question_paper_subjects"
    const val TABLE_QUESTION_EXCLUDED_SUBJECTS = "question_exam_excluded_subjects"
    const val TABLE_CAMPUS_LOCATIONS = "campus_locations"
    const val TABLE_LEADERSHIP = "leadership"
    const val TABLE_PHYSICS_QUOTES = "physics_quotes"
    const val TABLE_STUDENTS = "students"
    const val TABLE_BLOOD_BANNER_SLIDES = "blood_banner_slides"
    const val TABLE_BLOOD_CAMPAIGNS = "blood_campaigns"
    const val TABLE_BLOOD_DONATIONS = "blood_donations"

    // site_settings keys used by the website
    const val SETTING_ROUTINE_ORDER_MAP = "routine_order_map"
    const val SETTING_DISMISSED_NOTICES = "dismissed_notice_notifications"
    const val SETTING_MARQUEE_DURATION = "marquee_duration"
    const val SETTING_QP_EDITOR_SUBJECTS = "qp_editor_subjects_json"
    const val SETTING_QP_EXCLUDED_SUBJECTS = "qp_exam_excluded_subjects_json"
    const val SETTING_CAMPUS_LOCATIONS_JSON = "campus_locations_json"

    // Query limits for efficient mobile syncing
    const val LIMIT_ROUTINE = 300
    const val LIMIT_NOTICES = 60
    const val LIMIT_NEWS = 40
    const val LIMIT_NOTES = 60
    const val LIMIT_EXAMS = 30
    const val LIMIT_EXAM_SUBJECTS = 150
    const val LIMIT_EXAM_GALLERY = 60
    const val LIMIT_SYLLABUS_SUBJECTS = 250
    const val LIMIT_BOOK_IMAGES = 150
    const val LIMIT_SUBJECTS = 200
    const val LIMIT_SCROLLING_TEXTS = 40
    const val LIMIT_IMAGE_SLIDES = 40
    const val LIMIT_HOLIDAYS = 150
    const val LIMIT_TEACHERS = 100
    const val LIMIT_STAFF = 100
    const val LIMIT_QUESTION_SESSIONS = 50
    const val LIMIT_QUESTION_PAPERS = 400
    const val LIMIT_QUESTION_PAPER_SUBJECTS = 250
    const val LIMIT_QUESTION_EXCLUDED = 300
    const val LIMIT_CAMPUS_LOCATIONS = 200
    const val LIMIT_LEADERSHIP = 50
    const val LIMIT_PHYSICS_QUOTES = 200
    const val LIMIT_STUDENTS = 600
    const val LIMIT_BLOOD_SLIDES = 30
    const val LIMIT_BLOOD_CAMPAIGNS = 40
    const val LIMIT_BLOOD_DONATIONS = 500

    /**
     * Converts Android app AcademicYear code ("1st".."4th", "masters")
     * to the exact `year_group` string stored in Supabase.
     */
    fun toSupabaseYearGroup(code: String): String = when (code.lowercase()) {
        "1st" -> "1st Year"
        "2nd" -> "2nd Year"
        "3rd" -> "3rd Year"
        "4th" -> "4th Year"
        "masters" -> "Masters"
        else -> code
    }

    /**
     * Normalizes Supabase `year_group` strings back to AcademicYear code.
     */
    fun fromSupabaseYearGroup(yearGroup: String?): String {
        val raw = yearGroup?.trim().orEmpty().lowercase()
        return when {
            raw.startsWith("1") || raw.contains("1st") || raw.contains("first") || raw.contains("১ম") -> "1st"
            raw.startsWith("2") || raw.contains("2nd") || raw.contains("second") || raw.contains("২য়") || raw.contains("২য়") -> "2nd"
            raw.startsWith("3") || raw.contains("3rd") || raw.contains("third") || raw.contains("৩য়") || raw.contains("৩য়") -> "3rd"
            raw.startsWith("4") || raw.contains("4th") || raw.contains("fourth") || raw.contains("৪র্থ") -> "4th"
            raw.contains("master") || raw.contains("m.sc") || raw.contains("msc") || raw.contains("মাস্টার্স") -> "masters"
            else -> "all"
        }
    }

    /**
     * Maps Supabase `day_name` ("Saturday".."Friday") to java.time.DayOfWeek value (1=Mon..7=Sun).
     */
    fun dayNameToIsoDayOfWeek(dayName: String?): Int = when (dayName?.trim()?.lowercase()) {
        "monday", "mon" -> 1
        "tuesday", "tue" -> 2
        "wednesday", "wed" -> 3
        "thursday", "thu" -> 4
        "friday", "fri" -> 5
        "saturday", "sat" -> 6
        "sunday", "sun" -> 7
        else -> 7
    }
}
