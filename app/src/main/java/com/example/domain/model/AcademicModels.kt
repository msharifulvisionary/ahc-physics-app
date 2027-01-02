package com.example.domain.model

enum class AcademicYear(
    val code: String,
    val labelEn: String,
    val labelBn: String,
    val shortLabel: String
) {
    FIRST("1st", "1st Year", "১ম বর্ষ", "1st"),
    SECOND("2nd", "2nd Year", "২য় বর্ষ", "2nd"),
    THIRD("3rd", "3rd Year", "৩য় বর্ষ", "3rd"),
    FOURTH("4th", "4th Year", "৪র্থ বর্ষ", "4th"),
    MASTERS("masters", "Masters", "মাস্টার্স", "Masters");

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

data class TeacherItem(
    val id: String,
    val name: String,
    val designation: String,
    val department: String = "পদার্থবিজ্ঞান বিভাগ",
    val qualification: String = "", // mapped from education (newline-separated)
    val email: String = "",
    val phone: String = "", // mapped from mobile
    val photoUrl: String = "", // mapped from image_url
    val facebookLink: String = "",
    val slug: String = "",
    val createdAt: String = "",
    val joiningDate: String = "",
    val officeRoom: String = "",
    val displayOrder: Int = 0
)

data class StaffItem(
    val id: String,
    val name: String,
    val designation: String,
    val department: String = "পদার্থবিজ্ঞান বিভাগ",
    val phone: String = "", // mapped from mobile
    val email: String = "",
    val photoUrl: String = "", // mapped from image_url
    val facebookLink: String = "",
    val slug: String = "",
    val createdAt: String = "",
    val joiningDate: String = "",
    val officeRoom: String = "",
    val displayOrder: Int = 0
)

enum class WidgetThemeMode(
    val code: String,
    val labelEn: String,
    val labelBn: String
) {
    LIGHT_MINIMAL("light_minimal", "Light Minimal", "লাইট মিনিমাল"),
    DARK_GLASS("dark_glass", "Dark Glass", "ডার্ক গ্লাস"),
    AMOLED_BLACK("amoled_black", "AMOLED Black", "অ্যামোলেড ব্ল্যাক"),
    MATERIAL_YOU("material_you", "Material You", "ম্যাটেরিয়াল ইউ"),
    EMERALD_MIST("emerald_mist", "Emerald Mist", "এমেরাল্ড মিস্ট"),
    MIDNIGHT_NAVY("midnight_navy", "Midnight Navy", "মিডনাইট নেভি"),
    LAVENDER_PAPER("lavender_paper", "Lavender Paper", "ল্যাভেন্ডার পেপার"),
    WARM_SAND("warm_sand", "Warm Sand", "ওয়ার্ম স্যান্ড"),
    ROSE_QUARTZ("rose_quartz", "Rose Quartz", "রোজ কোয়ার্টজ"),
    AURORA_PINE("aurora_pine", "Aurora Pine", "অরোরা পাইন");

    companion object {
        fun fromCode(code: String?): WidgetThemeMode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: LAVENDER_PAPER
    }
}

enum class WidgetType(
    val key: String,
    val labelEn: String,
    val labelBn: String
) {
    ROUTINE("routine", "Routine", "রুটিন"),
    NOTICE("notice", "Notices", "নোটিশ"),
    STUDY("study", "Exams", "পরীক্ষা"),
    COMBINED("combined", "Master Hub", "মাস্টার হাব"),
    CALENDAR("calendar", "Calendar", "ক্যালেন্ডার"),
    MINI_BAR("mini_bar", "Mini Bar", "মিনি বার")
}

data class UserPreferences(
    val academicYear: AcademicYear = AcademicYear.FIRST,
    val academicSession: String = DEFAULT_SESSION,
    val showPracticalSeparately: Boolean = true,
    val showTeacherAndRoom: Boolean = true,
    val importantNoticesOnly: Boolean = false,
    val autoSyncEnabled: Boolean = true,
    val syncIntervalHours: Int = 2,
    val compactWidgetMode: Boolean = false,
    val widgetTheme: WidgetThemeMode = WidgetThemeMode.LAVENDER_PAPER,
    val widgetOpacity: Float = 0.96f,
    val liveClassNotificationEnabled: Boolean = false,
    val autoExamModeEnabled: Boolean = true,
    val widgetThemeOverrides: Map<WidgetType, WidgetThemeMode> = emptyMap(),
    val appIconStyleCode: String = "default",
    val notifyUrgentNotices: Boolean = true,
    val notifyGeneralNotices: Boolean = true,
    val notifyExamUpdates: Boolean = true,
    val notifyBloodRequests: Boolean = true,
    val classReminderMinutes: Int = 0,
    val examReminder3hEnabled: Boolean = false,
    val examReminder1dEnabled: Boolean = false,
    val autoDndEnabled: Boolean = false,
    val autoDndMode: String = DND_MODE_VIBRATE
) {
    fun themeFor(widgetType: WidgetType): WidgetThemeMode =
        widgetThemeOverrides[widgetType] ?: widgetTheme

    companion object {
        const val DEFAULT_SESSION = "2024-25"
        const val DND_MODE_VIBRATE = "vibrate"
        const val DND_MODE_SILENT = "silent"
        val AVAILABLE_SESSIONS = listOf("2025-26", "2024-25", "2023-24", "2022-23", "2021-22", "2020-21", "All")
        val SYNC_INTERVAL_OPTIONS = listOf(2, 6, 12, 24)
        val CLASS_REMINDER_OPTIONS = listOf(0, 5, 10, 15)
    }
}

sealed class SyncOutcome {
    data class Success(val syncedCount: Int, val timestampMs: Long) : SyncOutcome()
    data class Unconfigured(val reason: String) : SyncOutcome()
    data class Offline(val reason: String) : SyncOutcome()
    data class Error(val message: String, val isRetryable: Boolean = true) : SyncOutcome()
}

enum class Sha256Status {
    NOT_PROVIDED,
    VERIFIED,
    MISMATCH,
    UNAVAILABLE
}

sealed class AppUpdateDownloadState {
    data object Idle : AppUpdateDownloadState()
    data class Downloading(
        val downloadId: Long,
        val bytesDownloaded: Long,
        val totalBytes: Long,
        val progressPercent: Int,
        val versionName: String
    ) : AppUpdateDownloadState()
    data class Completed(
        val downloadId: Long,
        val fileName: String,
        val versionName: String,
        val sha256Status: Sha256Status = Sha256Status.NOT_PROVIDED,
        val localApkPath: String = "",
        val targetVersionCode: Int = 0
    ) : AppUpdateDownloadState()
    data class Failed(
        val message: String,
        val versionName: String,
        val apkUrl: String
    ) : AppUpdateDownloadState()
}

sealed class UpdateCheckResult {
    data object Idle : UpdateCheckResult()
    data object Checking : UpdateCheckResult()
    data object NotConfigured : UpdateCheckResult()
    data class UpToDate(
        val currentVersionName: String,
        val checkedAtEpochMs: Long = 0L
    ) : UpdateCheckResult()
    data class UpdateAvailable(
        val latestVersionName: String,
        val latestVersionCode: Int,
        val apkUrl: String,
        val releaseNotes: String,
        val forceUpdate: Boolean = false,
        val releasePageUrl: String = "",
        val fileSizeBytes: Long = 0L,
        val sha256: String = "",
        val publishedAt: String = "",
        val isTrustedHost: Boolean = true,
        val checkedAtEpochMs: Long = 0L
    ) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

// Question Papers domain models (synced from exact Supabase tables)
data class QuestionSessionItem(
    val id: String,
    val sessionName: String,
    val slug: String,
    val departmentName: String = "পদার্থবিজ্ঞান বিভাগ",
    val description: String = "",
    val coverImageUrl: String = "",
    val displayOrder: Int = 0,
    val createdAt: String = ""
)

data class QuestionPaperItem(
    val id: String,
    val sessionId: String,
    val year: Int,
    val examType: String, // incourse_1 | incourse_2 | test | final
    val subjectId: String = "",
    val subjectName: String,
    val subjectCode: String,
    val examDate: String = "", // YYYY-MM-DD
    val imageUrls: List<String> = emptyList(),
    val pdfUrl: String = "",
    val createdAt: String = "",
    val updatedAt: String = ""
) {
    val hasContent: Boolean get() = imageUrls.isNotEmpty() || pdfUrl.isNotBlank()
}

data class QuestionPaperSubjectItem(
    val id: String,
    val subjectName: String,
    val subjectCode: String,
    val year: Int = 1,
    val yearGroup: String = "1st Year",
    val marks: String = "100",
    val credits: String = "4"
)

data class QuestionExcludedSubjectItem(
    val id: String,
    val sessionId: String = "",
    val sessionSlug: String = "",
    val year: Int = 1,
    val examType: String = "",
    val subjectId: String = "",
    val subjectCode: String = "",
    val subjectName: String = ""
)

// Practical Info schema models (matches data/practicalInfoData.ts)
data class PracticalImageItem(
    val id: String,
    val title: String,
    val category: String, // marks | sample_question | experiments | topics
    val categoryLabel: String,
    val imageUrl: String,
    val description: String = "",
    val pageNumber: Int? = null
)

data class PracticalPdfResourceItem(
    val id: String,
    val title: String,
    val description: String,
    val categoryLabel: String,
    val url: String
)

data class PracticalMarksBreakdownItem(
    val label: String,
    val marks: Int,
    val description: String
)

data class PracticalSubjectItem(
    val id: String,
    val name: String,
    val nameEn: String,
    val slug: String,
    val subjectCode: String = "",
    val credits: String = "",
    val totalMarks: Int = 100,
    val duration: String = "",
    val marksBreakdown: List<PracticalMarksBreakdownItem> = emptyList(),
    val syllabusTopics: List<String> = emptyList(),
    val timingHeading: String = "",
    val timingBody: String = "",
    val hasSessionGuide: Boolean = false,
    val images: List<PracticalImageItem> = emptyList(),
    val pdfResources: List<PracticalPdfResourceItem> = emptyList(),
    val faqs: List<Pair<String, String>> = emptyList(),
    val subjectIndexUrl: String = ""
)

data class PracticalYearItem(
    val key: String,
    val slug: String,
    val labelBn: String,
    val labelEn: String,
    val academicLevel: String,
    val subjects: List<PracticalSubjectItem> = emptyList()
)

// Campus Map & Location domain models
enum class CampusLocationCategory(val code: String, val labelBn: String) {
    ACADEMIC("academic", "একাডেমিক ভবন"),
    ADMIN("admin", "প্রশাসনিক ভবন"),
    FACILITY("facility", "সুযোগ-সুবিধা"),
    LANDMARK("landmark", "দর্শনীয় স্থান");

    companion object {
        fun fromCode(raw: String?): CampusLocationCategory = when (raw?.trim()?.lowercase()) {
            "academic" -> ACADEMIC
            "admin", "administrative" -> ADMIN
            "facility", "facilities" -> FACILITY
            "landmark" -> LANDMARK
            else -> LANDMARK
        }
    }
}

data class CampusLocationItem(
    val id: String,
    val name: String,
    val category: CampusLocationCategory,
    val latitude: Double,
    val longitude: Double,
    val description: String = "",
    val iconName: String = "",
    val orderIndex: Int = 0
)

object DefaultCampusLocations {
    const val CENTER_LATITUDE = 24.8457269
    const val CENTER_LONGITUDE = 89.3573018

    val items: List<CampusLocationItem> = listOf(
        CampusLocationItem(
            id = "admin",
            name = "প্রশাসনিক ভবন",
            category = CampusLocationCategory.ADMIN,
            latitude = 24.8459261,
            longitude = 89.3571667,
            description = "অধ্যক্ষ ও উপাধ্যক্ষের কার্যালয় এবং কেন্দ্রীয় প্রশাসনিক শাখা।",
            iconName = "building",
            orderIndex = 1
        ),
        CampusLocationItem(
            id = "physics",
            name = "পদার্থবিজ্ঞান বিভাগ",
            category = CampusLocationCategory.ACADEMIC,
            latitude = 24.8460503,
            longitude = 89.3572924,
            description = "বিজ্ঞান ভবনে অবস্থিত পদার্থবিজ্ঞান বিভাগ, সেমিনার ও ল্যাবরেটরি।",
            iconName = "atom",
            orderIndex = 2
        ),
        CampusLocationItem(
            id = "science",
            name = "বিজ্ঞান ভবন",
            category = CampusLocationCategory.ACADEMIC,
            latitude = 24.8455643,
            longitude = 89.3563329,
            description = "বিজ্ঞান অনুষদের প্রধান একাডেমিক ও পরীক্ষাগার ভবন।",
            iconName = "flask",
            orderIndex = 3
        ),
        CampusLocationItem(
            id = "main-gate",
            name = "প্রধান ফটক",
            category = CampusLocationCategory.LANDMARK,
            latitude = 24.8451296,
            longitude = 89.3576924,
            description = "সরকারি আজিজুল হক কলেজ নিউ ক্যাম্পাসের প্রধান প্রবেশদ্বার।",
            iconName = "gate",
            orderIndex = 4
        )
    )
}

// College Leadership & Welcome Messages domain models
data class LeadershipProfileItem(
    val id: String,
    val name: String,
    val designation: String,
    val imageUrl: String = "",
    val phone: String = "",
    val facebookLink: String = "",
    val message: String = "",
    val videoUrl: String = "",
    val sortOrder: Int = 0
) {
    val shortRoleLabel: String
        get() = when {
            designation.contains("উপাধ্যক্ষ") -> "উপাধ্যক্ষ"
            designation.contains("বিভাগীয় প্রধান") || designation.contains("বিভাগীয় প্রধান") -> "বিভাগীয় প্রধান"
            designation.contains("অধ্যক্ষ") -> "অধ্যক্ষ"
            else -> "নেতৃত্ব"
        }

    val messageTitleLabel: String
        get() = when {
            designation.contains("উপাধ্যক্ষ") -> "উপাধ্যক্ষের বাণী"
            designation.contains("বিভাগীয় প্রধান") || designation.contains("বিভাগীয় প্রধান") -> "বিভাগীয় প্রধানের বাণী"
            designation.contains("অধ্যক্ষ") -> "অধ্যক্ষের বাণী"
            else -> "শুভেচ্ছা বার্তা"
        }
}

object DefaultLeadership {
    val items: List<LeadershipProfileItem> = listOf(
        LeadershipProfileItem(
            id = "1",
            name = "প্রফেসর মোহাঃ হাবিবুর রহমান",
            designation = "অধ্যক্ষ, সরকারি আজিজুল হক কলেজ, বগুড়া",
            imageUrl = "",
            phone = "01711000001",
            facebookLink = "https://www.facebook.com/share/1KN4XaswkH/",
            message = "সরকারি আজিজুল হক কলেজ উত্তরবঙ্গের অন্যতম প্রাচীন ও ঐতিহ্যবাহী শ্রেষ্ঠ বিদ্যাপীঠ। পদার্থবিজ্ঞান বিভাগের শিক্ষার্থীদের আধুনিক বিজ্ঞান, তথ্যপ্রযুক্তি ও গবেষণামুখী প্রায়োগিক শিক্ষায় দক্ষ মানবসম্পদ হিসেবে গড়ে তোলাই আমাদের মূল লক্ষ্য। জ্ঞানের আলোয় উদ্ভাসিত হোক প্রতিটি শিক্ষার্থীর উজ্জ্বল ভবিষ্যৎ।",
            sortOrder = 1
        ),
        LeadershipProfileItem(
            id = "2",
            name = "প্রফেসর শামীম আহসান",
            designation = "উপাধ্যক্ষ, সরকারি আজিজুল হক কলেজ, বগুড়া",
            imageUrl = "",
            phone = "01712000002",
            facebookLink = "https://www.facebook.com/share/1KN4XaswkH/",
            message = "নিয়মানুবর্তিতা, নৈতিকতা এবং অনুসন্ধিৎসু বৈজ্ঞানিক দৃষ্টিভঙ্গি একজন আদর্শ শিক্ষার্থীর সবচেয়ে বড় সম্পদ। পদার্থবিজ্ঞান বিভাগ একাডেমিক ধারাবাহিকতা রক্ষা এবং গবেষণাবান্ধব পরিবেশ সমুন্নত রাখতে নিরলসভাবে কাজ করে যাচ্ছে।",
            sortOrder = 2
        ),
        LeadershipProfileItem(
            id = "3",
            name = "ড. মোঃ রফিকুল ইসলাম",
            designation = "বিভাগীয় প্রধান ও অধ্যাপক, পদার্থবিজ্ঞান বিভাগ",
            imageUrl = "",
            phone = "01713000003",
            facebookLink = "https://www.facebook.com/share/1CVLtimcPt/",
            message = "পদার্থবিজ্ঞান শুধু একটি প্রাতিষ্ঠানিক পাঠ্যবিষয় নয়, এটি প্রকৃতি ও মহাবিশ্বের অন্তর্নিহিত রহস্য উন্মোচনের বিজ্ঞান। আমাদের শ্রেণিকক্ষ ও অত্যাধুনিক ল্যাব শিক্ষার্থীদের উন্মুক্ত চিন্তার সুযোগ করে দেয়। বিজ্ঞানমনস্ক জাতি গঠনে আমরা বদ্ধপরিকর।",
            sortOrder = 3
        )
    )
}

// Daily Science Quote domain models
data class PhysicsQuoteItem(
    val id: String,
    val quoteTextEn: String,
    val quoteTextBn: String,
    val authorName: String,
    val authorImageUrl: String = "",
    val createdAt: String = ""
)

object DailyQuoteLogic {
    private val DHAKA_ZONE = java.time.ZoneId.of("Asia/Dhaka")

    /**
     * Picks the deterministic quote index for today in Asia/Dhaka timezone:
     * abs(dayOfYear) % listSize
     */
    fun indexForDate(
        listSize: Int,
        date: java.time.LocalDate = java.time.LocalDate.now(DHAKA_ZONE)
    ): Int {
        if (listSize <= 0) return 0
        return kotlin.math.abs(date.dayOfYear) % listSize
    }

    /**
     * Cleans known corrupted characters from legacy quote entries (e.g. Cyrillic typo).
     */
    fun sanitizeQuoteText(raw: String): String = raw
        .replace("চিন্তাভাবны", "চিন্তাভাবনা")
        .trim()
}

object DefaultPhysicsQuotes {
    val items: List<PhysicsQuoteItem> = listOf(
        PhysicsQuoteItem(
            id = "fq_1",
            quoteTextEn = "Imagination is more important than knowledge. Knowledge is limited. Imagination encircles the world.",
            quoteTextBn = "কল্পনা জ্ঞানের চেয়েও বেশি গুরুত্বপূর্ণ। জ্ঞানের একটি সীমা আছে, কিন্তু কল্পনা পুরো মহাবিশ্বকে ধারণ করতে পারে।",
            authorName = "আলবার্ট আইনস্টাইন (Albert Einstein)"
        ),
        PhysicsQuoteItem(
            id = "fq_2",
            quoteTextEn = "What we know is a drop, what we don't know is an ocean.",
            quoteTextBn = "আমরা যা জানি তা এক ফোঁটা পানির মতো, আর যা জানি না তা অতল সমুদ্রের মতো বিশাল।",
            authorName = "স্যার আইজ্যাক নিউটন (Sir Isaac Newton)"
        ),
        PhysicsQuoteItem(
            id = "fq_3",
            quoteTextEn = "Nothing in life is to be feared, it is only to be understood. Now is the time to understand more, so that we may fear less.",
            quoteTextBn = "জীবনের কোনো কিছুকেই ভয় পাওয়ার দরকার নেই, কেবল বোঝার চেষ্টা করা প্রয়োজন। এখন আরও জানার সময়, যাতে আমাদের ভীতি কমে যায়।",
            authorName = "মেরি কুরি (Marie Curie)"
        ),
        PhysicsQuoteItem(
            id = "fq_4",
            quoteTextEn = "Look up at the stars and not down at your feet. Try to make sense of what you see, and wonder about what makes the universe exist.",
            quoteTextBn = "পায়ের দিকে নয়, আকাশের নক্ষত্রগুলোর দিকে তাকাও। যা দেখছ তা বোঝার চেষ্টা করো এবং ভাবো কী এই মহাবিশ্বকে অস্তিত্বশীল রেখেছে।",
            authorName = "স্টিফেন হকিং (Stephen Hawking)"
        ),
        PhysicsQuoteItem(
            id = "fq_5",
            quoteTextEn = "Nature uses only the longest threads to weave her patterns, so each small piece of her fabric reveals the organization of the entire tapestry.",
            quoteTextBn = "প্রকৃতি তার সৃষ্টির নিদর্শন বুনতে দীর্ঘতম সূত্রগুলো ব্যবহার করে, যাতে তার ক্ষুদ্রতম অংশটিও পুরো মহাবিশ্বের নিয়ম প্রকাশ করে।",
            authorName = "রিচার্ড ফাইনম্যান (Richard Feynman)"
        ),
        PhysicsQuoteItem(
            id = "fq_6",
            quoteTextEn = "An expert is a person who has made all the mistakes that can be made in a very narrow field.",
            quoteTextBn = "বিশেষজ্ঞ হলেন সেই ব্যক্তি, যিনি একটি নির্দিষ্ট ক্ষেত্রে সম্ভাব্য সব ভুল করে ফেলেছেন এবং তা থেকে শিক্ষা নিয়েছেন।",
            authorName = "নিলস বোর (Niels Bohr)"
        ),
        PhysicsQuoteItem(
            id = "fq_7",
            quoteTextEn = "The true aim of science is to understand nature and continue the search for truth for the welfare of humanity.",
            quoteTextBn = "বিজ্ঞানের আসল উদ্দেশ্য হলো প্রকৃতিকে বোঝা এবং মানুষের কল্যাণে সত্যের অনুসন্ধান অব্যাহত রাখা।",
            authorName = "সত্যেন্দ্রনাথ বসু (Satyendra Nath Bose)"
        )
    )
}



