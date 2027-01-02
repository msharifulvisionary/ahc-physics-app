package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.BuildConfig
import com.example.data.local.AcademicDao
import com.example.data.local.PreferencesRepository
import com.example.data.local.GoogleHolidayEntity
import com.example.data.local.QuestionExcludedSubjectEntity
import com.example.data.local.QuestionPaperEntity
import com.example.data.local.QuestionPaperSubjectEntity
import com.example.data.local.QuestionSessionEntity
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.remote.AppEndpoints
import com.example.data.remote.GoogleCalendarApiService
import com.example.data.remote.SupabaseApiService
import com.example.data.remote.SupabaseConfig
import com.example.data.remote.SupabaseSchemaConfig
import com.example.data.remote.UpdateCheckApiService
import com.example.data.remote.WeatherApiService
import com.example.domain.model.AcademicCalendarLogic
import com.example.domain.model.AcademicHoliday
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.BloodBannerSlideItem
import com.example.domain.model.BloodCampaignItem
import com.example.domain.model.BloodDonationItem
import com.example.domain.model.BloodDonorItem
import com.example.domain.model.BloodSearchLogic
import com.example.domain.model.BoguraWeatherInfo
import com.example.domain.model.BookImageItem
import com.example.domain.model.CampusLocationCategory
import com.example.domain.model.CampusLocationItem
import com.example.domain.model.DailyQuoteLogic
import com.example.domain.model.GoogleHolidayItem
import com.example.domain.model.LeadershipProfileItem
import com.example.domain.model.PhysicsQuoteItem
import com.example.domain.model.QuestionExcludedSubjectItem
import com.example.domain.model.QuestionPaperItem
import com.example.domain.model.QuestionPaperSubjectItem
import com.example.domain.model.QuestionSessionItem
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
import com.example.domain.model.StaffItem
import com.example.domain.model.StudyCategory
import com.example.domain.model.StudyNote
import com.example.domain.model.StudyResource
import com.example.domain.model.SubjectSyllabusItem
import com.example.domain.model.SyllabusSubjectItem
import com.example.domain.model.SyncMetadata
import com.example.domain.model.SyncOutcome
import com.example.domain.model.SyncStatus
import com.example.domain.model.TeacherItem
import com.example.domain.model.UpdateCheckResult
import com.example.util.ExternalLinks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Collections
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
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
    fun observeTeachers(): Flow<List<TeacherItem>>
    fun observeStaff(): Flow<List<StaffItem>>
    fun observeGoogleHolidays(): Flow<List<GoogleHolidayItem>>
    fun observeQuestionSessions(): Flow<List<QuestionSessionItem>>
    fun observeQuestionPapers(): Flow<List<QuestionPaperItem>>
    fun observeQuestionPaperSubjects(): Flow<List<QuestionPaperSubjectItem>>
    fun observeQuestionExcludedSubjects(): Flow<List<QuestionExcludedSubjectItem>>
    fun observeCampusLocations(): Flow<List<CampusLocationItem>>
    fun observeLeadershipProfiles(): Flow<List<LeadershipProfileItem>>
    fun observePhysicsQuotes(): Flow<List<PhysicsQuoteItem>>
    fun observeBloodDonors(): Flow<List<BloodDonorItem>>
    fun observeBloodBannerSlides(): Flow<List<BloodBannerSlideItem>>
    fun observeBloodCampaigns(): Flow<List<BloodCampaignItem>>
    fun observeBloodDonations(): Flow<List<BloodDonationItem>>
    fun observeGlobalSyncMetadata(): Flow<SyncMetadata>

    suspend fun getRoutinesForDaySnapshot(dayOfWeek: Int): List<ClassRoutine>
    suspend fun getLatestNoticesSnapshot(limit: Int = 3): List<Notice>
    suspend fun getExamsSnapshot(): List<ExamInfo>
    suspend fun getStudyResourcesSnapshot(limit: Int = 5): List<StudyResource>
    suspend fun getGlobalSyncMetadataSnapshot(): SyncMetadata

    suspend fun syncAll(): SyncOutcome
    suspend fun refreshBoguraWeather()
    suspend fun refreshGoogleHolidaysForMonth(year: Int, month: Int)
    suspend fun checkForAppUpdate(): UpdateCheckResult
}

class OfflineFirstAcademicRepository(
    private val context: Context,
    private val dao: AcademicDao,
    private val preferencesRepository: PreferencesRepository,
    private val supabaseConfig: SupabaseConfig,
    private val supabaseApi: SupabaseApiService?,
    private val updateCheckApi: UpdateCheckApiService,
    private val weatherApi: WeatherApiService,
    private val googleCalendarApi: GoogleCalendarApiService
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

    override fun observeTeachers(): Flow<List<TeacherItem>> =
        dao.observeTeachers().map { list -> list.map { it.toDomain() } }

    override fun observeStaff(): Flow<List<StaffItem>> =
        dao.observeStaff().map { list -> list.map { it.toDomain() } }

    override fun observeGoogleHolidays(): Flow<List<GoogleHolidayItem>> =
        dao.observeGoogleHolidays().map { list -> list.map { it.toDomain() } }

    override fun observeQuestionSessions(): Flow<List<QuestionSessionItem>> =
        dao.observeQuestionSessions().map { list -> list.map { it.toDomain() } }

    override fun observeQuestionPapers(): Flow<List<QuestionPaperItem>> =
        dao.observeQuestionPapers().map { list -> list.map { it.toDomain() } }

    override fun observeQuestionPaperSubjects(): Flow<List<QuestionPaperSubjectItem>> =
        dao.observeQuestionPaperSubjects().map { list -> list.map { it.toDomain() } }

    override fun observeQuestionExcludedSubjects(): Flow<List<QuestionExcludedSubjectItem>> =
        dao.observeQuestionExcludedSubjects().map { list -> list.map { it.toDomain() } }

    override fun observeCampusLocations(): Flow<List<CampusLocationItem>> =
        dao.observeCampusLocations().map { list -> list.map { it.toDomain() } }

    override fun observeLeadershipProfiles(): Flow<List<LeadershipProfileItem>> =
        dao.observeLeadershipProfiles().map { list -> list.map { it.toDomain() } }

    override fun observePhysicsQuotes(): Flow<List<PhysicsQuoteItem>> =
        dao.observePhysicsQuotes().map { list -> list.map { it.toDomain() } }

    override fun observeBloodDonors(): Flow<List<BloodDonorItem>> =
        dao.observeBloodDonors().map { list -> list.map { it.toDomain() } }

    override fun observeBloodBannerSlides(): Flow<List<BloodBannerSlideItem>> =
        dao.observeBloodBannerSlides().map { list -> list.map { it.toDomain() } }

    override fun observeBloodCampaigns(): Flow<List<BloodCampaignItem>> =
        dao.observeBloodCampaigns().map { list -> list.map { it.toDomain() } }

    override fun observeBloodDonations(): Flow<List<BloodDonationItem>> =
        dao.observeBloodDonations().map { list -> list.map { it.toDomain() } }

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
        val succeededTablesRef = AtomicInteger(0)
        val totalItemsRef = AtomicInteger(0)
        val firstErrorRef = AtomicReference<Throwable?>(null)
        fun recordFailure(err: Throwable) {
            firstErrorRef.compareAndSet(null, err)
        }
        val collectedResources = Collections.synchronizedList(mutableListOf<com.example.data.local.StudyResourceEntity>())

        try {
            // Phase 1: fetch lightweight site settings in parallel
            val (routineOrderMap, dismissedNoticeIds, marqueeDurationSec) = coroutineScope {
                val orderDeferred = async {
                    runCatching {
                        val raw = supabaseApi.fetchSiteSetting(
                            keyFilter = "eq.${SupabaseSchemaConfig.SETTING_ROUTINE_ORDER_MAP}"
                        ).firstOrNull()?.value
                        parseRoutineOrderMap(raw)
                    }.getOrDefault(emptyMap())
                }
                val dismissedDeferred = async {
                    runCatching {
                        val raw = supabaseApi.fetchSiteSetting(
                            keyFilter = "eq.${SupabaseSchemaConfig.SETTING_DISMISSED_NOTICES}"
                        ).firstOrNull()?.value
                        parseDismissedIds(raw)
                    }.getOrDefault(emptySet())
                }
                val marqueeDeferred = async {
                    runCatching {
                        val raw = supabaseApi.fetchSiteSetting(
                            keyFilter = "eq.${SupabaseSchemaConfig.SETTING_MARQUEE_DURATION}"
                        ).firstOrNull()?.value
                        raw?.trim()?.toIntOrNull()
                    }.getOrNull()
                }
                Triple(orderDeferred.await(), dismissedDeferred.await(), marqueeDeferred.await())
            }
            if (marqueeDurationSec != null) {
                preferencesRepository.setMarqueeDurationSeconds(marqueeDurationSec)
            }

            // Phase 2: fetch all academic tables concurrently and persist each straight to Room DB
            coroutineScope {
                val tasks = listOf(
                    // 1. Class Routine
                    async {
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
                            succeededTablesRef.incrementAndGet()
                            totalItemsRef.addAndGet(entities.size)
                        }.onFailure(::recordFailure)
                    },
                    // 2. Notices
                    async {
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
                            succeededTablesRef.incrementAndGet()
                            totalItemsRef.addAndGet(entities.size)
                        }.onFailure(::recordFailure)
                    },
                    // 3. Exams & Exam Subjects
                    async {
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
                            succeededTablesRef.incrementAndGet()
                            totalItemsRef.addAndGet(subjectEntities.size)
                        }.onFailure(::recordFailure)
                    },
                    // 3b. Exam Gallery
                    async {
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
                    },
                    // 4. Published News
                    async {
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
                            succeededTablesRef.incrementAndGet()
                            totalItemsRef.addAndGet(newsEntities.size)
                        }.onFailure(::recordFailure)
                    },
                    // 5. Study Notes
                    async {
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
                            succeededTablesRef.incrementAndGet()
                            totalItemsRef.addAndGet(noteEntities.size)
                        }.onFailure(::recordFailure)
                    },
                    // 6. Subject Index
                    async {
                        runCatching {
                            val syllabusRows = supabaseApi.fetchSyllabusSubjects()
                            val entities = syllabusRows.map { dto ->
                                val yearCode = SupabaseSchemaConfig.fromSupabaseYearGroup(dto.yearGroup)
                                val friendlyYearLabel = when (yearCode) {
                                    "1st" -> "1st Year"
                                    "2nd" -> "2nd Year"
                                    "3rd" -> "3rd Year"
                                    "4th" -> "4th Year"
                                    "masters" -> "Masters"
                                    else -> dto.yearGroup.orEmpty()
                                }
                                SyllabusSubjectItem(
                                    id = dto.id,
                                    academicYear = yearCode,
                                    yearGroupLabel = friendlyYearLabel,
                                    subjectName = dto.subjectName.orEmpty().ifBlank { "Subject" },
                                    subjectCode = "",
                                    indexLink = dto.indexLink.orEmpty(),
                                    syllabusImageUrl = dto.syllabusImageUrl.orEmpty(),
                                    chapters = emptyList()
                                ).toEntity(dto.chaptersData)
                            }
                            dao.replaceSyllabusSubjects(entities)
                            collectedResources += entities.map { entity ->
                                StudyResource(
                                    id = "syllabus_${entity.id}",
                                    category = StudyCategory.SYLLABUS,
                                    title = entity.subjectName.ifBlank { "Syllabus Subject" },
                                    academicYear = entity.academicYear,
                                    session = "",
                                    description = entity.yearGroupLabel,
                                    authorOrSource = "Subject Index",
                                    resourceUrl = entity.indexLink.takeIf { it.startsWith("https://", ignoreCase = true) }
                                        ?: AppEndpoints.subjectIndexUrlForYear(entity.academicYear),
                                    updatedAt = ""
                                ).toEntity()
                            }
                            succeededTablesRef.incrementAndGet()
                            totalItemsRef.addAndGet(entities.size)
                        }.onFailure(::recordFailure)
                    },
                    // 7. Book Images
                    async {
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
                            succeededTablesRef.incrementAndGet()
                            totalItemsRef.addAndGet(entities.size)
                        }.onFailure(::recordFailure)
                    },
                    // 7b. Subjects
                    async {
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
                            succeededTablesRef.incrementAndGet()
                            totalItemsRef.addAndGet(entities.size)
                        }.onFailure(::recordFailure)
                    },
                    // 8. Scrolling Updates Ticker
                    async {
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
                            succeededTablesRef.incrementAndGet()
                            totalItemsRef.addAndGet(entities.size)
                        }.onFailure(::recordFailure)
                    },
                    // 9. Home Sliding Hero Gallery
                    async {
                        runCatching {
                            val slideRows = supabaseApi.fetchImageSlides()
                            val entities = slideRows
                                .filter { !it.imageUrl.isNullOrBlank() }
                                .mapNotNull { dto ->
                                    val (parsedTitle, parsedVideo) = parseSlideTitleAndVideo(dto.title, dto.videoUrl)
                                    val resolvedImage = ExternalLinks.resolveMediaUrl(dto.imageUrl).orEmpty()
                                    if (resolvedImage.isBlank()) return@mapNotNull null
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
                            succeededTablesRef.incrementAndGet()
                            totalItemsRef.addAndGet(entities.size)
                        }.onFailure(::recordFailure)
                    },
                    // 10. Academic Holidays
                    async {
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
                            succeededTablesRef.incrementAndGet()
                            totalItemsRef.addAndGet(entities.size)
                        }.onFailure(::recordFailure)
                    },
                    // 11. Teachers
                    async {
                        runCatching {
                            val rows = supabaseApi.fetchTeachers()
                            val entities = rows
                                .filter { !it.name.isNullOrBlank() }
                                .map { dto ->
                                    val resolvedPhoto = ExternalLinks.resolveMediaUrl(dto.imageUrl).orEmpty()
                                    TeacherItem(
                                        id = dto.id.ifBlank { dto.slug.orEmpty() },
                                        name = dto.name.orEmpty().trim(),
                                        designation = dto.designation.orEmpty().trim(),
                                        department = "পদার্থবিজ্ঞান বিভাগ",
                                        qualification = dto.education.orEmpty().trim(),
                                        email = "",
                                        phone = dto.mobile.orEmpty().trim(),
                                        photoUrl = resolvedPhoto,
                                        facebookLink = dto.facebookLink.orEmpty().trim(),
                                        slug = dto.slug.orEmpty().trim(),
                                        createdAt = dto.createdAt.orEmpty().trim(),
                                        joiningDate = "",
                                        officeRoom = "",
                                        displayOrder = dto.displayOrder ?: 0
                                    ).toEntity()
                                }
                            dao.replaceTeachers(entities)
                            succeededTablesRef.incrementAndGet()
                            totalItemsRef.addAndGet(entities.size)
                        }.onFailure(::recordFailure)
                    },
                    // 12. Staff
                    async {
                        runCatching {
                            val rows = supabaseApi.fetchStaff()
                            val entities = rows
                                .filter { !it.name.isNullOrBlank() }
                                .map { dto ->
                                    val resolvedPhoto = ExternalLinks.resolveMediaUrl(dto.imageUrl).orEmpty()
                                    StaffItem(
                                        id = dto.id.ifBlank { dto.slug.orEmpty() },
                                        name = dto.name.orEmpty().trim(),
                                        designation = dto.designation.orEmpty().trim(),
                                        department = "পদার্থবিজ্ঞান বিভাগ",
                                        phone = dto.mobile.orEmpty().trim(),
                                        email = "",
                                        photoUrl = resolvedPhoto,
                                        facebookLink = dto.facebookLink.orEmpty().trim(),
                                        slug = dto.slug.orEmpty().trim(),
                                        createdAt = dto.createdAt.orEmpty().trim(),
                                        joiningDate = "",
                                        officeRoom = "",
                                        displayOrder = dto.displayOrder ?: 0
                                    ).toEntity()
                                }
                            dao.replaceStaff(entities)
                            succeededTablesRef.incrementAndGet()
                            totalItemsRef.addAndGet(entities.size)
                        }.onFailure(::recordFailure)
                    },
                    // 13a. Question Sessions
                    async {
                        runCatching {
                            val rows = supabaseApi.fetchQuestionSessions()
                            val entities = rows
                                .filter { !it.slug.isNullOrBlank() && !it.name.isNullOrBlank() }
                                .map { dto ->
                                    val resolvedCover = ExternalLinks.resolveMediaUrl(dto.coverImage).orEmpty()
                                    QuestionSessionItem(
                                        id = dto.id.ifBlank { dto.slug.orEmpty() },
                                        sessionName = dto.name.orEmpty().trim(),
                                        slug = dto.slug.orEmpty().trim(),
                                        departmentName = dto.department?.trim().orEmpty().ifBlank { "পদার্থবিজ্ঞান বিভাগ" },
                                        description = dto.description.orEmpty().trim(),
                                        coverImageUrl = resolvedCover,
                                        displayOrder = dto.displayOrder ?: 0,
                                        createdAt = dto.createdAt.orEmpty().trim()
                                    ).toEntity()
                                }
                            dao.replaceQuestionSessions(entities)
                            succeededTablesRef.incrementAndGet()
                            totalItemsRef.addAndGet(entities.size)
                        }.onFailure(::recordFailure)
                    },
                    // 13b. Question Papers
                    async {
                        runCatching {
                            val rows = supabaseApi.fetchQuestionPapers()
                            val entities = rows
                                .filter { it.id.isNotBlank() && it.sessionId.isNotBlank() }
                                .map { dto ->
                                    QuestionPaperEntity(
                                        id = dto.id,
                                        sessionId = dto.sessionId,
                                        year = (dto.year ?: 1).coerceIn(1, 4),
                                        examType = dto.examType?.trim().orEmpty().ifBlank { "incourse_1" },
                                        subjectId = dto.subjectId,
                                        subjectName = dto.subjectName.orEmpty().trim(),
                                        subjectCode = dto.subjectCode.orEmpty().trim(),
                                        examDate = dto.examDate?.trim()?.take(10).orEmpty(),
                                        imageUrlsJson = dto.imageUrlsJson,
                                        pdfUrl = dto.pdfUrl.orEmpty().trim(),
                                        createdAt = dto.createdAt.orEmpty().trim(),
                                        updatedAt = dto.updatedAt.orEmpty().trim()
                                    )
                                }
                            dao.replaceQuestionPapers(entities)
                            succeededTablesRef.incrementAndGet()
                            totalItemsRef.addAndGet(entities.size)
                        }.onFailure(::recordFailure)
                    },
                    // 13c. Question Paper Subjects
                    async {
                        runCatching {
                            val directRows = runCatching { supabaseApi.fetchQuestionPaperSubjects() }.getOrDefault(emptyList())
                            val entities: List<QuestionPaperSubjectEntity> = if (directRows.isNotEmpty()) {
                                directRows.mapNotNull { dto ->
                                    val name = dto.subjectName.orEmpty().trim()
                                    val code = dto.subjectCode.orEmpty().trim()
                                    if (name.isEmpty() && code.isEmpty()) return@mapNotNull null
                                    QuestionPaperSubjectItem(
                                        id = dto.id.ifBlank { code.ifBlank { name } },
                                        subjectName = name,
                                        subjectCode = code,
                                        year = (dto.year ?: 1).coerceIn(1, 4),
                                        yearGroup = dto.yearGroup.orEmpty().trim().ifBlank { "${dto.year ?: 1} Year" },
                                        marks = dto.marks.orEmpty().trim().ifBlank { "100" },
                                        credits = dto.credits.orEmpty().trim().ifBlank { "4" }
                                    ).toEntity()
                                }
                            } else {
                                val settingRaw = runCatching {
                                    supabaseApi.fetchSiteSetting(keyFilter = "eq.${SupabaseSchemaConfig.SETTING_QP_EDITOR_SUBJECTS}")
                                        .firstOrNull()?.value
                                }.getOrNull()
                                parseQuestionSubjectsSettingJson(settingRaw)
                            }
                            if (entities.isNotEmpty()) {
                                dao.replaceQuestionPaperSubjects(entities)
                                succeededTablesRef.incrementAndGet()
                                totalItemsRef.addAndGet(entities.size)
                            }
                        }
                    },
                    // 13d. Excluded Question Subjects
                    async {
                        runCatching {
                            val directRows = runCatching { supabaseApi.fetchQuestionExcludedSubjects() }.getOrDefault(emptyList())
                            val entities: List<QuestionExcludedSubjectEntity> = if (directRows.isNotEmpty()) {
                                directRows.mapIndexed { idx, dto ->
                                    QuestionExcludedSubjectItem(
                                        id = dto.id.ifBlank { "excl_$idx" },
                                        sessionId = dto.sessionId,
                                        sessionSlug = dto.sessionSlug.orEmpty().trim(),
                                        year = (dto.year ?: 1).coerceIn(1, 4),
                                        examType = dto.examType.orEmpty().trim(),
                                        subjectId = dto.subjectId,
                                        subjectCode = dto.subjectCode.orEmpty().trim(),
                                        subjectName = dto.subjectName.orEmpty().trim()
                                    ).toEntity()
                                }
                            } else {
                                val settingRaw = runCatching {
                                    supabaseApi.fetchSiteSetting(keyFilter = "eq.${SupabaseSchemaConfig.SETTING_QP_EXCLUDED_SUBJECTS}")
                                        .firstOrNull()?.value
                                }.getOrNull()
                                parseQuestionExcludedSettingJson(settingRaw)
                            }
                            dao.replaceQuestionExcludedSubjects(entities)
                        }
                    },
                    // 13e. Campus Map Locations (campus_locations -> site_settings.campus_locations_json fallback)
                    async {
                        runCatching {
                            val directRows = runCatching { supabaseApi.fetchCampusLocations() }.getOrDefault(emptyList())
                            val entities = if (directRows.isNotEmpty()) {
                                directRows.mapIndexedNotNull { idx, dto ->
                                    val name = dto.name.orEmpty().trim()
                                    val lat = dto.latitude
                                    val lng = dto.longitude
                                    if (name.isEmpty() || lat == null || lng == null || lat == 0.0 || lng == 0.0) {
                                        return@mapIndexedNotNull null
                                    }
                                    CampusLocationItem(
                                        id = dto.id.ifBlank { "loc_$idx" },
                                        name = name,
                                        category = CampusLocationCategory.fromCode(dto.category),
                                        latitude = lat,
                                        longitude = lng,
                                        description = dto.description.orEmpty().trim(),
                                        iconName = dto.iconName.orEmpty().trim(),
                                        orderIndex = dto.orderIndex ?: idx
                                    ).toEntity()
                                }
                            } else {
                                val settingRaw = runCatching {
                                    supabaseApi.fetchSiteSetting(
                                        keyFilter = "eq.${SupabaseSchemaConfig.SETTING_CAMPUS_LOCATIONS_JSON}"
                                    ).firstOrNull()?.value
                                }.getOrNull()
                                parseCampusLocationsSettingJson(settingRaw)
                            }
                            if (entities.isNotEmpty()) {
                                dao.replaceCampusLocations(entities)
                                succeededTablesRef.incrementAndGet()
                                totalItemsRef.addAndGet(entities.size)
                            }
                        }
                    },
                    // 13f. College Leadership & Welcome Messages
                    async {
                        runCatching {
                            val rows = supabaseApi.fetchLeadership()
                            val entities = rows.mapIndexedNotNull { idx, dto ->
                                val name = dto.name.orEmpty().trim()
                                val designation = dto.designation.orEmpty().trim()
                                if (name.isEmpty()) return@mapIndexedNotNull null
                                val numericOrder = dto.id.toIntOrNull() ?: (idx + 1)
                                LeadershipProfileItem(
                                    id = dto.id.ifBlank { "lead_$idx" },
                                    name = name,
                                    designation = designation,
                                    imageUrl = ExternalLinks.resolveMediaUrl(dto.imageUrl).orEmpty(),
                                    phone = dto.phone.orEmpty().trim(),
                                    facebookLink = dto.facebookLink.orEmpty().trim(),
                                    message = dto.message.orEmpty().trim(),
                                    videoUrl = dto.videoUrl.orEmpty().trim(),
                                    sortOrder = numericOrder
                                ).toEntity()
                            }
                            if (entities.isNotEmpty()) {
                                dao.replaceLeadershipProfiles(entities)
                                succeededTablesRef.incrementAndGet()
                                totalItemsRef.addAndGet(entities.size)
                            }
                        }
                    },
                    // 13g. Daily Science Quotes (physics_quotes)
                    async {
                        runCatching {
                            val rows = supabaseApi.fetchPhysicsQuotes()
                            val entities = rows.mapIndexedNotNull { idx, dto ->
                                val bn = DailyQuoteLogic.sanitizeQuoteText(dto.quoteTextBn.orEmpty())
                                val en = DailyQuoteLogic.sanitizeQuoteText(dto.quoteText.orEmpty())
                                val author = dto.authorName.orEmpty().trim()
                                if ((bn.isEmpty() && en.isEmpty()) || author.isEmpty()) return@mapIndexedNotNull null
                                PhysicsQuoteItem(
                                    id = dto.id.ifBlank { "quote_$idx" },
                                    quoteTextEn = en,
                                    quoteTextBn = bn.ifBlank { en },
                                    authorName = author,
                                    authorImageUrl = ExternalLinks.resolveMediaUrl(dto.authorImageUrl).orEmpty(),
                                    createdAt = dto.createdAt.orEmpty().trim()
                                ).toEntity()
                            }
                            if (entities.isNotEmpty()) {
                                dao.replacePhysicsQuotes(entities)
                                succeededTablesRef.incrementAndGet()
                                totalItemsRef.addAndGet(entities.size)
                            }
                        }
                    },
                    // 13h. Blood Donors (students table — read-only, excludes password)
                    async {
                        runCatching {
                            val rows = runCatching { supabaseApi.fetchBloodDonors() }
                                .getOrElse { supabaseApi.fetchBloodDonorsBasic() }
                            val entities = rows.mapNotNull { dto ->
                                val bg = BloodSearchLogic.cleanBloodGroup(dto.bloodGroup)
                                val name = dto.name.orEmpty().trim()
                                if (bg.isEmpty() || name.isEmpty()) return@mapNotNull null
                                BloodDonorItem(
                                    id = dto.id.ifBlank { "${dto.roll.orEmpty()}_${dto.session.orEmpty()}" },
                                    roll = dto.roll.orEmpty().trim(),
                                    name = name,
                                    session = dto.session.orEmpty().trim(),
                                    currentYear = dto.currentYear ?: 0,
                                    mobile = dto.mobile.orEmpty().trim(),
                                    bloodGroup = bg,
                                    availabilityStatus = dto.availabilityStatus?.trim().orEmpty().ifBlank { "available" },
                                    imageUrl = ExternalLinks.resolveMediaUrl(dto.imageUrl).orEmpty(),
                                    addressPresent = dto.addressPresent.orEmpty().trim(),
                                    addressPerm = dto.addressPerm.orEmpty().trim(),
                                    lastDonationDate = dto.lastDonationDate.orEmpty().trim().take(10),
                                    totalDonations = (dto.totalDonations ?: 0).coerceAtLeast(0),
                                    willingToDonate = dto.willingToDonate ?: true,
                                    hidePhone = dto.hidePhone ?: false
                                ).toEntity()
                            }
                            if (entities.isNotEmpty()) {
                                dao.replaceBloodDonors(entities)
                                succeededTablesRef.incrementAndGet()
                                totalItemsRef.addAndGet(entities.size)
                            }
                        }
                    },
                    // 13i. Blood Banner Slides
                    async {
                        runCatching {
                            val rows = supabaseApi.fetchBloodBannerSlides()
                            val entities = rows.mapIndexedNotNull { idx, dto ->
                                val img = ExternalLinks.resolveMediaUrl(dto.imageUrl).orEmpty()
                                if (img.isEmpty()) return@mapIndexedNotNull null
                                BloodBannerSlideItem(
                                    id = dto.id.ifBlank { "bslide_$idx" },
                                    imageUrl = img,
                                    title = dto.title.orEmpty().trim(),
                                    createdAt = dto.createdAt.orEmpty().trim()
                                ).toEntity()
                            }
                            if (entities.isNotEmpty()) {
                                dao.replaceBloodBannerSlides(entities)
                                succeededTablesRef.incrementAndGet()
                                totalItemsRef.addAndGet(entities.size)
                            }
                        }
                    },
                    // 13j. Blood Campaigns
                    async {
                        runCatching {
                            val rows = supabaseApi.fetchBloodCampaigns()
                            val entities = rows.mapIndexedNotNull { idx, dto ->
                                val title = dto.title.orEmpty().trim()
                                if (title.isEmpty()) return@mapIndexedNotNull null
                                BloodCampaignItem(
                                    id = dto.id.ifBlank { "bcamp_$idx" },
                                    title = title,
                                    startDate = dto.startDate.orEmpty().trim().take(10),
                                    endDate = dto.endDate.orEmpty().trim().take(10),
                                    isActive = dto.isActive ?: true,
                                    description = dto.description.orEmpty().trim(),
                                    prizes = emptyList(),
                                    createdAt = dto.createdAt.orEmpty().trim()
                                ).toEntity(
                                    if (dto.prizeImagesJson.contains("data:image", ignoreCase = true)) ""
                                    else dto.prizeImagesJson
                                )
                            }
                            if (entities.isNotEmpty()) {
                                dao.replaceBloodCampaigns(entities)
                                succeededTablesRef.incrementAndGet()
                                totalItemsRef.addAndGet(entities.size)
                            }
                        }
                    },
                    // 13k. Blood Donations (approved records used for leaderboard & activity chart)
                    async {
                        runCatching {
                            val rows = supabaseApi.fetchBloodDonations()
                            val entities = rows.mapIndexedNotNull { idx, dto ->
                                val roll = dto.studentRoll.orEmpty().trim()
                                if (roll.isEmpty()) return@mapIndexedNotNull null
                                BloodDonationItem(
                                    id = dto.id.ifBlank { "bdon_$idx" },
                                    studentRoll = roll,
                                    studentName = dto.studentName.orEmpty().trim(),
                                    studentSession = dto.studentSession.orEmpty().trim(),
                                    donationDate = dto.donationDate.orEmpty().trim().take(10),
                                    location = dto.location.orEmpty().trim(),
                                    status = dto.status.orEmpty().trim().ifBlank { "pending" },
                                    campaignId = dto.campaignId,
                                    createdAt = dto.createdAt.orEmpty().trim()
                                ).toEntity()
                            }
                            if (entities.isNotEmpty()) {
                                dao.replaceBloodDonations(entities)
                                succeededTablesRef.incrementAndGet()
                                totalItemsRef.addAndGet(entities.size)
                            }
                        }
                    },
                    // 14. Bogura Weather
                    async { runCatching { refreshBoguraWeather() } },
                    // 15. Optional Google Calendar Public Holidays
                    async {
                        runCatching {
                            val nowDate = java.time.LocalDate.now()
                            refreshGoogleHolidaysForMonth(nowDate.year, nowDate.monthValue)
                        }
                    }
                )
                tasks.awaitAll()
            }

            if (collectedResources.isNotEmpty()) {
                dao.replaceStudyResources(collectedResources.toList())
            }

            val succeededTables = succeededTablesRef.get()
            val totalItems = totalItemsRef.get()
            val firstError = firstErrorRef.get()

            if (succeededTables == 0) {
                val existing = dao.getSyncMetadataSnapshot(KEY_GLOBAL)
                val msg = if (firstError is IOException) {
                    "Network error — cached data active"
                } else {
                    firstError?.localizedMessage?.take(120) ?: "Sync failed"
                }
                dao.upsertSyncMetadata(
                    SyncMetadata(
                        entityKey = KEY_GLOBAL,
                        lastSuccessEpochMs = existing?.lastSuccessEpochMs ?: 0L,
                        lastStatus = SyncStatus.ERROR,
                        lastMessage = msg
                    ).toEntity()
                )
                return@withContext SyncOutcome.Error(msg, isRetryable = firstError is IOException)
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

    private fun parseQuestionSubjectsSettingJson(raw: String?): List<QuestionPaperSubjectEntity> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val name = obj.optString("subject_name").trim()
                    val code = obj.optString("subject_code").trim()
                    if (name.isEmpty() && code.isEmpty()) continue
                    val year = obj.optInt("year", 1).coerceIn(1, 4)
                    add(
                        QuestionPaperSubjectItem(
                            id = obj.optString("id").ifBlank { code.ifBlank { "qps_$i" } },
                            subjectName = name,
                            subjectCode = code,
                            year = year,
                            yearGroup = obj.optString("year_group").trim().ifBlank { "$year Year" },
                            marks = obj.optString("marks").trim().ifBlank { "100" },
                            credits = obj.optString("credits").trim().ifBlank { "4" }
                        ).toEntity()
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun parseQuestionExcludedSettingJson(raw: String?): List<QuestionExcludedSubjectEntity> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        QuestionExcludedSubjectItem(
                            id = obj.optString("id").ifBlank { "qpe_$i" },
                            sessionId = obj.optString("session_id").trim(),
                            sessionSlug = obj.optString("session_slug").trim(),
                            year = obj.optInt("year", 1).coerceIn(1, 4),
                            examType = obj.optString("exam_type").trim(),
                            subjectId = obj.optString("subject_id").trim(),
                            subjectCode = obj.optString("subject_code").trim(),
                            subjectName = obj.optString("subject_name").trim()
                        ).toEntity()
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun parseCampusLocationsSettingJson(raw: String?): List<com.example.data.local.CampusLocationEntity> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val name = obj.optString("name").trim()
                    val lat = obj.optDouble("latitude", Double.NaN)
                    val lng = obj.optDouble("longitude", Double.NaN)
                    if (name.isEmpty() || lat.isNaN() || lng.isNaN() || lat == 0.0 || lng == 0.0) continue
                    add(
                        CampusLocationItem(
                            id = obj.optString("id").ifBlank { "loc_$i" },
                            name = name,
                            category = CampusLocationCategory.fromCode(obj.optString("category")),
                            latitude = lat,
                            longitude = lng,
                            description = obj.optString("description").trim(),
                            iconName = obj.optString("icon_name").trim(),
                            orderIndex = obj.optInt("order_index", i)
                        ).toEntity()
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    override suspend fun refreshGoogleHolidaysForMonth(year: Int, month: Int) = withContext(Dispatchers.IO) {
        if (!supabaseConfig.isGoogleCalendarConfigured || !isNetworkAvailable()) return@withContext
        runCatching {
            val ym = java.time.YearMonth.of(year, month)
            val startIso = ym.atDay(1).atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toString()
            val endIso = ym.atEndOfMonth().atTime(23, 59, 59).atOffset(java.time.ZoneOffset.UTC).toInstant().toString()
            val resp = googleCalendarApi.fetchPublicHolidays(
                apiKey = supabaseConfig.googleCalendarApiKey,
                timeMinIso = startIso,
                timeMaxIso = endIso
            )
            val items = resp.items.orEmpty().mapNotNull { item ->
                val rawDate = item.start?.date ?: item.start?.dateTime
                val date = AcademicCalendarLogic.normalizeToLocalDate(rawDate) ?: return@mapNotNull null
                val title = item.summary?.trim().orEmpty()
                if (title.isEmpty()) return@mapNotNull null
                val dateIso = date.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)
                val stableId = item.id?.takeIf(String::isNotBlank) ?: "${dateIso}_${title.hashCode()}"
                GoogleHolidayEntity(id = stableId, dateIso = dateIso, title = title)
            }
            if (items.isNotEmpty()) {
                dao.insertGoogleHolidays(items)
            }
        }
        Unit
    }

    override suspend fun refreshBoguraWeather(): Unit = withContext(Dispatchers.IO) {
        var lastError: Throwable? = null
        repeat(2) { attempt ->
            val result = runCatching {
                val resp = weatherApi.fetchBoguraWeather()
                val cur = resp.current ?: error("Missing current weather payload")
                val temp = cur.temperature2m ?: error("Missing temperature value")
                BoguraWeatherInfo(
                    temperatureC = temp,
                    weatherCode = cur.weatherCode,
                    windSpeedKmh = cur.windSpeed10m ?: 0.0,
                    sunriseIso = resp.daily?.sunrise?.firstOrNull().orEmpty(),
                    sunsetIso = resp.daily?.sunset?.firstOrNull().orEmpty(),
                    updatedAtEpochMs = System.currentTimeMillis()
                )
            }
            val info = result.getOrNull()
            if (info != null) {
                preferencesRepository.saveBoguraWeather(info)
                return@withContext
            }
            lastError = result.exceptionOrNull()
            if (attempt == 0) delay(1200L)
        }
        if (lastError != null) {
            // Silent offline fallback: keep cached weather in DataStore
        }
    }

    override suspend fun checkForAppUpdate(): UpdateCheckResult = withContext(Dispatchers.IO) {
        val baseUrl = supabaseConfig.effectiveUpdateCheckUrl
        if (!isNetworkAvailable()) {
            return@withContext UpdateCheckResult.Error(
                "ইন্টারনেট সংযোগ নেই"
            )
        }
        try {
            val nowMs = System.currentTimeMillis()
            val separator = if (baseUrl.contains("?")) "&" else "?"
            val cacheBustedUrl = "$baseUrl${separator}t=${nowMs / 1000L}"
            val manifest = updateCheckApi.fetchManifest(cacheBustedUrl)
            if (manifest.latestVersionCode <= 0) {
                return@withContext UpdateCheckResult.Error(
                    "আপডেট JSON ফরম্যাট সঠিক নয় (latestVersionCode missing)"
                )
            }
            val hasUpdate = AcademicScheduleLogic.isNewerAppVersion(
                currentVersionCode = BuildConfig.VERSION_CODE,
                currentVersionName = BuildConfig.VERSION_NAME,
                latestVersionCode = manifest.latestVersionCode,
                latestVersionName = manifest.latestVersionName
            )
            if (hasUpdate) {
                val safeHttps = AcademicScheduleLogic.safeHttpsUrlOrNull(manifest.downloadUrl)
                val trustedHost = safeHttps != null && AcademicScheduleLogic.isTrustedApkDownloadUrl(safeHttps)
                val safeApkUrl = safeHttps ?: AppEndpoints.WEBSITE_BASE_URL
                val safeReleasePageUrl = AcademicScheduleLogic.safeHttpsUrlOrNull(manifest.releasePageUrl).orEmpty()
                val normalizedSha = manifest.sha256.trim().lowercase()
                    .takeIf { it.matches(Regex("^[0-9a-f]{64}$")) }
                    .orEmpty()
                UpdateCheckResult.UpdateAvailable(
                    latestVersionName = manifest.latestVersionName.ifBlank { "v${manifest.latestVersionCode}" },
                    latestVersionCode = manifest.latestVersionCode,
                    apkUrl = safeApkUrl,
                    releaseNotes = manifest.releaseNotes,
                    forceUpdate = manifest.forceUpdate,
                    releasePageUrl = safeReleasePageUrl,
                    fileSizeBytes = manifest.fileSizeBytes.coerceAtLeast(0L),
                    sha256 = normalizedSha,
                    publishedAt = manifest.publishedAt.trim(),
                    isTrustedHost = trustedHost,
                    checkedAtEpochMs = nowMs
                )
            } else {
                UpdateCheckResult.UpToDate(
                    currentVersionName = BuildConfig.VERSION_NAME,
                    checkedAtEpochMs = nowMs
                )
            }
        } catch (e: com.squareup.moshi.JsonDataException) {
            UpdateCheckResult.Error("সার্ভারের JSON ফরম্যাট সঠিক নয়")
        } catch (e: com.squareup.moshi.JsonEncodingException) {
            UpdateCheckResult.Error("সার্ভার থেকে সঠিক JSON পাওয়া যায়নি")
        } catch (e: IOException) {
            UpdateCheckResult.Error("নেটওয়ার্ক সমস্যার কারণে আপডেট চেক করা যায়নি")
        } catch (e: retrofit2.HttpException) {
            UpdateCheckResult.Error("সার্ভার এরর (HTTP ${e.code()})")
        } catch (e: Exception) {
            UpdateCheckResult.Error(e.localizedMessage?.take(100) ?: "আপডেট চেক করা যায়নি")
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
