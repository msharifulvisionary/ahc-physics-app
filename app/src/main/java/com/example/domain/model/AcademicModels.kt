package com.example.domain.model

enum class AcademicYear(
    val code: String,
    val labelEn: String,
    val labelBn: String,
    val shortLabel: String
) {
    FIRST("1st", "1st Year", "১ম বর্ষ", "1st • ১ম"),
    SECOND("2nd", "2nd Year", "২য় বর্ষ", "2nd • ২য়"),
    THIRD("3rd", "3rd Year", "৩য় বর্ষ", "3rd • ৩য়"),
    FOURTH("4th", "4th Year", "৪র্থ বর্ষ", "4th • ৪র্থ"),
    MASTERS("masters", "Masters", "মাস্টার্স", "M.Sc • মাস্টার্স");

    companion object {
        fun fromCode(code: String): AcademicYear =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: FIRST
    }
}

enum class ClassType(val code: String, val labelEn: String, val labelBn: String) {
    THEORY("theory", "Theory", "তত্ত্বীয়"),
    PRACTICAL("practical", "Practical", "ব্যবহারিক");

    companion object {
        fun fromCode(code: String): ClassType =
            if (code.contains("pract", ignoreCase = true) || code.contains("lab", ignoreCase = true)) {
                PRACTICAL
            } else {
                THEORY
            }
    }
}

enum class NoticeCategory(val code: String, val labelEn: String, val labelBn: String) {
    IMPORTANT("important", "Important", "জরুরি"),
    REGULAR("regular", "Regular", "সাধারণ");

    companion object {
        fun fromCode(code: String): NoticeCategory =
            if (code.contains("import", ignoreCase = true) || code.contains("urgent", ignoreCase = true)) {
                IMPORTANT
            } else {
                REGULAR
            }
    }
}

enum class StudyCategory(val code: String, val labelEn: String, val labelBn: String) {
    SYLLABUS("syllabus", "Syllabus", "সিলেবাস"),
    MATERIAL("material", "Materials", "নোটস"),
    BOOK_LIST("book_list", "Books", "বইয়ের তালিকা"),
    UPDATE("update", "Updates", "আপডেট");

    companion object {
        fun fromCode(code: String): StudyCategory =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MATERIAL
    }
}

enum class SyncStatus(val code: String) {
    NEVER("never"),
    SYNCING("syncing"),
    SUCCESS("success"),
    UNCONFIGURED("unconfigured"),
    OFFLINE("offline"),
    ERROR("error");

    companion object {
        fun fromCode(code: String): SyncStatus =
            entries.firstOrNull { it.code == code } ?: NEVER
    }
}

data class ClassRoutine(
    val id: String,
    val academicYear: String,
    val session: String,
    val dayOfWeek: Int, // java.time.DayOfWeek value (1 = Mon .. 7 = Sun)
    val subjectName: String,
    val subjectCode: String,
    val teacherName: String,
    val roomNumber: String,
    val startTime: String,
    val endTime: String,
    val classType: ClassType,
    val updatedAt: String,
    val teacherImageUrl: String = "",
    val sortOrder: Int = Int.MAX_VALUE
)

data class ScrollingUpdate(
    val id: String,
    val text: String,
    val link: String,
    val createdAt: String
)

data class HeroSlide(
    val id: String,
    val imageUrl: String,
    val title: String,
    val displayOrder: Int,
    val videoUrl: String,
    val createdAt: String
)

data class AcademicHoliday(
    val id: String,
    val title: String,
    val startDate: String,
    val endDate: String,
    val startTime: String = "",
    val endTime: String = ""
)

data class BoguraWeatherInfo(
    val temperatureC: Double = 0.0,
    val weatherCode: Int? = null,
    val windSpeedKmh: Double = 0.0,
    val sunriseIso: String = "",
    val sunsetIso: String = "",
    val updatedAtEpochMs: Long = 0L
) {
    val hasData: Boolean get() = updatedAtEpochMs > 0L
}

data class Notice(
    val id: String,
    val title: String,
    val summary: String,
    val body: String,
    val category: NoticeCategory,
    val publishedAt: String,
    val websiteUrl: String,
    val attachmentUrl: String
)

data class ExamInfo(
    val id: String,
    val title: String,
    val academicYear: String,
    val session: String,
    val examDateIso: String,
    val description: String,
    val venue: String
)

data class ExamGroup(
    val id: String,
    val examName: String,
    val slug: String,
    val status: String,
    val imageUrl: String,
    val description: String,
    val createdAt: String
)

data class ExamSubjectItem(
    val id: String,
    val examId: String,
    val subjectName: String,
    val subjectCode: String,
    val subjectType: String,
    val examDate: String,
    val examDay: String,
    val startTime: String,
    val endTime: String,
    val durationMinutes: Int,
    val roomNo: String,
    val fullMarks: String,
    val syllabusJson: String,
    val slug: String,
    val displayOrder: Int = 0
)

data class ExamGalleryItem(
    val id: String,
    val examId: String,
    val title: String,
    val imageUrl: String,
    val createdAt: String
)

data class NewsArticle(
    val id: String,
    val title: String,
    val slug: String,
    val excerpt: String,
    val content: String,
    val thumbnailUrl: String,
    val category: String,
    val readTime: String,
    val authorName: String,
    val authorAvatar: String,
    val createdAt: String
)

data class StudyNote(
    val id: String,
    val title: String,
    val description: String,
    val date: String,
    val downloadLink: String,
    val slug: String,
    val createdAt: String
)

data class SyllabusChapter(
    val title: String,
    val topics: List<String>
)

data class SyllabusSubjectItem(
    val id: String,
    val academicYear: String,
    val yearGroupLabel: String,
    val subjectName: String,
    val subjectCode: String,
    val indexLink: String,
    val syllabusImageUrl: String,
    val chapters: List<SyllabusChapter>
)

data class BookImageItem(
    val id: String,
    val academicYear: String,
    val yearGroupLabel: String,
    val title: String,
    val imageUrl: String,
    val displayOrder: Int
)

data class SubjectSyllabusItem(
    val id: String,
    val academicYear: String,
    val yearGroupLabel: String,
    val yearNumber: Int,
    val subjectName: String,
    val subjectCode: String,
    val marks: String,
    val credits: String,
    val attendanceRequired: Boolean,
    val finalExamMarks: String,
    val finalExamDuration: String,
    val finalExamQuestions: String,
    val continuousMarks: String,
    val assignmentMarks: String,
    val attendanceMarks: String,
    val incourseMarks: String,
    val displayOrder: Int
)

data class SyllabusPdfItem(
    val id: String,
    val title: String,
    val academicYear: String,
    val categoryLabel: String,
    val description: String,
    val pdfUrl: String
)

data class PdfBookItem(
    val id: String,
    val title: String,
    val author: String,
    val academicYear: String,
    val semesterLabel: String,
    val coverImageUrl: String,
    val pdfUrl: String
)

data class StudyResource(
    val id: String,
    val category: StudyCategory,
    val title: String,
    val academicYear: String,
    val session: String,
    val description: String,
    val authorOrSource: String,
    val resourceUrl: String,
    val updatedAt: String
)

data class SyncMetadata(
    val entityKey: String,
    val lastSuccessEpochMs: Long,
    val lastStatus: SyncStatus,
    val lastMessage: String
)

data class UserPreferences(
    val academicYear: AcademicYear = AcademicYear.FIRST,
    val academicSession: String = DEFAULT_SESSION,
    val showPracticalSeparately: Boolean = true,
    val showTeacherAndRoom: Boolean = true,
    val importantNoticesOnly: Boolean = false,
    val autoSyncEnabled: Boolean = true,
    val syncIntervalHours: Int = 12,
    val compactWidgetMode: Boolean = false
) {
    companion object {
        const val DEFAULT_SESSION = "2024-25"
        val AVAILABLE_SESSIONS = listOf("2025-26", "2024-25", "2023-24", "2022-23", "2021-22", "2020-21", "All")
        val SYNC_INTERVAL_OPTIONS = listOf(6, 12, 24)
    }
}

sealed class SyncOutcome {
    data class Success(val syncedCount: Int, val timestampMs: Long) : SyncOutcome()
    data class Unconfigured(val reason: String) : SyncOutcome()
    data class Offline(val reason: String) : SyncOutcome()
    data class Error(val message: String, val isRetryable: Boolean = true) : SyncOutcome()
}

sealed class UpdateCheckResult {
    data object Idle : UpdateCheckResult()
    data object Checking : UpdateCheckResult()
    data object NotConfigured : UpdateCheckResult()
    data class UpToDate(val currentVersionName: String) : UpdateCheckResult()
    data class UpdateAvailable(
        val latestVersionName: String,
        val latestVersionCode: Int,
        val apkUrl: String,
        val releaseNotes: String,
        val forceUpdate: Boolean = false
    ) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}
