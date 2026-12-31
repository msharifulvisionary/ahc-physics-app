package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.AcademicHoliday
import com.example.domain.model.BookImageItem
import com.example.domain.model.ClassRoutine
import com.example.domain.model.ClassType
import com.example.domain.model.ExamGalleryItem
import com.example.domain.model.ExamGroup
import com.example.domain.model.ExamInfo
import com.example.domain.model.ExamSubjectItem
import com.example.domain.model.HeroSlide
import com.example.domain.model.NewsArticle
import com.example.domain.model.Notice
import com.example.domain.model.NoticeCategory
import com.example.domain.model.ScrollingUpdate
import com.example.domain.model.StudyCategory
import com.example.domain.model.StudyNote
import com.example.domain.model.StudyResource
import com.example.domain.model.SubjectSyllabusItem
import com.example.domain.model.SyllabusChapter
import com.example.domain.model.SyllabusSubjectItem
import com.example.domain.model.SyncMetadata
import com.example.domain.model.SyncStatus
import com.squareup.moshi.Moshi

@Entity(tableName = "class_routines")
data class ClassRoutineEntity(
    @PrimaryKey val id: String,
    val academicYear: String,
    val session: String,
    val dayOfWeek: Int,
    val subjectName: String,
    val subjectCode: String,
    val teacherName: String,
    val roomNumber: String,
    val startTime: String,
    val endTime: String,
    val classType: String,
    val updatedAt: String,
    val teacherImageUrl: String = "",
    val sortOrder: Int = Int.MAX_VALUE
)

@Entity(tableName = "scrolling_updates")
data class ScrollingUpdateEntity(
    @PrimaryKey val id: String,
    val text: String,
    val link: String,
    val createdAt: String
)

@Entity(tableName = "hero_slides")
data class HeroSlideEntity(
    @PrimaryKey val id: String,
    val imageUrl: String,
    val title: String,
    val displayOrder: Int,
    val videoUrl: String,
    val createdAt: String
)

@Entity(tableName = "academic_holidays")
data class AcademicHolidayEntity(
    @PrimaryKey val id: String,
    val title: String,
    val startDate: String,
    val endDate: String,
    val startTime: String,
    val endTime: String
)

@Entity(tableName = "notices")
data class NoticeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val body: String,
    val category: String,
    val publishedAt: String,
    val websiteUrl: String,
    val attachmentUrl: String
)

@Entity(tableName = "exams")
data class ExamInfoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val academicYear: String,
    val session: String,
    val examDateIso: String,
    val description: String,
    val venue: String
)

@Entity(tableName = "exam_groups")
data class ExamGroupEntity(
    @PrimaryKey val id: String,
    val examName: String,
    val slug: String,
    val status: String,
    val imageUrl: String,
    val description: String,
    val createdAt: String
)

@Entity(tableName = "exam_subjects")
data class ExamSubjectEntity(
    @PrimaryKey val id: String,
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

@Entity(tableName = "exam_gallery")
data class ExamGalleryEntity(
    @PrimaryKey val id: String,
    val examId: String,
    val title: String,
    val imageUrl: String,
    val createdAt: String
)

@Entity(tableName = "news_articles")
data class NewsArticleEntity(
    @PrimaryKey val id: String,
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

@Entity(tableName = "study_notes")
data class StudyNoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val date: String,
    val downloadLink: String,
    val slug: String,
    val createdAt: String
)

@Entity(tableName = "syllabus_subjects")
data class SyllabusSubjectEntity(
    @PrimaryKey val id: String,
    val academicYear: String,
    val yearGroupLabel: String,
    val subjectName: String,
    val subjectCode: String,
    val indexLink: String,
    val syllabusImageUrl: String,
    val chaptersDataJson: String
)

@Entity(tableName = "book_images")
data class BookImageEntity(
    @PrimaryKey val id: String,
    val academicYear: String,
    val yearGroupLabel: String,
    val title: String,
    val imageUrl: String,
    val displayOrder: Int
)

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val id: String,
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

@Entity(tableName = "study_resources")
data class StudyResourceEntity(
    @PrimaryKey val id: String,
    val category: String,
    val title: String,
    val academicYear: String,
    val session: String,
    val description: String,
    val authorOrSource: String,
    val resourceUrl: String,
    val updatedAt: String
)

@Entity(tableName = "sync_metadata")
data class SyncMetadataEntity(
    @PrimaryKey val entityKey: String,
    val lastSuccessEpochMs: Long,
    val lastStatus: String,
    val lastMessage: String
)

// Mappers
fun ClassRoutineEntity.toDomain(): ClassRoutine = ClassRoutine(
    id = id,
    academicYear = academicYear,
    session = session,
    dayOfWeek = dayOfWeek,
    subjectName = subjectName,
    subjectCode = subjectCode,
    teacherName = teacherName,
    roomNumber = roomNumber,
    startTime = startTime,
    endTime = endTime,
    classType = ClassType.fromCode(classType),
    updatedAt = updatedAt,
    teacherImageUrl = teacherImageUrl,
    sortOrder = sortOrder
)

fun ClassRoutine.toEntity(): ClassRoutineEntity = ClassRoutineEntity(
    id = id,
    academicYear = academicYear,
    session = session,
    dayOfWeek = dayOfWeek,
    subjectName = subjectName,
    subjectCode = subjectCode,
    teacherName = teacherName,
    roomNumber = roomNumber,
    startTime = startTime,
    endTime = endTime,
    classType = classType.code,
    updatedAt = updatedAt,
    teacherImageUrl = teacherImageUrl,
    sortOrder = sortOrder
)

fun ScrollingUpdateEntity.toDomain(): ScrollingUpdate = ScrollingUpdate(
    id = id,
    text = text,
    link = link,
    createdAt = createdAt
)

fun ScrollingUpdate.toEntity(): ScrollingUpdateEntity = ScrollingUpdateEntity(
    id = id,
    text = text,
    link = link,
    createdAt = createdAt
)

fun HeroSlideEntity.toDomain(): HeroSlide = HeroSlide(
    id = id,
    imageUrl = imageUrl,
    title = title,
    displayOrder = displayOrder,
    videoUrl = videoUrl,
    createdAt = createdAt
)

fun HeroSlide.toEntity(): HeroSlideEntity = HeroSlideEntity(
    id = id,
    imageUrl = imageUrl,
    title = title,
    displayOrder = displayOrder,
    videoUrl = videoUrl,
    createdAt = createdAt
)

fun AcademicHolidayEntity.toDomain(): AcademicHoliday = AcademicHoliday(
    id = id,
    title = title,
    startDate = startDate,
    endDate = endDate,
    startTime = startTime,
    endTime = endTime
)

fun AcademicHoliday.toEntity(): AcademicHolidayEntity = AcademicHolidayEntity(
    id = id,
    title = title,
    startDate = startDate,
    endDate = endDate,
    startTime = startTime,
    endTime = endTime
)

fun NoticeEntity.toDomain(): Notice = Notice(
    id = id,
    title = title,
    summary = summary,
    body = body,
    category = NoticeCategory.fromCode(category),
    publishedAt = publishedAt,
    websiteUrl = websiteUrl,
    attachmentUrl = attachmentUrl
)

fun Notice.toEntity(): NoticeEntity = NoticeEntity(
    id = id,
    title = title,
    summary = summary,
    body = body,
    category = category.code,
    publishedAt = publishedAt,
    websiteUrl = websiteUrl,
    attachmentUrl = attachmentUrl
)

fun ExamInfoEntity.toDomain(): ExamInfo = ExamInfo(
    id = id,
    title = title,
    academicYear = academicYear,
    session = session,
    examDateIso = examDateIso,
    description = description,
    venue = venue
)

fun ExamInfo.toEntity(): ExamInfoEntity = ExamInfoEntity(
    id = id,
    title = title,
    academicYear = academicYear,
    session = session,
    examDateIso = examDateIso,
    description = description,
    venue = venue
)

fun ExamGroupEntity.toDomain(): ExamGroup = ExamGroup(
    id = id,
    examName = examName,
    slug = slug,
    status = status,
    imageUrl = imageUrl,
    description = description,
    createdAt = createdAt
)

fun ExamGroup.toEntity(): ExamGroupEntity = ExamGroupEntity(
    id = id,
    examName = examName,
    slug = slug,
    status = status,
    imageUrl = imageUrl,
    description = description,
    createdAt = createdAt
)

fun ExamSubjectEntity.toDomain(): ExamSubjectItem = ExamSubjectItem(
    id = id,
    examId = examId,
    subjectName = subjectName,
    subjectCode = subjectCode,
    subjectType = subjectType,
    examDate = examDate,
    examDay = examDay,
    startTime = startTime,
    endTime = endTime,
    durationMinutes = durationMinutes,
    roomNo = roomNo,
    fullMarks = fullMarks,
    syllabusJson = syllabusJson,
    slug = slug,
    displayOrder = displayOrder
)

fun ExamSubjectItem.toEntity(): ExamSubjectEntity = ExamSubjectEntity(
    id = id,
    examId = examId,
    subjectName = subjectName,
    subjectCode = subjectCode,
    subjectType = subjectType,
    examDate = examDate,
    examDay = examDay,
    startTime = startTime,
    endTime = endTime,
    durationMinutes = durationMinutes,
    roomNo = roomNo,
    fullMarks = fullMarks,
    syllabusJson = syllabusJson,
    slug = slug,
    displayOrder = displayOrder
)

fun ExamGalleryEntity.toDomain(): ExamGalleryItem = ExamGalleryItem(
    id = id,
    examId = examId,
    title = title,
    imageUrl = imageUrl,
    createdAt = createdAt
)

fun ExamGalleryItem.toEntity(): ExamGalleryEntity = ExamGalleryEntity(
    id = id,
    examId = examId,
    title = title,
    imageUrl = imageUrl,
    createdAt = createdAt
)

fun NewsArticleEntity.toDomain(): NewsArticle = NewsArticle(
    id = id,
    title = title,
    slug = slug,
    excerpt = excerpt,
    content = content,
    thumbnailUrl = thumbnailUrl,
    category = category,
    readTime = readTime,
    authorName = authorName,
    authorAvatar = authorAvatar,
    createdAt = createdAt
)

fun NewsArticle.toEntity(): NewsArticleEntity = NewsArticleEntity(
    id = id,
    title = title,
    slug = slug,
    excerpt = excerpt,
    content = content,
    thumbnailUrl = thumbnailUrl,
    category = category,
    readTime = readTime,
    authorName = authorName,
    authorAvatar = authorAvatar,
    createdAt = createdAt
)

fun StudyNoteEntity.toDomain(): StudyNote = StudyNote(
    id = id,
    title = title,
    description = description,
    date = date,
    downloadLink = downloadLink,
    slug = slug,
    createdAt = createdAt
)

fun StudyNote.toEntity(): StudyNoteEntity = StudyNoteEntity(
    id = id,
    title = title,
    description = description,
    date = date,
    downloadLink = downloadLink,
    slug = slug,
    createdAt = createdAt
)

fun SyllabusSubjectEntity.toDomain(): SyllabusSubjectItem = SyllabusSubjectItem(
    id = id,
    academicYear = academicYear,
    yearGroupLabel = yearGroupLabel,
    subjectName = subjectName,
    subjectCode = subjectCode,
    indexLink = indexLink,
    syllabusImageUrl = syllabusImageUrl,
    chapters = parseChaptersJson(chaptersDataJson)
)

fun SyllabusSubjectItem.toEntity(rawJson: String): SyllabusSubjectEntity = SyllabusSubjectEntity(
    id = id,
    academicYear = academicYear,
    yearGroupLabel = yearGroupLabel,
    subjectName = subjectName,
    subjectCode = subjectCode,
    indexLink = indexLink,
    syllabusImageUrl = syllabusImageUrl,
    chaptersDataJson = rawJson
)

fun BookImageEntity.toDomain(): BookImageItem = BookImageItem(
    id = id,
    academicYear = academicYear,
    yearGroupLabel = yearGroupLabel,
    title = title,
    imageUrl = imageUrl,
    displayOrder = displayOrder
)

fun BookImageItem.toEntity(): BookImageEntity = BookImageEntity(
    id = id,
    academicYear = academicYear,
    yearGroupLabel = yearGroupLabel,
    title = title,
    imageUrl = imageUrl,
    displayOrder = displayOrder
)

fun SubjectEntity.toDomain(): SubjectSyllabusItem = SubjectSyllabusItem(
    id = id,
    academicYear = academicYear,
    yearGroupLabel = yearGroupLabel,
    yearNumber = yearNumber,
    subjectName = subjectName,
    subjectCode = subjectCode,
    marks = marks,
    credits = credits,
    attendanceRequired = attendanceRequired,
    finalExamMarks = finalExamMarks,
    finalExamDuration = finalExamDuration,
    finalExamQuestions = finalExamQuestions,
    continuousMarks = continuousMarks,
    assignmentMarks = assignmentMarks,
    attendanceMarks = attendanceMarks,
    incourseMarks = incourseMarks,
    displayOrder = displayOrder
)

fun SubjectSyllabusItem.toEntity(): SubjectEntity = SubjectEntity(
    id = id,
    academicYear = academicYear,
    yearGroupLabel = yearGroupLabel,
    yearNumber = yearNumber,
    subjectName = subjectName,
    subjectCode = subjectCode,
    marks = marks,
    credits = credits,
    attendanceRequired = attendanceRequired,
    finalExamMarks = finalExamMarks,
    finalExamDuration = finalExamDuration,
    finalExamQuestions = finalExamQuestions,
    continuousMarks = continuousMarks,
    assignmentMarks = assignmentMarks,
    attendanceMarks = attendanceMarks,
    incourseMarks = incourseMarks,
    displayOrder = displayOrder
)

fun StudyResourceEntity.toDomain(): StudyResource = StudyResource(
    id = id,
    category = StudyCategory.fromCode(category),
    title = title,
    academicYear = academicYear,
    session = session,
    description = description,
    authorOrSource = authorOrSource,
    resourceUrl = resourceUrl,
    updatedAt = updatedAt
)

fun StudyResource.toEntity(): StudyResourceEntity = StudyResourceEntity(
    id = id,
    category = category.code,
    title = title,
    academicYear = academicYear,
    session = session,
    description = description,
    authorOrSource = authorOrSource,
    resourceUrl = resourceUrl,
    updatedAt = updatedAt
)

fun SyncMetadataEntity.toDomain(): SyncMetadata = SyncMetadata(
    entityKey = entityKey,
    lastSuccessEpochMs = lastSuccessEpochMs,
    lastStatus = SyncStatus.fromCode(lastStatus),
    lastMessage = lastMessage
)

fun SyncMetadata.toEntity(): SyncMetadataEntity = SyncMetadataEntity(
    entityKey = entityKey,
    lastSuccessEpochMs = lastSuccessEpochMs,
    lastStatus = lastStatus.code,
    lastMessage = lastMessage
)

private val chapterJsonAdapter by lazy {
    Moshi.Builder().build().adapter(Any::class.java)
}

/**
 * Supports both website shapes for `syllabus_subjects.chapters_data`:
 * 1. JSON Object: { "Chapter 1": ["Topic A", "Topic B"] }
 * 2. JSON Array:  [ { "chapter": "Chapter 1", "topics": ["Topic A"] } ]
 */
fun parseChaptersJson(raw: String): List<SyllabusChapter> {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return emptyList()
    val result = mutableListOf<SyllabusChapter>()
    runCatching {
        val parsed = chapterJsonAdapter.fromJson(trimmed)
        when (parsed) {
            is Map<*, *> -> {
                for ((key, value) in parsed) {
                    val chapterName = key?.toString()?.trim().orEmpty()
                    if (chapterName.isEmpty()) continue
                    val topics = extractTopics(value)
                    result += SyllabusChapter(title = chapterName, topics = topics)
                }
            }
            is List<*> -> {
                parsed.forEachIndexed { idx, item ->
                    val obj = item as? Map<*, *> ?: return@forEachIndexed
                    val title = obj["chapter"]?.toString()?.trim().orEmpty()
                        .ifBlank { obj["title"]?.toString()?.trim().orEmpty() }
                        .ifBlank { "Chapter ${idx + 1}" }
                    val topics = extractTopics(obj["topics"])
                    result += SyllabusChapter(title = title, topics = topics)
                }
            }
        }
    }
    return result
}

private fun extractTopics(rawValue: Any?): List<String> = when (rawValue) {
    is List<*> -> rawValue.mapNotNull { it?.toString()?.trim()?.takeIf(String::isNotEmpty) }
    is String -> listOfNotNull(rawValue.trim().takeIf(String::isNotEmpty))
    else -> emptyList()
}
