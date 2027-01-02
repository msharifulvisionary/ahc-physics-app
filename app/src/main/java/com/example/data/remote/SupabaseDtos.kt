package com.example.data.remote

import com.squareup.moshi.FromJson
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.JsonQualifier
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.Moshi
import com.squareup.moshi.ToJson

/**
 * Allows Moshi to read either JSON numeric IDs (BIGINT/SERIAL PKs in older tables)
 * or JSON string IDs (UUID PKs in newer tables) safely into a String.
 */
@Target(
    AnnotationTarget.PROPERTY,
    AnnotationTarget.VALUE_PARAMETER,
    AnnotationTarget.FUNCTION
)
@Retention(AnnotationRetention.RUNTIME)
@JsonQualifier
annotation class FlexibleId

class FlexibleIdAdapter {
    @FromJson
    @FlexibleId
    fun fromJson(reader: JsonReader): String {
        return when (reader.peek()) {
            JsonReader.Token.STRING, JsonReader.Token.NUMBER -> reader.nextString()
            JsonReader.Token.NULL -> {
                reader.nextNull<Unit>()
                ""
            }
            else -> {
                reader.skipValue()
                ""
            }
        }
    }

    @ToJson
    fun toJson(writer: JsonWriter, @FlexibleId value: String) {
        writer.value(value)
    }
}

/**
 * Safely captures arbitrary JSON columns (JSON object, JSON array, or stringified JSON)
 * as a serialized JSON string without crashing Moshi.
 */
@Target(
    AnnotationTarget.PROPERTY,
    AnnotationTarget.VALUE_PARAMETER,
    AnnotationTarget.FUNCTION
)
@Retention(AnnotationRetention.RUNTIME)
@JsonQualifier
annotation class RawJsonString

class RawJsonStringAdapter {
    private val rawAdapter by lazy { Moshi.Builder().build().adapter(Any::class.java) }

    @FromJson
    @RawJsonString
    fun fromJson(reader: JsonReader): String {
        return when (reader.peek()) {
            JsonReader.Token.NULL -> {
                reader.nextNull<Unit>()
                ""
            }
            JsonReader.Token.STRING -> reader.nextString()
            JsonReader.Token.BEGIN_OBJECT, JsonReader.Token.BEGIN_ARRAY -> {
                val value = reader.readJsonValue()
                if (value != null) rawAdapter.toJson(value) else ""
            }
            else -> {
                reader.skipValue()
                ""
            }
        }
    }

    @ToJson
    fun toJson(writer: JsonWriter, @RawJsonString value: String) {
        writer.value(value)
    }
}

/**
 * Exact Supabase table DTOs verified against AHC Physics website codebase.
 */
@JsonClass(generateAdapter = false)
data class ClassRoutineRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "year_group") val yearGroup: String? = null,
    @Json(name = "day_name") val dayName: String? = null,
    @Json(name = "start_time") val startTime: String? = null,
    @Json(name = "end_time") val endTime: String? = null,
    @Json(name = "subject_name") val subjectName: String? = null,
    @Json(name = "teacher_name") val teacherName: String? = null,
    @Json(name = "teacher_image_url") val teacherImageUrl: String? = null
)

@JsonClass(generateAdapter = false)
data class NoticeRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "title") val title: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "date") val date: String? = null,
    @Json(name = "download_link") val downloadLink: String? = null,
    @Json(name = "slug") val slug: String? = null,
    @Json(name = "display_order") val displayOrder: Int? = 0,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = false)
data class NewsRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "title") val title: String? = null,
    @Json(name = "slug") val slug: String? = null,
    @Json(name = "excerpt") val excerpt: String? = null,
    @Json(name = "content") val content: String? = null,
    @Json(name = "thumbnail_url") val thumbnailUrl: String? = null,
    @Json(name = "category") val category: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "read_time") val readTime: String? = null,
    @Json(name = "author_name") val authorName: String? = null,
    @Json(name = "author_avatar") val authorAvatar: String? = null,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = false)
data class NoteRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "title") val title: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "date") val date: String? = null,
    @Json(name = "download_link") val downloadLink: String? = null,
    @Json(name = "slug") val slug: String? = null,
    @Json(name = "display_order") val displayOrder: Int? = 0,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = false)
data class ExamRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "exam_name") val examName: String? = null,
    @Json(name = "slug") val slug: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = false)
data class ExamSubjectRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @FlexibleId @Json(name = "exam_id") val examId: String = "",
    @Json(name = "subject_name") val subjectName: String? = null,
    @Json(name = "subject_code") val subjectCode: String? = null,
    @Json(name = "subject_type") val subjectType: String? = null,
    @Json(name = "exam_date") val examDate: String? = null,
    @Json(name = "exam_day") val examDay: String? = null,
    @Json(name = "start_time") val startTime: String? = null,
    @Json(name = "end_time") val endTime: String? = null,
    @Json(name = "duration_minutes") val durationMinutes: Int? = 0,
    @Json(name = "room_no") val roomNo: String? = null,
    @Json(name = "full_marks") val fullMarks: String? = null,
    @RawJsonString @Json(name = "syllabus") val syllabus: String = "",
    @Json(name = "slug") val slug: String? = null,
    @Json(name = "display_order") val displayOrder: Int? = 0
)

@JsonClass(generateAdapter = false)
data class ExamGalleryRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @FlexibleId @Json(name = "exam_id") val examId: String = "",
    @Json(name = "title") val title: String? = null,
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = false)
data class SyllabusSubjectRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "year_group") val yearGroup: String? = null,
    @Json(name = "subject_name") val subjectName: String? = null,
    @Json(name = "index_link") val indexLink: String? = null,
    @Json(name = "syllabus_image_url") val syllabusImageUrl: String? = null,
    @RawJsonString @Json(name = "chapters_data") val chaptersData: String = ""
)

@JsonClass(generateAdapter = false)
data class TeacherRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "name") val name: String? = null,
    @Json(name = "designation") val designation: String? = null,
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "mobile") val mobile: String? = null,
    @Json(name = "facebook_link") val facebookLink: String? = null,
    @Json(name = "education") val education: String? = null,
    @Json(name = "slug") val slug: String? = null,
    @Json(name = "display_order") val displayOrder: Int? = 0,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = false)
data class StaffRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "name") val name: String? = null,
    @Json(name = "designation") val designation: String? = null,
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "mobile") val mobile: String? = null,
    @Json(name = "facebook_link") val facebookLink: String? = null,
    @Json(name = "slug") val slug: String? = null,
    @Json(name = "display_order") val displayOrder: Int? = 0,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = false)
data class BookImageRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "year_group") val yearGroup: String? = null,
    @Json(name = "title") val title: String? = null,
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "display_order") val displayOrder: Int? = 0,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = false)
data class SubjectRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "year_group") val yearGroup: String? = null,
    @Json(name = "year") val year: Int? = 1,
    @Json(name = "subject_name") val subjectName: String? = null,
    @Json(name = "subject_code") val subjectCode: String? = null,
    @Json(name = "marks") val marks: String? = null,
    @Json(name = "credits") val credits: String? = null,
    @Json(name = "attendance_required") val attendanceRequired: Boolean? = true,
    @Json(name = "final_exam_marks") val finalExamMarks: String? = null,
    @Json(name = "final_exam_duration") val finalExamDuration: String? = null,
    @Json(name = "final_exam_questions") val finalExamQuestions: String? = null,
    @Json(name = "continuous_marks") val continuousMarks: String? = null,
    @Json(name = "assignment_marks") val assignmentMarks: String? = null,
    @Json(name = "attendance_marks") val attendanceMarks: String? = null,
    @Json(name = "incourse_marks") val incourseMarks: String? = null,
    @Json(name = "display_order") val displayOrder: Int? = 0,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = false)
data class SiteSettingRowDto(
    @Json(name = "key") val key: String? = null,
    @Json(name = "value") val value: String? = null
)

@JsonClass(generateAdapter = true)
data class AppUpdateManifestDto(
    @Json(name = "latestVersionCode") val latestVersionCode: Int = 0,
    @Json(name = "latestVersionName") val latestVersionName: String = "",
    @Json(name = "downloadUrl") val downloadUrl: String = "",
    @Json(name = "releasePageUrl") val releasePageUrl: String = "",
    @Json(name = "releaseNotes") val releaseNotes: String = "",
    @Json(name = "forceUpdate") val forceUpdate: Boolean = false,
    @Json(name = "fileSizeBytes") val fileSizeBytes: Long = 0L,
    @Json(name = "sha256") val sha256: String = "",
    @Json(name = "publishedAt") val publishedAt: String = ""
)

@JsonClass(generateAdapter = false)
data class ScrollingTextRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "text") val text: String? = null,
    @Json(name = "link") val link: String? = null,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = false)
data class ImageSlideRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "title") val title: String? = null,
    @Json(name = "display_order") val displayOrder: Int? = 0,
    @Json(name = "video_url") val videoUrl: String? = null,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = false)
data class HolidayRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "title") val title: String? = null,
    @Json(name = "start_date") val startDate: String? = null,
    @Json(name = "end_date") val endDate: String? = null,
    @Json(name = "start_time") val startTime: String? = null,
    @Json(name = "end_time") val endTime: String? = null
)

@JsonClass(generateAdapter = false)
data class OpenMeteoCurrentDto(
    @Json(name = "temperature_2m") val temperature2m: Double? = null,
    @Json(name = "weather_code") val weatherCode: Int? = null,
    @Json(name = "wind_speed_10m") val windSpeed10m: Double? = null
)

@JsonClass(generateAdapter = false)
data class OpenMeteoDailyDto(
    @Json(name = "sunrise") val sunrise: List<String>? = null,
    @Json(name = "sunset") val sunset: List<String>? = null
)

@JsonClass(generateAdapter = false)
data class OpenMeteoResponseDto(
    @Json(name = "current") val current: OpenMeteoCurrentDto? = null,
    @Json(name = "daily") val daily: OpenMeteoDailyDto? = null
)

// Google Calendar API (Bangladesh public holidays)
@JsonClass(generateAdapter = false)
data class GoogleCalendarDateDto(
    @Json(name = "date") val date: String? = null,
    @Json(name = "dateTime") val dateTime: String? = null
)

@JsonClass(generateAdapter = false)
data class GoogleCalendarEventItemDto(
    @Json(name = "id") val id: String? = null,
    @Json(name = "summary") val summary: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "start") val start: GoogleCalendarDateDto? = null,
    @Json(name = "end") val end: GoogleCalendarDateDto? = null
)

@JsonClass(generateAdapter = false)
data class GoogleCalendarEventsResponseDto(
    @Json(name = "items") val items: List<GoogleCalendarEventItemDto>? = null
)

// Question Papers Supabase tables
@JsonClass(generateAdapter = false)
data class QuestionSessionRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "name") val name: String? = null,
    @Json(name = "slug") val slug: String? = null,
    @Json(name = "department") val department: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "cover_image") val coverImage: String? = null,
    @Json(name = "display_order") val displayOrder: Int? = 0,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = false)
data class QuestionPaperRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @FlexibleId @Json(name = "session_id") val sessionId: String = "",
    @Json(name = "year") val year: Int? = 1,
    @Json(name = "exam_type") val examType: String? = null,
    @FlexibleId @Json(name = "subject_id") val subjectId: String = "",
    @Json(name = "subject_name") val subjectName: String? = null,
    @Json(name = "subject_code") val subjectCode: String? = null,
    @Json(name = "exam_date") val examDate: String? = null,
    @RawJsonString @Json(name = "image_urls") val imageUrlsJson: String = "",
    @Json(name = "pdf_url") val pdfUrl: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "updated_at") val updatedAt: String? = null
)

@JsonClass(generateAdapter = false)
data class QuestionPaperSubjectRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "subject_name") val subjectName: String? = null,
    @Json(name = "subject_code") val subjectCode: String? = null,
    @Json(name = "year") val year: Int? = 1,
    @Json(name = "year_group") val yearGroup: String? = null,
    @Json(name = "marks") val marks: String? = null,
    @Json(name = "credits") val credits: String? = null,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = false)
data class QuestionExcludedSubjectRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @FlexibleId @Json(name = "session_id") val sessionId: String = "",
    @Json(name = "session_slug") val sessionSlug: String? = null,
    @Json(name = "year") val year: Int? = 1,
    @Json(name = "exam_type") val examType: String? = null,
    @FlexibleId @Json(name = "subject_id") val subjectId: String = "",
    @Json(name = "subject_code") val subjectCode: String? = null,
    @Json(name = "subject_name") val subjectName: String? = null,
    @Json(name = "created_at") val createdAt: String? = null
)

// Campus Map Locations Supabase table
@JsonClass(generateAdapter = false)
data class CampusLocationRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "name") val name: String? = null,
    @Json(name = "category") val category: String? = null,
    @Json(name = "latitude") val latitude: Double? = null,
    @Json(name = "longitude") val longitude: Double? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "icon_name") val iconName: String? = null,
    @Json(name = "order_index") val orderIndex: Int? = 0
)

// College Leadership & Welcome Messages Supabase table
@JsonClass(generateAdapter = false)
data class LeadershipRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "name") val name: String? = null,
    @Json(name = "designation") val designation: String? = null,
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "phone") val phone: String? = null,
    @Json(name = "facebook_link") val facebookLink: String? = null,
    @Json(name = "message") val message: String? = null,
    @Json(name = "video_url") val videoUrl: String? = null
)

// Daily Science Quotes Supabase table
@JsonClass(generateAdapter = false)
data class PhysicsQuoteRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "quote_text") val quoteText: String? = null,
    @Json(name = "quote_text_bn") val quoteTextBn: String? = null,
    @Json(name = "author_name") val authorName: String? = null,
    @Json(name = "author_image_url") val authorImageUrl: String? = null,
    @Json(name = "created_at") val createdAt: String? = null
)

// Blood Search read-only DTOs (explicitly excludes password & base64 certificate_url)
@JsonClass(generateAdapter = false)
data class StudentDonorRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "roll") val roll: String? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "session") val session: String? = null,
    @Json(name = "current_year") val currentYear: Int? = 0,
    @Json(name = "mobile") val mobile: String? = null,
    @Json(name = "blood_group") val bloodGroup: String? = null,
    @Json(name = "availability_status") val availabilityStatus: String? = null,
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "address_present") val addressPresent: String? = null,
    @Json(name = "address_perm") val addressPerm: String? = null,
    @Json(name = "last_donation_date") val lastDonationDate: String? = null,
    @Json(name = "total_donations") val totalDonations: Int? = 0,
    @Json(name = "willing_to_donate") val willingToDonate: Boolean? = true,
    @Json(name = "hide_phone") val hidePhone: Boolean? = false
)

@JsonClass(generateAdapter = false)
data class BloodBannerSlideRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "title") val title: String? = null,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = false)
data class BloodCampaignRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "title") val title: String? = null,
    @Json(name = "start_date") val startDate: String? = null,
    @Json(name = "end_date") val endDate: String? = null,
    @Json(name = "is_active") val isActive: Boolean? = true,
    @Json(name = "description") val description: String? = null,
    @RawJsonString @Json(name = "prize_images") val prizeImagesJson: String = "",
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = false)
data class BloodDonationRowDto(
    @FlexibleId @Json(name = "id") val id: String = "",
    @Json(name = "student_roll") val studentRoll: String? = null,
    @Json(name = "student_name") val studentName: String? = null,
    @Json(name = "student_session") val studentSession: String? = null,
    @Json(name = "donation_date") val donationDate: String? = null,
    @Json(name = "location") val location: String? = null,
    @Json(name = "status") val status: String? = null,
    @FlexibleId @Json(name = "campaign_id") val campaignId: String = "",
    @Json(name = "created_at") val createdAt: String? = null
)

// Student Portal RPC DTOs (App-only bd_* Supabase schema)
@JsonClass(generateAdapter = true)
data class BdRegisterRequestDto(
    @Json(name = "p_full_name") val fullName: String,
    @Json(name = "p_academic_session") val academicSession: String,
    @Json(name = "p_academic_year") val academicYear: String,
    @Json(name = "p_roll_number") val rollNumber: String,
    @Json(name = "p_registration_number") val registrationNumber: String,
    @Json(name = "p_username") val username: String,
    @Json(name = "p_password") val password: String,
    @Json(name = "p_device_label") val deviceLabel: String = "android"
)

@JsonClass(generateAdapter = true)
data class BdLoginRequestDto(
    @Json(name = "p_identifier") val identifier: String,
    @Json(name = "p_password") val password: String,
    @Json(name = "p_device_label") val deviceLabel: String = "android"
)

@JsonClass(generateAdapter = true)
data class BdSessionTokenRequestDto(
    @Json(name = "p_session_token") val sessionToken: String
)

@JsonClass(generateAdapter = true)
data class BdUpdateProfileRequestDto(
    @Json(name = "p_session_token") val sessionToken: String,
    @Json(name = "p_full_name") val fullName: String,
    @Json(name = "p_academic_session") val academicSession: String,
    @Json(name = "p_academic_year") val academicYear: String,
    @Json(name = "p_roll_number") val rollNumber: String,
    @Json(name = "p_registration_number") val registrationNumber: String
)




