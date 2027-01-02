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
import com.example.domain.model.GoogleHolidayItem
import com.example.domain.model.HeroSlide
import com.example.domain.model.NewsArticle
import com.example.domain.model.Notice
import com.example.domain.model.NoticeCategory
import com.example.domain.model.QuestionExcludedSubjectItem
import com.example.domain.model.QuestionPaperItem
import com.example.domain.model.QuestionPaperSubjectItem
import com.example.domain.model.QuestionSessionItem
import com.example.domain.model.ScrollingUpdate
import com.example.domain.model.StaffItem
import com.example.domain.model.StudyCategory
import com.example.domain.model.StudyNote
import com.example.domain.model.StudyResource
import com.example.domain.model.SubjectSyllabusItem
import com.example.domain.model.SyllabusChapter
import com.example.domain.model.SyllabusSubjectItem
import com.example.domain.model.SyncMetadata
import com.example.domain.model.SyncStatus
import com.example.domain.model.TeacherItem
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

@Entity(tableName = "teachers")
data class TeacherEntity(
    @PrimaryKey val id: String,
    val name: String,
    val designation: String,
    val department: String,
    val qualification: String,
    val email: String,
    val phone: String,
    val photoUrl: String,
    val facebookLink: String = "",
    val slug: String = "",
    val createdAt: String = "",
    val joiningDate: String,
    val officeRoom: String,
    val displayOrder: Int
)

@Entity(tableName = "staff")
data class StaffEntity(
    @PrimaryKey val id: String,
    val name: String,
    val designation: String,
    val department: String,
    val phone: String,
    val email: String,
    val photoUrl: String,
    val facebookLink: String = "",
    val slug: String = "",
    val createdAt: String = "",
    val joiningDate: String,
    val officeRoom: String,
    val displayOrder: Int
)

@Entity(tableName = "google_holidays")
data class GoogleHolidayEntity(
    @PrimaryKey val id: String,
    val dateIso: String,
    val title: String
)

@Entity(tableName = "question_sessions")
data class QuestionSessionEntity(
    @PrimaryKey val id: String,
    val sessionName: String,
    val slug: String,
    val departmentName: String,
    val description: String,
    val coverImageUrl: String,
    val displayOrder: Int,
    val createdAt: String
)

@Entity(tableName = "question_papers")
data class QuestionPaperEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val year: Int,
    val examType: String,
    val subjectId: String,
    val subjectName: String,
    val subjectCode: String,
    val examDate: String,
    val imageUrlsJson: String,
    val pdfUrl: String,
    val createdAt: String,
    val updatedAt: String
)

@Entity(tableName = "question_paper_subjects")
data class QuestionPaperSubjectEntity(
    @PrimaryKey val id: String,
    val subjectName: String,
    val subjectCode: String,
    val year: Int,
    val yearGroup: String,
    val marks: String,
    val credits: String
)

@Entity(tableName = "question_excluded_subjects")
data class QuestionExcludedSubjectEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val sessionSlug: String,
    val year: Int,
    val examType: String,
    val subjectId: String,
    val subjectCode: String,
    val subjectName: String
)

@Entity(tableName = "campus_locations")
data class CampusLocationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val latitude: Double,
    val longitude: Double,
    val description: String,
    val iconName: String,
    val orderIndex: Int
)

@Entity(tableName = "leadership_profiles")
data class LeadershipProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val designation: String,
    val imageUrl: String,
    val phone: String,
    val facebookLink: String,
    val message: String,
    val videoUrl: String,
    val sortOrder: Int
)

@Entity(tableName = "physics_quotes")
data class PhysicsQuoteEntity(
    @PrimaryKey val id: String,
    val quoteTextEn: String,
    val quoteTextBn: String,
    val authorName: String,
    val authorImageUrl: String,
    val createdAt: String
)

@Entity(tableName = "blood_donors")
data class BloodDonorEntity(
    @PrimaryKey val id: String,
    val roll: String,
    val name: String,
    val session: String,
    val currentYear: Int,
    val mobile: String,
    val bloodGroup: String,
    val availabilityStatus: String,
    val imageUrl: String,
    val addressPresent: String,
    val addressPerm: String,
    val lastDonationDate: String,
    val totalDonations: Int,
    val willingToDonate: Boolean,
    val hidePhone: Boolean
)

@Entity(tableName = "blood_banner_slides")
data class BloodBannerSlideEntity(
    @PrimaryKey val id: String,
    val imageUrl: String,
    val title: String,
    val createdAt: String
)

@Entity(tableName = "blood_campaigns")
data class BloodCampaignEntity(
    @PrimaryKey val id: String,
    val title: String,
    val startDate: String,
    val endDate: String,
    val isActive: Boolean,
    val description: String,
    val prizeImagesJson: String,
    val createdAt: String
)

@Entity(tableName = "blood_donations")
data class BloodDonationEntity(
    @PrimaryKey val id: String,
    val studentRoll: String,
    val studentName: String,
    val studentSession: String,
    val donationDate: String,
    val location: String,
    val status: String,
    val campaignId: String,
    val createdAt: String
)

@Entity(tableName = "bd_student_accounts")
data class StudentLocalAccountEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val academicSession: String,
    val academicYear: String,
    val rollNumber: String,
    val registrationNumber: String,
    val username: String,
    val passwordHash: String = "",
    val passwordSalt: String = "",
    val createdAt: String = "",
    val isCloudSynced: Boolean = false,
    val avatarUrl: String = ""
)

@Entity(tableName = "bd_student_targets")
data class StudentTargetEntity(
    @PrimaryKey val studentId: String,
    val targetExamDateIso: String = "",
    val targetExamTitle: String = "",
    val dailyTopicGoal: Int = 3,
    val weeklyChapterGoal: Int = 2,
    val reminderEnabled: Boolean = false,
    val reminderTime: String = "20:00",
    val pendingSync: Boolean = false
)

@Entity(tableName = "bd_student_topic_progress")
data class StudentTopicProgressEntity(
    @PrimaryKey val rowKey: String,
    val studentId: String,
    val topicKey: String,
    val subjectId: String,
    val chapterIndex: Int,
    val topicIndex: Int,
    val status: String,
    val completedDateIso: String = "",
    val pendingSync: Boolean = false
)

@Entity(tableName = "bd_student_chapter_notes")
data class StudentChapterNoteEntity(
    @PrimaryKey val rowKey: String,
    val studentId: String,
    val chapterKey: String,
    val noteText: String,
    val updatedAtEpochMs: Long = 0L,
    val pendingSync: Boolean = false
)

@Entity(tableName = "bd_student_study_logs")
data class StudentStudyLogEntity(
    @PrimaryKey val rowKey: String,
    val studentId: String,
    val dateIso: String,
    val topicsCompleted: Int = 0,
    val minutesStudied: Int = 0,
    val pendingSync: Boolean = false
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

fun TeacherEntity.toDomain(): TeacherItem = TeacherItem(
    id = id,
    name = name,
    designation = designation,
    department = department,
    qualification = qualification,
    email = email,
    phone = phone,
    photoUrl = photoUrl,
    facebookLink = facebookLink,
    slug = slug,
    createdAt = createdAt,
    joiningDate = joiningDate,
    officeRoom = officeRoom,
    displayOrder = displayOrder
)

fun TeacherItem.toEntity(): TeacherEntity = TeacherEntity(
    id = id,
    name = name,
    designation = designation,
    department = department,
    qualification = qualification,
    email = email,
    phone = phone,
    photoUrl = photoUrl,
    facebookLink = facebookLink,
    slug = slug,
    createdAt = createdAt,
    joiningDate = joiningDate,
    officeRoom = officeRoom,
    displayOrder = displayOrder
)

fun StaffEntity.toDomain(): StaffItem = StaffItem(
    id = id,
    name = name,
    designation = designation,
    department = department,
    phone = phone,
    email = email,
    photoUrl = photoUrl,
    facebookLink = facebookLink,
    slug = slug,
    createdAt = createdAt,
    joiningDate = joiningDate,
    officeRoom = officeRoom,
    displayOrder = displayOrder
)

fun StaffItem.toEntity(): StaffEntity = StaffEntity(
    id = id,
    name = name,
    designation = designation,
    department = department,
    phone = phone,
    email = email,
    photoUrl = photoUrl,
    facebookLink = facebookLink,
    slug = slug,
    createdAt = createdAt,
    joiningDate = joiningDate,
    officeRoom = officeRoom,
    displayOrder = displayOrder
)

fun GoogleHolidayEntity.toDomain(): GoogleHolidayItem = GoogleHolidayItem(
    id = id,
    dateIso = dateIso,
    title = title
)

fun GoogleHolidayItem.toEntity(): GoogleHolidayEntity = GoogleHolidayEntity(
    id = id,
    dateIso = dateIso,
    title = title
)

fun QuestionSessionEntity.toDomain(): QuestionSessionItem = QuestionSessionItem(
    id = id,
    sessionName = sessionName,
    slug = slug,
    departmentName = departmentName,
    description = description,
    coverImageUrl = coverImageUrl,
    displayOrder = displayOrder,
    createdAt = createdAt
)

fun QuestionSessionItem.toEntity(): QuestionSessionEntity = QuestionSessionEntity(
    id = id,
    sessionName = sessionName,
    slug = slug,
    departmentName = departmentName,
    description = description,
    coverImageUrl = coverImageUrl,
    displayOrder = displayOrder,
    createdAt = createdAt
)

fun QuestionPaperEntity.toDomain(): QuestionPaperItem = QuestionPaperItem(
    id = id,
    sessionId = sessionId,
    year = year,
    examType = examType,
    subjectId = subjectId,
    subjectName = subjectName,
    subjectCode = subjectCode,
    examDate = examDate,
    imageUrls = parseStringArrayJson(imageUrlsJson),
    pdfUrl = pdfUrl,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun QuestionPaperSubjectEntity.toDomain(): QuestionPaperSubjectItem = QuestionPaperSubjectItem(
    id = id,
    subjectName = subjectName,
    subjectCode = subjectCode,
    year = year,
    yearGroup = yearGroup,
    marks = marks,
    credits = credits
)

fun QuestionPaperSubjectItem.toEntity(): QuestionPaperSubjectEntity = QuestionPaperSubjectEntity(
    id = id,
    subjectName = subjectName,
    subjectCode = subjectCode,
    year = year,
    yearGroup = yearGroup,
    marks = marks,
    credits = credits
)

fun QuestionExcludedSubjectEntity.toDomain(): QuestionExcludedSubjectItem = QuestionExcludedSubjectItem(
    id = id,
    sessionId = sessionId,
    sessionSlug = sessionSlug,
    year = year,
    examType = examType,
    subjectId = subjectId,
    subjectCode = subjectCode,
    subjectName = subjectName
)

fun QuestionExcludedSubjectItem.toEntity(): QuestionExcludedSubjectEntity = QuestionExcludedSubjectEntity(
    id = id,
    sessionId = sessionId,
    sessionSlug = sessionSlug,
    year = year,
    examType = examType,
    subjectId = subjectId,
    subjectCode = subjectCode,
    subjectName = subjectName
)

fun CampusLocationEntity.toDomain(): com.example.domain.model.CampusLocationItem =
    com.example.domain.model.CampusLocationItem(
        id = id,
        name = name,
        category = com.example.domain.model.CampusLocationCategory.fromCode(category),
        latitude = latitude,
        longitude = longitude,
        description = description,
        iconName = iconName,
        orderIndex = orderIndex
    )

fun com.example.domain.model.CampusLocationItem.toEntity(): CampusLocationEntity =
    CampusLocationEntity(
        id = id,
        name = name,
        category = category.code,
        latitude = latitude,
        longitude = longitude,
        description = description,
        iconName = iconName,
        orderIndex = orderIndex
    )

fun LeadershipProfileEntity.toDomain(): com.example.domain.model.LeadershipProfileItem =
    com.example.domain.model.LeadershipProfileItem(
        id = id,
        name = name,
        designation = designation,
        imageUrl = imageUrl,
        phone = phone,
        facebookLink = facebookLink,
        message = message,
        videoUrl = videoUrl,
        sortOrder = sortOrder
    )

fun com.example.domain.model.LeadershipProfileItem.toEntity(): LeadershipProfileEntity =
    LeadershipProfileEntity(
        id = id,
        name = name,
        designation = designation,
        imageUrl = imageUrl,
        phone = phone,
        facebookLink = facebookLink,
        message = message,
        videoUrl = videoUrl,
        sortOrder = sortOrder
    )

fun PhysicsQuoteEntity.toDomain(): com.example.domain.model.PhysicsQuoteItem =
    com.example.domain.model.PhysicsQuoteItem(
        id = id,
        quoteTextEn = quoteTextEn,
        quoteTextBn = quoteTextBn,
        authorName = authorName,
        authorImageUrl = authorImageUrl,
        createdAt = createdAt
    )

fun com.example.domain.model.PhysicsQuoteItem.toEntity(): PhysicsQuoteEntity =
    PhysicsQuoteEntity(
        id = id,
        quoteTextEn = quoteTextEn,
        quoteTextBn = quoteTextBn,
        authorName = authorName,
        authorImageUrl = authorImageUrl,
        createdAt = createdAt
    )

fun BloodDonorEntity.toDomain(): com.example.domain.model.BloodDonorItem =
    com.example.domain.model.BloodDonorItem(
        id = id,
        roll = roll,
        name = name,
        session = session,
        currentYear = currentYear,
        mobile = mobile,
        bloodGroup = bloodGroup,
        availabilityStatus = availabilityStatus,
        imageUrl = imageUrl,
        addressPresent = addressPresent,
        addressPerm = addressPerm,
        lastDonationDate = lastDonationDate,
        totalDonations = totalDonations,
        willingToDonate = willingToDonate,
        hidePhone = hidePhone
    )

fun com.example.domain.model.BloodDonorItem.toEntity(): BloodDonorEntity =
    BloodDonorEntity(
        id = id,
        roll = roll,
        name = name,
        session = session,
        currentYear = currentYear,
        mobile = mobile,
        bloodGroup = bloodGroup,
        availabilityStatus = availabilityStatus,
        imageUrl = imageUrl,
        addressPresent = addressPresent,
        addressPerm = addressPerm,
        lastDonationDate = lastDonationDate,
        totalDonations = totalDonations,
        willingToDonate = willingToDonate,
        hidePhone = hidePhone
    )

fun BloodBannerSlideEntity.toDomain(): com.example.domain.model.BloodBannerSlideItem =
    com.example.domain.model.BloodBannerSlideItem(
        id = id,
        imageUrl = imageUrl,
        title = title,
        createdAt = createdAt
    )

fun com.example.domain.model.BloodBannerSlideItem.toEntity(): BloodBannerSlideEntity =
    BloodBannerSlideEntity(
        id = id,
        imageUrl = imageUrl,
        title = title,
        createdAt = createdAt
    )

fun BloodCampaignEntity.toDomain(): com.example.domain.model.BloodCampaignItem =
    com.example.domain.model.BloodCampaignItem(
        id = id,
        title = title,
        startDate = startDate,
        endDate = endDate,
        isActive = isActive,
        description = description,
        prizes = parseBloodPrizesJson(prizeImagesJson),
        createdAt = createdAt
    )

fun com.example.domain.model.BloodCampaignItem.toEntity(rawPrizesJson: String): BloodCampaignEntity =
    BloodCampaignEntity(
        id = id,
        title = title,
        startDate = startDate,
        endDate = endDate,
        isActive = isActive,
        description = description,
        prizeImagesJson = rawPrizesJson,
        createdAt = createdAt
    )

fun BloodDonationEntity.toDomain(): com.example.domain.model.BloodDonationItem =
    com.example.domain.model.BloodDonationItem(
        id = id,
        studentRoll = studentRoll,
        studentName = studentName,
        studentSession = studentSession,
        donationDate = donationDate,
        location = location,
        status = status,
        campaignId = campaignId,
        createdAt = createdAt
    )

fun com.example.domain.model.BloodDonationItem.toEntity(): BloodDonationEntity =
    BloodDonationEntity(
        id = id,
        studentRoll = studentRoll,
        studentName = studentName,
        studentSession = studentSession,
        donationDate = donationDate,
        location = location,
        status = status,
        campaignId = campaignId,
        createdAt = createdAt
    )

fun parseBloodPrizesJson(raw: String): List<com.example.domain.model.BloodCampaignPrizeItem> {
    val trimmed = raw.trim()
    if (trimmed.isEmpty() || trimmed == "[]" || trimmed == "null") return emptyList()
    return runCatching {
        val parsed = chapterJsonAdapter.fromJson(trimmed)
        if (parsed is List<*>) {
            parsed.mapNotNull { item ->
                val map = item as? Map<*, *> ?: return@mapNotNull null
                val title = map["title"]?.toString()?.trim().orEmpty()
                val imageUrl = map["image_url"]?.toString()?.trim().orEmpty()
                if (title.isEmpty() && imageUrl.isEmpty()) null
                else com.example.domain.model.BloodCampaignPrizeItem(
                    title = title.ifBlank { "পুরস্কার" },
                    imageUrl = imageUrl
                )
            }
        } else emptyList()
    }.getOrDefault(emptyList())
}

fun parseStringArrayJson(raw: String): List<String> {
    val trimmed = raw.trim()
    if (trimmed.isEmpty() || trimmed == "[]" || trimmed == "null") return emptyList()
    return runCatching {
        val parsed = chapterJsonAdapter.fromJson(trimmed)
        if (parsed is List<*>) {
            parsed.mapNotNull { it?.toString()?.trim()?.takeIf(String::isNotEmpty) }
        } else emptyList()
    }.getOrDefault(emptyList())
}

private val chapterJsonAdapter by lazy {
    Moshi.Builder().build().adapter(Any::class.java)
}

/**
 * Supports multiple website shapes for `syllabus_subjects.chapters_data`:
 * 1. JSON Object: { "Chapter 1": ["Topic A", "Topic B"] }
 * 2. JSON Array of objects: [ { "chapter"/"title"/"name": "Chapter 1", "topics"/"subtopics"/"items": [...] } ]
 * 3. JSON Array of strings: [ "Chapter 1", "Chapter 2" ]
 * 4. Double-stringified JSON payload
 */
fun parseChaptersJson(raw: String): List<SyllabusChapter> {
    var trimmed = raw.trim()
    if (trimmed.isEmpty() || trimmed == "null" || trimmed == "[]") return emptyList()
    val result = mutableListOf<SyllabusChapter>()
    runCatching {
        var parsed: Any? = chapterJsonAdapter.fromJson(trimmed)
        if (parsed is String) {
            val inner = parsed.trim()
            if (inner.startsWith("[") || inner.startsWith("{")) {
                parsed = runCatching { chapterJsonAdapter.fromJson(inner) }.getOrNull()
            }
        }
        when (parsed) {
            is Map<*, *> -> {
                val nested = parsed["chapters"] ?: parsed["data"] ?: parsed["items"]
                if (nested is List<*> || nested is Map<*, *>) {
                    parseChaptersValueInto(nested, result)
                } else {
                    for ((key, value) in parsed) {
                        val chapterName = key?.toString()?.trim().orEmpty()
                        if (chapterName.isEmpty()) continue
                        result += SyllabusChapter(title = chapterName, topics = extractTopics(value))
                    }
                }
            }
            is List<*> -> parseChaptersValueInto(parsed, result)
            is String -> {
                parsed.lines().map { it.trim() }.filter { it.isNotEmpty() }.forEach { line ->
                    result += SyllabusChapter(title = line, topics = emptyList())
                }
            }
        }
    }
    return result
}

private fun parseChaptersValueInto(node: Any?, result: MutableList<SyllabusChapter>) {
    when (node) {
        is Map<*, *> -> {
            for ((key, value) in node) {
                val chapterName = key?.toString()?.trim().orEmpty()
                if (chapterName.isEmpty()) continue
                result += SyllabusChapter(title = chapterName, topics = extractTopics(value))
            }
        }
        is List<*> -> {
            node.forEachIndexed { idx, item ->
                when (item) {
                    is Map<*, *> -> {
                        val title = listOf("chapter", "title", "name", "chapter_title", "chapter_name", "heading")
                            .firstNotNullOfOrNull { k -> item[k]?.toString()?.trim()?.takeIf(String::isNotEmpty) }
                            ?: "অধ্যায় ${idx + 1}"
                        val rawTopics = listOf("topics", "subtopics", "items", "content", "details", "description")
                            .firstNotNullOfOrNull { k -> item[k] }
                        result += SyllabusChapter(title = title, topics = extractTopics(rawTopics))
                    }
                    is String -> {
                        val t = item.trim()
                        if (t.isNotEmpty()) result += SyllabusChapter(title = t, topics = emptyList())
                    }
                }
            }
        }
    }
}

private fun extractTopics(rawValue: Any?): List<String> = when (rawValue) {
    is List<*> -> rawValue.mapNotNull { item ->
        when (item) {
            is String -> item.trim().takeIf(String::isNotEmpty)
            is Map<*, *> -> listOf("title", "name", "topic", "text")
                .firstNotNullOfOrNull { k -> item[k]?.toString()?.trim()?.takeIf(String::isNotEmpty) }
            else -> item?.toString()?.trim()?.takeIf(String::isNotEmpty)
        }
    }
    is String -> rawValue
        .split(Regex("""\r?\n"""))
        .flatMap { line -> if (line.contains("•")) line.split("•") else listOf(line) }
        .map { it.trim().removePrefix("-").removePrefix("*").trim() }
        .filter { it.isNotEmpty() }
    else -> emptyList()
}
