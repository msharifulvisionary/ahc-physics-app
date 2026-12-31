package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.BuildConfig
import com.example.data.local.AcademicDao
import com.example.data.local.PreferencesRepository
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.remote.AppEndpoints
import com.example.data.remote.SupabaseApiService
import com.example.data.remote.SupabaseConfig
import com.example.data.remote.SupabaseSchemaConfig
import com.example.data.remote.UpdateCheckApiService
import com.example.data.remote.WeatherApiService
import com.example.domain.model.AcademicHoliday
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.BoguraWeatherInfo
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
import com.example.domain.model.SyllabusSubjectItem
import com.example.domain.model.SyncMetadata
import com.example.domain.model.SyncOutcome
import com.example.domain.model.SyncStatus
import com.example.domain.model.UpdateCheckResult
import com.example.util.ExternalLinks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

interface AcademicRepository {
    val isBackendConfigured: Boolean
    val isUpdateCheckConfigured: Boolean
    val isSyncing: StateFlow<Boolean>

    fun observeRoutines(): Flow<List<ClassRoutine>>
    fun observeNotices(): Flow<List<Notice>>
    fun observeNoticeById(id: String): Flow<Notice?>
    fun observeExams(): Flow<List<ExamInfo>>
    fun observeExamGroups(): Flow<List<ExamGroup>>
    fun observeExamSubjects(): Flow<List<ExamSubjectItem>>
    fun observeExamGallery(): Flow<List<ExamGalleryItem>>
    fun observeNewsArticles(): Flow<List<NewsArticle>>
    fun observeNewsById(id: String): Flow<NewsArticle?>
    fun observeStudyNotes(): Flow<List<StudyNote>>
    fun observeSyllabusSubjects(): Flow<List<SyllabusSubjectItem>>
    fun observeBookImages(): Flow<List<BookImageItem>>
    fun observeSubjects(): Flow<List<SubjectSyllabusItem>>
    fun observeScrollingUpdates(): Flow<List<ScrollingUpdate>>
    fun observeHeroSlides(): Flow<List<HeroSlide>>
    fun observeHolidays(): Flow<List<AcademicHoliday>>
    fun observeStudyResources(): Flow<List<StudyResource>>
    fun observeGlobalSyncMetadata(): Flow<SyncMetadata>

    suspend fun getRoutinesForDaySnapshot(dayOfWeek: Int): List<ClassRoutine>
    suspend fun getLatestNoticesSnapshot(limit: Int = 3): List<Notice>
    suspend fun getExamsSnapshot(): List<ExamInfo>
    suspend fun getStudyResourcesSnapshot(limit: Int = 5): List<StudyResource>
    suspend fun getGlobalSyncMetadataSnapshot(): SyncMetadata

    suspend fun syncAll(): SyncOutcome
    suspend fun refreshBoguraWeather()
    suspend fun checkForAppUpdate(): UpdateCheckResult
}

class OfflineFirstAcademicRepository(
    private val context: Context,
    private val dao: AcademicDao,
    private val preferencesRepository: PreferencesRepository,
    private val supabaseConfig: SupabaseConfig,
    private val supabaseApi: SupabaseApiService?,
    private val updateCheckApi: UpdateCheckApiService,
    private val weatherApi: WeatherApiService
) : AcademicRepository {

    companion object {
        const val KEY_GLOBAL = "global"
    }

    override val isBackendConfigured: Boolean
        get() = supabaseConfig.isSupabaseConfigured && supabaseApi != null

    override val isUpdateCheckConfigured: Boolean
        get() = supabaseConfig.isUpdateCheckConfigured

    private val _isSyncing = MutableStateFlow(false)
    override val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    override fun observeRoutines(): Flow<List<ClassRoutine>> =
        dao.observeAllRoutines().map { list -> list.map { it.toDomain() } }

    override fun observeNotices(): Flow<List<Notice>> =
        dao.observeAllNotices().map { list -> list.map { it.toDomain() } }

    override fun observeNoticeById(id: String): Flow<Notice?> =
        dao.observeNoticeById(id).map { it?.toDomain() }

    override fun observeExams(): Flow<List<ExamInfo>> =
        dao.observeAllExams().map { list -> list.map { it.toDomain() } }

    override fun observeExamGroups(): Flow<List<ExamGroup>> =
        dao.observeExamGroups().map { list -> list.map { it.toDomain() } }

    override fun observeExamSubjects(): Flow<List<ExamSubjectItem>> =
        dao.observeExamSubjects().map { list -> list.map { it.toDomain() } }

    override fun observeExamGallery(): Flow<List<ExamGalleryItem>> =
        dao.observeExamGallery().map { list -> list.map { it.toDomain() } }

    override fun observeNewsArticles(): Flow<List<NewsArticle>> =
        dao.observeNewsArticles().map { list -> list.map { it.toDomain() } }

    override fun observeNewsById(id: String): Flow<NewsArticle?> =
        dao.observeNewsById(id).map { it?.toDomain() }

    override fun observeStudyNotes(): Flow<List<StudyNote>> =
        dao.observeStudyNotes().map { list -> list.map { it.toDomain() } }

    override fun observeSyllabusSubjects(): Flow<List<SyllabusSubjectItem>> =
        dao.observeSyllabusSubjects().map { list -> list.map { it.toDomain() } }

    override fun observeBookImages(): Flow<List<BookImageItem>> =
        dao.observeBookImages().map { list -> list.map { it.toDomain() } }

    override fun observeSubjects(): Flow<List<SubjectSyllabusItem>> =
        dao.observeSubjects().map { list -> list.map { it.toDomain() } }

    override fun observeScrollingUpdates(): Flow<List<ScrollingUpdate>> =
        dao.observeScrollingUpdates().map { list -> list.map { it.toDomain() } }

    override fun observeHeroSlides(): Flow<List<HeroSlide>> =
        dao.observeHeroSlides().map { list -> list.map { it.toDomain() } }

    override fun observeHolidays(): Flow<List<AcademicHoliday>> =
        dao.observeHolidays().map { list -> list.map { it.toDomain() } }

    override fun observeStudyResources(): Flow<List<StudyResource>> =
        dao.observeAllStudyResources().map { list -> list.map { it.toDomain() } }

    override fun observeGlobalSyncMetadata(): Flow<SyncMetadata> =
        dao.observeSyncMetadata(KEY_GLOBAL).map { entity ->
            entity?.toDomain() ?: defaultSyncMetadata()
        }

    override suspend fun getRoutinesForDaySnapshot(dayOfWeek: Int): List<ClassRoutine> =
        dao.getRoutinesForDaySnapshot(dayOfWeek).map { it.toDomain() }

    override suspend fun getLatestNoticesSnapshot(limit: Int): List<Notice> =
        dao.getLatestNoticesSnapshot(limit).map { it.toDomain() }

    override suspend fun getExamsSnapshot(): List<ExamInfo> =
        dao.getExamsSnapshot().map { it.toDomain() }

    override suspend fun getStudyResourcesSnapshot(limit: Int): List<StudyResource> =
        dao.getStudyResourcesSnapshot(limit).map { it.toDomain() }

    override suspend fun getGlobalSyncMetadataSnapshot(): SyncMetadata =
        dao.getSyncMetadataSnapshot(KEY_GLOBAL)?.toDomain() ?: defaultSyncMetadata()

    private fun defaultSyncMetadata(): SyncMetadata = SyncMetadata(
        entityKey = KEY_GLOBAL,
        lastSuccessEpochMs = 0L,
        lastStatus = if (isBackendConfigured) SyncStatus.NEVER else SyncStatus.UNCONFIGURED,
        lastMessage = if (isBackendConfigured) {
            "Ready to sync"
        } else {
            "Supabase credentials not configured"
        }
    )

    override suspend fun syncAll(): SyncOutcome = withContext(Dispatchers.IO) {
        if (!isBackendConfigured || supabaseApi == null) {
            val message = "Supabase URL & Publishable Key not configured"
            val existing = dao.getSyncMetadataSnapshot(KEY_GLOBAL)
            dao.upsertSyncMetadata(
                SyncMetadata(
                    entityKey = KEY_GLOBAL,
                    lastSuccessEpochMs = existing?.lastSuccessEpochMs ?: 0L,
                    lastStatus = SyncStatus.UNCONFIGURED,
                    lastMessage = message
                ).toEntity()
            )
            return@withContext SyncOutcome.Unconfigured(message)
        }

        if (!isNetworkAvailable()) {
            val message = "Offline — cached data active"
            val existing = dao.getSyncMetadataSnapshot(KEY_GLOBAL)
            dao.upsertSyncMetadata(
                SyncMetadata(
                    entityKey = KEY_GLOBAL,
                    lastSuccessEpochMs = existing?.lastSuccessEpochMs ?: 0L,
                    lastStatus = SyncStatus.OFFLINE,
                    lastMessage = message
                ).toEntity()
            )
            return@withContext SyncOutcome.Offline(message)
        }

        _isSyncing.value = true
        var succeededTables = 0
        var totalItems = 0
        var firstError: Throwable? = null

        try {
            val routineOrderMap: Map<String, Int> = runCatching {
                val raw = supabaseApi.fetchSiteSetting(
                    keyFilter = "eq.${SupabaseSchemaConfig.SETTING_ROUTINE_ORDER_MAP}"
                ).firstOrNull()?.value
                parseRoutineOrderMap(raw)
            }.getOrDefault(emptyMap())

            val dismissedNoticeIds: Set<String> = runCatching {
                val raw = supabaseApi.fetchSiteSetting(
                    keyFilter = "eq.${SupabaseSchemaConfig.SETTING_DISMISSED_NOTICES}"
                ).firstOrNull()?.value
                parseDismissedIds(raw)
            }.getOrDefault(emptySet())

            val marqueeDurationSec: Int? = runCatching {
                val raw = supabaseApi.fetchSiteSetting(
                    keyFilter = "eq.${SupabaseSchemaConfig.SETTING_MARQUEE_DURATION}"
                ).firstOrNull()?.value
                raw?.trim()?.toIntOrNull()
            }.getOrNull()
            if (marqueeDurationSec != null) {
                preferencesRepository.setMarqueeDurationSeconds(marqueeDurationSec)
            }

            // 1. Class Routine
            runCatching {
                val rows = supabaseApi.fetchClassRoutine()
                val teacherPhotoFallback: Map<String, String> = rows
                    .mapNotNull { row ->
                        val name = row.teacherName?.trim().orEmpty()
                        val url = ExternalLinks.resolveMediaUrl(row.teacherImageUrl)
                        if (name.isNotEmpty() && !url.isNullOrBlank()) {
                            name.lowercase() to url
                        } else null
                    }
                    .toMap()

                val entities = rows.sortedWith(
                    compareBy<com.example.data.remote.ClassRoutineRowDto>(
                        { AcademicScheduleLogic.parseLocalTime(it.startTime.orEmpty()) ?: java.time.LocalTime.MAX },
                        { routineOrderMap[it.id] ?: it.id.toIntOrNull() ?: Int.MAX_VALUE }
                    )
                ).map { dto ->
                    val subject = dto.subjectName.orEmpty().ifBlank { "Class" }
                    val teacherName = dto.teacherName.orEmpty().trim()
                    val resolvedTeacherImage = ExternalLinks.resolveMediaUrl(dto.teacherImageUrl)
                        ?: teacherPhotoFallback[teacherName.lowercase()]
                        ?: ""
                    val isPractical = subject.contains("lab", ignoreCase = true) ||
                        subject.contains("practical", ignoreCase = true) ||
                        subject.contains("ব্যবহারিক")
                    val orderVal = routineOrderMap[dto.id] ?: dto.id.toIntOrNull() ?: Int.MAX_VALUE
                    ClassRoutine(
                        id = dto.id.ifBlank { "${dto.yearGroup}-${dto.dayName}-${dto.startTime}-$subject" },
                        academicYear = SupabaseSchemaConfig.fromSupabaseYearGroup(dto.yearGroup),
                        session = "",
                        dayOfWeek = SupabaseSchemaConfig.dayNameToIsoDayOfWeek(dto.dayName),
                        subjectName = subject,
                        subjectCode = "",
                        teacherName = teacherName,
                        roomNumber = "",
                        startTime = dto.startTime.orEmpty(),
                        endTime = dto.endTime.orEmpty(),
                        classType = if (isPractical) ClassType.PRACTICAL else ClassType.THEORY,
                        updatedAt = "",
                        teacherImageUrl = resolvedTeacherImage,
                        sortOrder = orderVal
                    ).toEntity()
                }
                dao.replaceRoutines(entities)
                succeededTables++
                totalItems += entities.size
            }.onFailure { if (firstError == null) firstError = it }

            // 2. Notices
            runCatching {
                val rows = supabaseApi.fetchNotices()
                val entities = rows
                    .filter { it.id !in dismissedNoticeIds }
                    .map { dto ->
                        val slugOrId = dto.slug?.takeIf { it.isNotBlank() } ?: dto.id
                        val desc = dto.description.orEmpty()
                        val inferredImportant = dto.title.orEmpty().contains("urgent", ignoreCase = true) ||
                            dto.title.orEmpty().contains("জরুরি") ||
                            dto.title.orEmpty().contains("important", ignoreCase = true) ||
                            dto.title.orEmpty().contains("পরীক্ষা")
                        Notice(
                            id = dto.id,
                            title = dto.title.orEmpty().ifBlank { "Notice" },
                            summary = desc.lineSequence().firstOrNull { it.isNotBlank() }?.take(140).orEmpty(),
                            body = desc,
                            category = if (inferredImportant) NoticeCategory.IMPORTANT else NoticeCategory.REGULAR,
                            publishedAt = dto.date?.takeIf { it.isNotBlank() } ?: dto.createdAt.orEmpty(),
                            websiteUrl = AppEndpoints.noticeDetailUrl(slugOrId),
                            attachmentUrl = dto.downloadLink.orEmpty()
                        ).toEntity()
                    }
                dao.replaceNotices(entities)
                succeededTables++
                totalItems += entities.size
            }.onFailure { if (firstError == null) firstError = it }

            // 3. Exams, Exam Subjects & Exam Gallery
            runCatching {
                val exams = supabaseApi.fetchExams()
                    .filter { !it.status.equals("private", ignoreCase = true) }
                val subjects = supabaseApi.fetchExamSubjects()
                val examById = exams.associateBy { it.id }

                val groupEntities = exams.map { dto ->
                    ExamGroup(
                        id = dto.id,
                        examName = dto.examName.orEmpty().ifBlank { "Examination" },
                        slug = dto.slug.orEmpty(),
                        status = dto.status.orEmpty(),
                        imageUrl = dto.imageUrl.orEmpty(),
                        description = dto.description.orEmpty(),
                        createdAt = dto.createdAt.orEmpty()
                    ).toEntity()
                }
                dao.replaceExamGroups(groupEntities)

                val visibleSubjects = subjects.filter { subj ->
                    subj.examId.isBlank() || examById.containsKey(subj.examId)
                }

                val subjectEntities = visibleSubjects.map { subj ->
                    ExamSubjectItem(
                        id = subj.id.ifBlank { "${subj.examId}-${subj.subjectCode}-${subj.examDate}" },
                        examId = subj.examId,
                        subjectName = subj.subjectName.orEmpty().ifBlank { "Subject" },
                        subjectCode = subj.subjectCode.orEmpty(),
                        subjectType = subj.subjectType.orEmpty(),
                        examDate = subj.examDate.orEmpty(),
                        examDay = subj.examDay.orEmpty(),
                        startTime = subj.startTime.orEmpty(),
                        endTime = subj.endTime.orEmpty(),
                        durationMinutes = subj.durationMinutes ?: 0,
                        roomNo = subj.roomNo.orEmpty(),
                        fullMarks = subj.fullMarks.orEmpty(),
                        syllabusJson = subj.syllabus,
                        slug = subj.slug.orEmpty(),
                        displayOrder = subj.displayOrder ?: 0
                    ).toEntity()
                }
                dao.replaceExamSubjects(subjectEntities)

                val examCountdownEntities = visibleSubjects.map { subj ->
                    val parentExam = examById[subj.examId]
                    val titleParts = listOfNotNull(
                        subj.subjectName?.takeIf { it.isNotBlank() },
                        subj.subjectCode?.takeIf { it.isNotBlank() }?.let { "($it)" }
                    ).joinToString(" ")
                    val descriptionParts = listOfNotNull(
                        parentExam?.examName?.takeIf { it.isNotBlank() },
                        subj.subjectType?.takeIf { it.isNotBlank() },
                        listOfNotNull(
                            subj.startTime?.takeIf { it.isNotBlank() },
                            subj.endTime?.takeIf { it.isNotBlank() }
                        ).takeIf { it.isNotEmpty() }?.joinToString(" – ")
                    ).joinToString(" • ")
                    ExamInfo(
                        id = subj.id.ifBlank { "${subj.examId}-${subj.subjectCode}-${subj.examDate}" },
                        title = titleParts.ifBlank { parentExam?.examName.orEmpty().ifBlank { "Examination" } },
                        academicYear = "all",
                        session = "",
                        examDateIso = AcademicScheduleLogic.combineBstDateTimeToIso(subj.examDate, subj.startTime),
                        description = descriptionParts,
                        venue = subj.roomNo.orEmpty()
                    ).toEntity()
                }
                dao.replaceExams(examCountdownEntities)
                succeededTables++
                totalItems += subjectEntities.size
            }.onFailure { if (firstError == null) firstError = it }

            runCatching {
                val gallery = supabaseApi.fetchExamGallery()
                dao.replaceExamGallery(
                    gallery.map { dto ->
                        ExamGalleryItem(
                            id = dto.id,
                            examId = dto.examId,
                            title = dto.title.orEmpty(),
                            imageUrl = dto.imageUrl.orEmpty(),
                            createdAt = dto.createdAt.orEmpty()
                        ).toEntity()
                    }
                )
            }

            // 4. Published News (`news`)
            val collectedResources = mutableListOf<com.example.data.local.StudyResourceEntity>()
            runCatching {
                val newsRows = supabaseApi.fetchPublishedNews()
                val newsEntities = newsRows.map { dto ->
                    NewsArticle(
                        id = dto.id,
                        title = dto.title.orEmpty().ifBlank { "Update" },
                        slug = dto.slug.orEmpty(),
                        excerpt = dto.excerpt.orEmpty(),
                        content = dto.content.orEmpty(),
                        thumbnailUrl = dto.thumbnailUrl.orEmpty(),
                        category = dto.category.orEmpty(),
                        readTime = dto.readTime.orEmpty(),
                        authorName = dto.authorName.orEmpty(),
                        authorAvatar = dto.authorAvatar.orEmpty(),
                        createdAt = dto.createdAt.orEmpty()
                    ).toEntity()
                }
                dao.replaceNewsArticles(newsEntities)
                collectedResources += newsRows.map { dto ->
                    StudyResource(
                        id = "news_${dto.id}",
                        category = StudyCategory.UPDATE,
                        title = dto.title.orEmpty().ifBlank { "Academic Update" },
                        academicYear = "all",
                        session = "",
                        description = dto.excerpt?.takeIf { it.isNotBlank() } ?: dto.content.orEmpty().take(160),
                        authorOrSource = dto.authorName.orEmpty(),
                        resourceUrl = AppEndpoints.newsDetailUrl(dto.slug.orEmpty()),
                        updatedAt = dto.createdAt.orEmpty()
                    ).toEntity()
                }
                succeededTables++
                totalItems += newsEntities.size
            }.onFailure { if (firstError == null) firstError = it }

            // 5. Study Notes (`notes`)
            runCatching {
                val noteRows = supabaseApi.fetchNotes()
                val noteEntities = noteRows.map { dto ->
                    StudyNote(
                        id = dto.id,
                        title = dto.title.orEmpty().ifBlank { "Study Material" },
                        description = dto.description.orEmpty(),
                        date = dto.date?.takeIf { it.isNotBlank() } ?: dto.createdAt.orEmpty(),
                        downloadLink = dto.downloadLink.orEmpty(),
                        slug = dto.slug.orEmpty(),
                        createdAt = dto.createdAt.orEmpty()
                    ).toEntity()
                }
                dao.replaceStudyNotes(noteEntities)
                collectedResources += noteRows.map { dto ->
                    val slugOrId = dto.slug?.takeIf { it.isNotBlank() } ?: dto.id
                    StudyResource(
                        id = "note_${dto.id}",
                        category = StudyCategory.MATERIAL,
                        title = dto.title.orEmpty().ifBlank { "Study Note" },
                        academicYear = "all",
                        session = "",
                        description = dto.description.orEmpty().take(160),
                        authorOrSource = AcademicScheduleLogic.formatDisplayDate(
                            dto.date?.takeIf { it.isNotBlank() } ?: dto.createdAt.orEmpty()
                        ),
                        resourceUrl = dto.downloadLink?.takeIf { it.startsWith("https://", ignoreCase = true) }
                            ?: AppEndpoints.noteDetailUrl(slugOrId),
                        updatedAt = dto.date?.takeIf { it.isNotBlank() } ?: dto.createdAt.orEmpty()
                    ).toEntity()
                }
                succeededTables++
                totalItems += noteEntities.size
            }.onFailure { if (firstError == null) firstError = it }

            // 6. Subject Index (`syllabus_subjects`)
            runCatching {
                val syllabusRows = supabaseApi.fetchSyllabusSubjects()
                val entities = syllabusRows.map { dto ->
                    val yearCode = SupabaseSchemaConfig.fromSupabaseYearGroup(dto.yearGroup)
                    SyllabusSubjectItem(
                        id = dto.id,
                        academicYear = yearCode,
                        yearGroupLabel = dto.yearGroup.orEmpty(),
                        subjectName = dto.subjectName.orEmpty().ifBlank { "Subject" },
                        subjectCode = dto.subjectCode.orEmpty(),
                        indexLink = dto.indexLink.orEmpty(),
                        syllabusImageUrl = dto.syllabusImageUrl.orEmpty(),
                        chapters = emptyList()
                    ).toEntity(dto.chaptersData)
                }
                dao.replaceSyllabusSubjects(entities)
                collectedResources += syllabusRows.map { dto ->
                    val yearCode = SupabaseSchemaConfig.fromSupabaseYearGroup(dto.yearGroup)
                    StudyResource(
                        id = "syllabus_${dto.id}",
                        category = StudyCategory.SYLLABUS,
                        title = listOfNotNull(
                            dto.subjectName?.takeIf { it.isNotBlank() },
                            dto.subjectCode?.takeIf { it.isNotBlank() }?.let { "($it)" }
                        ).joinToString(" ").ifBlank { "Syllabus Subject" },
                        academicYear = yearCode,
                        session = "",
                        description = dto.yearGroup.orEmpty(),
                        authorOrSource = "Subject Index",
                        resourceUrl = dto.indexLink?.takeIf { it.startsWith("https://", ignoreCase = true) }
                            ?: AppEndpoints.syllabusUrlForYear(yearCode),
                        updatedAt = ""
                    ).toEntity()
                }
                succeededTables++
                totalItems += entities.size
            }.onFailure { if (firstError == null) firstError = it }

            // 7. Book Images (`book_images`)
            runCatching {
                val bookRows = supabaseApi.fetchBookImages()
                val entities = bookRows.map { dto ->
                    val yearCode = SupabaseSchemaConfig.fromSupabaseYearGroup(dto.yearGroup)
                    BookImageItem(
                        id = dto.id,
                        academicYear = yearCode,
                        yearGroupLabel = dto.yearGroup.orEmpty(),
                        title = dto.title.orEmpty().ifBlank { "Book" },
                        imageUrl = dto.imageUrl.orEmpty(),
                        displayOrder = dto.displayOrder ?: 0
                    ).toEntity()
                }
                dao.replaceBookImages(entities)
                collectedResources += bookRows.map { dto ->
                    val yearCode = SupabaseSchemaConfig.fromSupabaseYearGroup(dto.yearGroup)
                    StudyResource(
                        id = "book_${dto.id}",
                        category = StudyCategory.BOOK_LIST,
                        title = dto.title.orEmpty().ifBlank { "Book List" },
                        academicYear = yearCode,
                        session = "",
                        description = dto.yearGroup.orEmpty(),
                        authorOrSource = "Book List",
                        resourceUrl = dto.imageUrl?.takeIf { it.startsWith("https://", ignoreCase = true) }
                            ?: "${AppEndpoints.WEBSITE_BOOK_IMAGE_BASE}${dto.id}",
                        updatedAt = dto.createdAt.orEmpty()
                    ).toEntity()
                }
                succeededTables++
                totalItems += entities.size
            }.onFailure { if (firstError == null) firstError = it }

            // 7b. Book List Subjects (`subjects`)
            runCatching {
                val subjectRows = supabaseApi.fetchSubjects()
                val entities = subjectRows.map { dto ->
                    val yearCode = SupabaseSchemaConfig.fromSupabaseYearGroup(dto.yearGroup)
                    SubjectSyllabusItem(
                        id = dto.id,
                        academicYear = yearCode,
                        yearGroupLabel = dto.yearGroup.orEmpty(),
                        yearNumber = dto.year ?: 1,
                        subjectName = dto.subjectName.orEmpty().ifBlank { "Subject" },
                        subjectCode = dto.subjectCode.orEmpty(),
                        marks = dto.marks.orEmpty(),
                        credits = dto.credits.orEmpty(),
                        attendanceRequired = dto.attendanceRequired ?: true,
                        finalExamMarks = dto.finalExamMarks.orEmpty(),
                        finalExamDuration = dto.finalExamDuration.orEmpty(),
                        finalExamQuestions = dto.finalExamQuestions.orEmpty(),
                        continuousMarks = dto.continuousMarks.orEmpty(),
                        assignmentMarks = dto.assignmentMarks.orEmpty(),
                        attendanceMarks = dto.attendanceMarks.orEmpty(),
                        incourseMarks = dto.incourseMarks.orEmpty(),
                        displayOrder = dto.displayOrder ?: 0
                    ).toEntity()
                }
                dao.replaceSubjects(entities)
                succeededTables++
                totalItems += entities.size
            }.onFailure { if (firstError == null) firstError = it }

            if (collectedResources.isNotEmpty()) {
                dao.replaceStudyResources(collectedResources)
            }

            // 8. Scrolling Announcement Ticker (`scrolling_texts`)
            runCatching {
                val tickerRows = supabaseApi.fetchScrollingTexts()
                val entities = tickerRows
                    .filter { !it.text.isNullOrBlank() }
                    .map { dto ->
                        ScrollingUpdate(
                            id = dto.id,
                            text = dto.text.orEmpty().trim(),
                            link = dto.link.orEmpty().trim(),
                            createdAt = dto.createdAt.orEmpty()
                        ).toEntity()
                    }
                dao.replaceScrollingUpdates(entities)
                succeededTables++
                totalItems += entities.size
            }.onFailure { if (firstError == null) firstError = it }

            // 9. Home Sliding Hero Gallery (`image_slides`)
            runCatching {
                val slideRows = supabaseApi.fetchImageSlides()
                val entities = slideRows
                    .filter { !it.imageUrl.isNullOrBlank() }
                    .map { dto ->
                        val (parsedTitle, parsedVideo) = parseSlideTitleAndVideo(dto.title, dto.videoUrl)
                        val resolvedImage = ExternalLinks.resolveMediaUrl(dto.imageUrl) ?: dto.imageUrl.orEmpty().trim()
                        HeroSlide(
                            id = dto.id,
                            imageUrl = resolvedImage,
                            title = parsedTitle,
                            displayOrder = dto.displayOrder ?: 0,
                            videoUrl = parsedVideo,
                            createdAt = dto.createdAt.orEmpty()
                        ).toEntity()
                    }
                dao.replaceHeroSlides(entities)
                succeededTables++
                totalItems += entities.size
            }.onFailure { if (firstError == null) firstError = it }

            // 10. Academic Holidays (`holidays`)
            runCatching {
                val holidayRows = supabaseApi.fetchHolidays()
                val entities = holidayRows
                    .filter { !it.startDate.isNullOrBlank() && !it.title.isNullOrBlank() }
                    .map { dto ->
                        val start = dto.startDate.orEmpty().trim().take(10)
                        val end = dto.endDate?.trim()?.take(10)?.ifBlank { start } ?: start
                        AcademicHoliday(
                            id = dto.id,
                            title = dto.title.orEmpty().trim(),
                            startDate = start,
                            endDate = end,
                            startTime = dto.startTime.orEmpty().trim(),
                            endTime = dto.endTime.orEmpty().trim()
                        ).toEntity()
                    }
                dao.replaceHolidays(entities)
                succeededTables++
                totalItems += entities.size
            }.onFailure { if (firstError == null) firstError = it }

            // 11. Bogura Weather (Open-Meteo best-effort)
            refreshBoguraWeather()

            if (succeededTables == 0) {
                val err = firstError
                val existing = dao.getSyncMetadataSnapshot(KEY_GLOBAL)
                val msg = if (err is IOException) {
                    "Network error — cached data active"
                } else {
                    err?.localizedMessage?.take(120) ?: "Sync failed"
                }
                dao.upsertSyncMetadata(
                    SyncMetadata(
                        entityKey = KEY_GLOBAL,
                        lastSuccessEpochMs = existing?.lastSuccessEpochMs ?: 0L,
                        lastStatus = SyncStatus.ERROR,
                        lastMessage = msg
                    ).toEntity()
                )
                return@withContext SyncOutcome.Error(msg, isRetryable = err is IOException)
            }

            val now = System.currentTimeMillis()
            dao.upsertSyncMetadata(
                SyncMetadata(
                    entityKey = KEY_GLOBAL,
                    lastSuccessEpochMs = now,
                    lastStatus = SyncStatus.SUCCESS,
                    lastMessage = "Synced $totalItems items"
                ).toEntity()
            )
            SyncOutcome.Success(syncedCount = totalItems, timestampMs = now)
        } finally {
            _isSyncing.value = false
        }
    }

    private fun parseRoutineOrderMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, Int>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                result[k] = obj.optInt(k, Int.MAX_VALUE)
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun parseDismissedIds(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            val result = mutableSetOf<String>()
            for (i in 0 until arr.length()) {
                val v = arr.optString(i)
                if (v.isNotBlank()) result.add(v)
            }
            result
        }.getOrDefault(emptySet())
    }

    private fun parseSlideTitleAndVideo(rawTitle: String?, rawVideoUrl: String?): Pair<String, String> {
        val trimmedTitle = rawTitle?.trim().orEmpty()
        val directVideo = rawVideoUrl?.trim().orEmpty()
        if (trimmedTitle.startsWith("{") && trimmedTitle.endsWith("}")) {
            val parsed = runCatching {
                val obj = JSONObject(trimmedTitle)
                val t = obj.optString("title", "").trim()
                val v = obj.optString("video_url", "").trim().ifBlank { directVideo }
                t to v
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return trimmedTitle to directVideo
    }

    override suspend fun refreshBoguraWeather() = withContext(Dispatchers.IO) {
        if (!isNetworkAvailable()) return@withContext
        runCatching {
            val resp = weatherApi.fetchBoguraWeather()
            val cur = resp.current ?: return@runCatching
            val temp = cur.temperature2m ?: return@runCatching
            val info = BoguraWeatherInfo(
                temperatureC = temp,
                weatherCode = cur.weatherCode,
                windSpeedKmh = cur.windSpeed10m ?: 0.0,
                sunriseIso = resp.daily?.sunrise?.firstOrNull().orEmpty(),
                sunsetIso = resp.daily?.sunset?.firstOrNull().orEmpty(),
                updatedAtEpochMs = System.currentTimeMillis()
            )
            preferencesRepository.saveBoguraWeather(info)
        }
        Unit
    }

    override suspend fun checkForAppUpdate(): UpdateCheckResult = withContext(Dispatchers.IO) {
        val manifestUrl = supabaseConfig.effectiveUpdateCheckUrl
        if (!isNetworkAvailable()) {
            return@withContext UpdateCheckResult.Error(
                "No internet connection"
            )
        }
        try {
            val manifest = updateCheckApi.fetchManifest(manifestUrl)
            if (manifest.latestVersionCode <= 0) {
                return@withContext UpdateCheckResult.Error(
                    "Invalid update manifest format"
                )
            }
            if (manifest.latestVersionCode > BuildConfig.VERSION_CODE) {
                val safeApkUrl = AcademicScheduleLogic.safeHttpsUrlOrNull(manifest.downloadUrl)
                    ?: AppEndpoints.WEBSITE_BASE_URL
                UpdateCheckResult.UpdateAvailable(
                    latestVersionName = manifest.latestVersionName.ifBlank { "v${manifest.latestVersionCode}" },
                    latestVersionCode = manifest.latestVersionCode,
                    apkUrl = safeApkUrl,
                    releaseNotes = manifest.releaseNotes,
                    forceUpdate = manifest.forceUpdate
                )
            } else {
                UpdateCheckResult.UpToDate(BuildConfig.VERSION_NAME)
            }
        } catch (e: com.squareup.moshi.JsonDataException) {
            UpdateCheckResult.Error("Invalid JSON response")
        } catch (e: com.squareup.moshi.JsonEncodingException) {
            UpdateCheckResult.Error("Invalid JSON response from server")
        } catch (e: IOException) {
            UpdateCheckResult.Error("Network error while checking updates")
        } catch (e: retrofit2.HttpException) {
            UpdateCheckResult.Error("HTTP ${e.code()} while checking updates")
        } catch (e: Exception) {
            UpdateCheckResult.Error(e.localizedMessage?.take(100) ?: "Could not check for updates.")
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}
