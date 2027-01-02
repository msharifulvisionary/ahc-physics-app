package com.example.ui.viewmodel

import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AHCPhysicsApplication
import com.example.data.local.PreferencesRepository
import com.example.data.repository.AcademicRepository
import com.example.domain.model.AcademicHoliday
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.AcademicYear
import com.example.domain.model.BloodBannerSlideItem
import com.example.domain.model.BloodCampaignItem
import com.example.domain.model.BloodDonationItem
import com.example.domain.model.BloodDonorItem
import com.example.domain.model.BoguraWeatherInfo
import com.example.domain.model.BookImageItem
import com.example.domain.model.CampusLocationItem
import com.example.domain.model.ClassRoutine
import com.example.domain.model.ClassScheduleHighlight
import com.example.domain.model.DayHolidayStatus
import com.example.domain.model.ExamCountdown
import com.example.domain.model.ExamGalleryItem
import com.example.domain.model.ExamGroup
import com.example.domain.model.ExamInfo
import com.example.domain.model.ExamSubjectItem
import com.example.domain.model.GoogleHolidayItem
import com.example.domain.model.HeroSlide
import com.example.domain.model.HolidayScheduleLogic
import com.example.domain.model.LeadershipProfileItem
import com.example.domain.model.NewsArticle
import com.example.domain.model.Notice
import com.example.domain.model.PhysicsQuoteItem
import com.example.domain.model.QuestionExcludedSubjectItem
import com.example.domain.model.QuestionPaperItem
import com.example.domain.model.QuestionPaperSubjectItem
import com.example.domain.model.QuestionSessionItem
import com.example.domain.model.ScrollingUpdate
import com.example.domain.model.StaffItem
import com.example.domain.model.StudyNote
import com.example.domain.model.SubjectSyllabusItem
import com.example.domain.model.SyllabusSubjectItem
import com.example.domain.model.SyncMetadata
import com.example.domain.model.SyncOutcome
import com.example.domain.model.SyncStatus
import com.example.domain.model.TeacherItem
import com.example.domain.model.AppUpdateDownloadState
import com.example.domain.model.UpdateCheckResult
import com.example.domain.model.UserPreferences
import com.example.domain.model.WidgetThemeMode
import com.example.util.AppIconManager
import com.example.util.AppIconStyle
import com.example.util.AppUpdateDownloadManager
import com.example.util.AppUpdateNotificationManager
import com.example.widget.WidgetUpdater
import com.example.worker.SyncScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate

data class AppUiState(
    val preferences: UserPreferences = UserPreferences(),
    val isBackendConfigured: Boolean = false,
    val isUpdateCheckConfigured: Boolean = false,
    val isSyncing: Boolean = false,
    val syncMetadata: SyncMetadata = SyncMetadata("global", 0L, SyncStatus.UNCONFIGURED, ""),
    // Home Summary & Classes (may be temporarily switched or aligned with saved default year)
    val homeActiveYear: AcademicYear = AcademicYear.FIRST,
    val routines: List<ClassRoutine> = emptyList(),
    val todayHighlight: ClassScheduleHighlight = ClassScheduleHighlight(null, null, emptyList()),
    val todayHolidayStatus: DayHolidayStatus = HolidayScheduleLogic.resolveDayHolidayStatus(LocalDate.now(), emptyList()),
    // Routine Screen Browsing State (separate from saved default preferences.academicYear)
    val routineBrowsingYear: AcademicYear = AcademicYear.FIRST,
    val routineScreenRoutines: List<ClassRoutine> = emptyList(),
    val selectedDate: LocalDate = LocalDate.now(),
    val selectedDayOfWeek: DayOfWeek = LocalDate.now().dayOfWeek,
    val selectedDateHolidayStatus: DayHolidayStatus = HolidayScheduleLogic.resolveDayHolidayStatus(LocalDate.now(), emptyList()),
    // Home Ticker, Slides, Weather, Holidays
    val scrollingUpdates: List<ScrollingUpdate> = emptyList(),
    val marqueeDurationSeconds: Int = 45,
    val heroSlides: List<HeroSlide> = emptyList(),
    val holidays: List<AcademicHoliday> = emptyList(),
    val boguraWeather: BoguraWeatherInfo = BoguraWeatherInfo(),
    // Academic Content
    val notices: List<Notice> = emptyList(),
    val exams: List<ExamInfo> = emptyList(),
    val upcomingExamCountdown: ExamCountdown? = null,
    val examGroups: List<ExamGroup> = emptyList(),
    val examSubjects: List<ExamSubjectItem> = emptyList(),
    val examGallery: List<ExamGalleryItem> = emptyList(),
    val newsArticles: List<NewsArticle> = emptyList(),
    val studyNotes: List<StudyNote> = emptyList(),
    val syllabusSubjects: List<SyllabusSubjectItem> = emptyList(),
    val bookImages: List<BookImageItem> = emptyList(),
    val bookListSubjects: List<SubjectSyllabusItem> = emptyList(),
    val teachers: List<TeacherItem> = emptyList(),
    val staff: List<StaffItem> = emptyList(),
    val googleHolidays: List<GoogleHolidayItem> = emptyList(),
    val questionSessions: List<QuestionSessionItem> = emptyList(),
    val questionPapers: List<QuestionPaperItem> = emptyList(),
    val questionPaperSubjects: List<QuestionPaperSubjectItem> = emptyList(),
    val questionExcludedSubjects: List<QuestionExcludedSubjectItem> = emptyList(),
    val campusLocations: List<CampusLocationItem> = emptyList(),
    val leadershipProfiles: List<LeadershipProfileItem> = emptyList(),
    val physicsQuotes: List<PhysicsQuoteItem> = emptyList(),
    val bloodDonors: List<BloodDonorItem> = emptyList(),
    val bloodBannerSlides: List<BloodBannerSlideItem> = emptyList(),
    val bloodCampaigns: List<BloodCampaignItem> = emptyList(),
    val bloodDonations: List<BloodDonationItem> = emptyList(),
    val lastSyncToastMessage: String? = null,
    val updateCheckResult: UpdateCheckResult = UpdateCheckResult.Idle,
    val autoUpdateCheckEnabled: Boolean = true,
    val lastUpdateCheckEpochMs: Long = 0L,
    val updateDownloadState: AppUpdateDownloadState = AppUpdateDownloadState.Idle,
    val justUpdatedToVersion: String? = null
)

private data class AcademicCatalogBundle(
    val examGroups: List<ExamGroup>,
    val examSubjects: List<ExamSubjectItem>,
    val examGallery: List<ExamGalleryItem>,
    val newsArticles: List<NewsArticle>,
    val studyNotes: List<StudyNote>
)

private data class CoreAcademicBundle(
    val prefs: UserPreferences,
    val routines: List<ClassRoutine>,
    val notices: List<Notice>,
    val exams: List<ExamInfo>,
    val syncMetadata: SyncMetadata
)

private data class HomeLiveBundle(
    val scrollingUpdates: List<ScrollingUpdate>,
    val marqueeDurationSeconds: Int,
    val heroSlides: List<HeroSlide>,
    val holidays: List<AcademicHoliday>,
    val boguraWeather: BoguraWeatherInfo,
    val campusLocations: List<CampusLocationItem>,
    val leadershipProfiles: List<LeadershipProfileItem>,
    val physicsQuotes: List<PhysicsQuoteItem>,
    val bloodDonors: List<BloodDonorItem>,
    val bloodBannerSlides: List<BloodBannerSlideItem>,
    val bloodCampaigns: List<BloodCampaignItem>,
    val bloodDonations: List<BloodDonationItem>
)

private data class ReferenceCatalogBundle(
    val syllabusSubjects: List<SyllabusSubjectItem>,
    val bookImages: List<BookImageItem>,
    val bookListSubjects: List<SubjectSyllabusItem>,
    val teachers: List<TeacherItem>,
    val staff: List<StaffItem>,
    val googleHolidays: List<GoogleHolidayItem>,
    val questionSessions: List<QuestionSessionItem>,
    val questionPapers: List<QuestionPaperItem>,
    val questionPaperSubjects: List<QuestionPaperSubjectItem>,
    val questionExcludedSubjects: List<QuestionExcludedSubjectItem>
)

private data class UiControlBundle(
    val isSyncing: Boolean,
    val selectedDate: LocalDate,
    val homePreviewYear: AcademicYear?,
    val routinePreviewYear: AcademicYear?,
    val toastMessage: String?,
    val updateResult: UpdateCheckResult,
    val autoUpdateCheckEnabled: Boolean,
    val lastUpdateCheckEpochMs: Long,
    val updateDownloadState: AppUpdateDownloadState,
    val justUpdatedToVersion: String?
)

class AppViewModel(
    application: Application,
    private val repository: AcademicRepository,
    private val preferencesRepository: PreferencesRepository
) : AndroidViewModel(application) {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _homePreviewYear = MutableStateFlow<AcademicYear?>(null)
    private val _routinePreviewYear = MutableStateFlow<AcademicYear?>(null)
    private val _lastToastMessage = MutableStateFlow<String?>(null)
    private val _updateCheckResult = MutableStateFlow<UpdateCheckResult>(UpdateCheckResult.Idle)
    private val _updateDownloadState = MutableStateFlow<AppUpdateDownloadState>(AppUpdateDownloadState.Idle)
    private var downloadPollingJob: Job? = null

    private val coreBundleFlow = combine(
        preferencesRepository.preferencesFlow,
        repository.observeRoutines(),
        repository.observeNotices(),
        repository.observeExams(),
        repository.observeGlobalSyncMetadata()
    ) { prefs, routines, notices, exams, syncMeta ->
        CoreAcademicBundle(prefs, routines, notices, exams, syncMeta)
    }

    private val catalogBundleFlow = combine(
        repository.observeExamGroups(),
        repository.observeExamSubjects(),
        repository.observeExamGallery(),
        repository.observeNewsArticles(),
        repository.observeStudyNotes()
    ) { groups, subjects, gallery, news, notes ->
        AcademicCatalogBundle(groups, subjects, gallery, news, notes)
    }

    private val referenceBundleFlow = combine(
        combine(
            repository.observeSyllabusSubjects(),
            repository.observeBookImages(),
            repository.observeSubjects(),
            repository.observeTeachers(),
            repository.observeStaff()
        ) { syllabus, books, bookSubjects, teachers, staff ->
            ReferenceCatalogBundle(
                syllabusSubjects = syllabus,
                bookImages = books,
                bookListSubjects = bookSubjects,
                teachers = teachers,
                staff = staff,
                googleHolidays = emptyList(),
                questionSessions = emptyList(),
                questionPapers = emptyList(),
                questionPaperSubjects = emptyList(),
                questionExcludedSubjects = emptyList()
            )
        },
        combine(
            repository.observeGoogleHolidays(),
            repository.observeQuestionSessions(),
            repository.observeQuestionPapers(),
            repository.observeQuestionPaperSubjects(),
            repository.observeQuestionExcludedSubjects()
        ) { gHolidays, qSessions, qPapers, qSubjects, qExcluded ->
            listOf(gHolidays, qSessions, qPapers, qSubjects, qExcluded)
        }
    ) { base, extras ->
        @Suppress("UNCHECKED_CAST")
        base.copy(
            googleHolidays = extras[0] as List<GoogleHolidayItem>,
            questionSessions = extras[1] as List<QuestionSessionItem>,
            questionPapers = extras[2] as List<QuestionPaperItem>,
            questionPaperSubjects = extras[3] as List<QuestionPaperSubjectItem>,
            questionExcludedSubjects = extras[4] as List<QuestionExcludedSubjectItem>
        )
    }

    private val homeLiveBundleFlow = combine(
        combine(
            repository.observeScrollingUpdates(),
            preferencesRepository.marqueeDurationFlow,
            repository.observeHeroSlides(),
            repository.observeHolidays(),
            preferencesRepository.weatherFlow
        ) { updates, duration, slides, holidays, weather ->
            HomeLiveBundle(
                scrollingUpdates = updates,
                marqueeDurationSeconds = duration,
                heroSlides = slides,
                holidays = holidays,
                boguraWeather = weather,
                campusLocations = emptyList(),
                leadershipProfiles = emptyList(),
                physicsQuotes = emptyList(),
                bloodDonors = emptyList(),
                bloodBannerSlides = emptyList(),
                bloodCampaigns = emptyList(),
                bloodDonations = emptyList()
            )
        },
        combine(
            repository.observeCampusLocations(),
            repository.observeLeadershipProfiles(),
            repository.observePhysicsQuotes()
        ) { locations, leadership, quotes ->
            Triple(locations, leadership, quotes)
        },
        combine(
            repository.observeBloodDonors(),
            repository.observeBloodBannerSlides(),
            repository.observeBloodCampaigns(),
            repository.observeBloodDonations()
        ) { donors, slides, campaigns, donations ->
            listOf(donors, slides, campaigns, donations)
        }
    ) { bundle, extras, blood ->
        @Suppress("UNCHECKED_CAST")
        bundle.copy(
            campusLocations = extras.first,
            leadershipProfiles = extras.second,
            physicsQuotes = extras.third,
            bloodDonors = blood[0] as List<BloodDonorItem>,
            bloodBannerSlides = blood[1] as List<BloodBannerSlideItem>,
            bloodCampaigns = blood[2] as List<BloodCampaignItem>,
            bloodDonations = blood[3] as List<BloodDonationItem>
        )
    }

    private val controlsBundleFlow = combine(
        repository.isSyncing,
        _selectedDate,
        combine(_homePreviewYear, _routinePreviewYear) { h, r -> h to r },
        _lastToastMessage,
        combine(
            _updateCheckResult,
            preferencesRepository.autoUpdateCheckEnabledFlow,
            preferencesRepository.lastUpdateCheckEpochMsFlow,
            _updateDownloadState,
            preferencesRepository.justUpdatedVersionNameFlow
        ) { result, autoCheck, lastCheckMs, dlState, justUpdated ->
            listOf(result, autoCheck, lastCheckMs, dlState, justUpdated)
        }
    ) { isSyncing, selectedDate, years, toastMessage, updateMeta ->
        UiControlBundle(
            isSyncing = isSyncing,
            selectedDate = selectedDate,
            homePreviewYear = years.first,
            routinePreviewYear = years.second,
            toastMessage = toastMessage,
            updateResult = updateMeta[0] as UpdateCheckResult,
            autoUpdateCheckEnabled = updateMeta[1] as Boolean,
            lastUpdateCheckEpochMs = updateMeta[2] as Long,
            updateDownloadState = updateMeta[3] as AppUpdateDownloadState,
            justUpdatedToVersion = updateMeta[4] as String?
        )
    }

    val uiState: StateFlow<AppUiState> = combine(
        coreBundleFlow,
        catalogBundleFlow,
        referenceBundleFlow,
        homeLiveBundleFlow,
        controlsBundleFlow
    ) { core, catalog, reference, homeLive, controls ->
        val prefs = core.prefs
        val homeYear = controls.homePreviewYear ?: prefs.academicYear
        val routineYear = controls.routinePreviewYear ?: prefs.academicYear

        val homeRoutines = filterRoutinesByYearAndSession(core.routines, homeYear, prefs.academicSession)
        val routineRoutines = filterRoutinesByYearAndSession(core.routines, routineYear, prefs.academicSession)

        val todayDate = LocalDate.now()
        val todayHighlight = AcademicScheduleLogic.resolveTodayHighlight(
            homeRoutines.filter { it.dayOfWeek == todayDate.dayOfWeek.value }
        )
        val todayHolidayStatus = HolidayScheduleLogic.resolveDayHolidayStatus(todayDate, homeLive.holidays)
        val selectedDateHolidayStatus = HolidayScheduleLogic.resolveDayHolidayStatus(
            controls.selectedDate,
            homeLive.holidays
        )

        val yearExams = core.exams.filter { exam ->
            exam.academicYear.equals(prefs.academicYear.code, ignoreCase = true) ||
                exam.academicYear.equals("all", ignoreCase = true) ||
                exam.academicYear.isBlank()
        }

        AppUiState(
            preferences = prefs,
            isBackendConfigured = repository.isBackendConfigured,
            isUpdateCheckConfigured = repository.isUpdateCheckConfigured,
            isSyncing = controls.isSyncing,
            syncMetadata = core.syncMetadata,
            homeActiveYear = homeYear,
            routines = homeRoutines,
            todayHighlight = todayHighlight,
            todayHolidayStatus = todayHolidayStatus,
            routineBrowsingYear = routineYear,
            routineScreenRoutines = routineRoutines,
            selectedDate = controls.selectedDate,
            selectedDayOfWeek = controls.selectedDate.dayOfWeek,
            selectedDateHolidayStatus = selectedDateHolidayStatus,
            scrollingUpdates = homeLive.scrollingUpdates,
            marqueeDurationSeconds = homeLive.marqueeDurationSeconds,
            heroSlides = homeLive.heroSlides,
            holidays = homeLive.holidays,
            boguraWeather = homeLive.boguraWeather,
            notices = core.notices,
            exams = yearExams,
            upcomingExamCountdown = AcademicScheduleLogic.nextUpcomingExam(yearExams),
            examGroups = catalog.examGroups,
            examSubjects = catalog.examSubjects,
            examGallery = catalog.examGallery,
            newsArticles = catalog.newsArticles,
            studyNotes = catalog.studyNotes,
            syllabusSubjects = reference.syllabusSubjects,
            bookImages = reference.bookImages,
            bookListSubjects = reference.bookListSubjects,
            teachers = reference.teachers,
            staff = reference.staff,
            googleHolidays = reference.googleHolidays,
            questionSessions = reference.questionSessions,
            questionPapers = reference.questionPapers,
            questionPaperSubjects = reference.questionPaperSubjects,
            questionExcludedSubjects = reference.questionExcludedSubjects,
            campusLocations = homeLive.campusLocations,
            leadershipProfiles = homeLive.leadershipProfiles,
            physicsQuotes = homeLive.physicsQuotes,
            bloodDonors = homeLive.bloodDonors,
            bloodBannerSlides = homeLive.bloodBannerSlides,
            bloodCampaigns = homeLive.bloodCampaigns,
            bloodDonations = homeLive.bloodDonations,
            lastSyncToastMessage = controls.toastMessage,
            updateCheckResult = controls.updateResult,
            autoUpdateCheckEnabled = controls.autoUpdateCheckEnabled,
            lastUpdateCheckEpochMs = controls.lastUpdateCheckEpochMs,
            updateDownloadState = controls.updateDownloadState,
            justUpdatedToVersion = controls.justUpdatedToVersion
        )
    }
        .conflate()
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppUiState(
                isBackendConfigured = repository.isBackendConfigured,
                isUpdateCheckConfigured = repository.isUpdateCheckConfigured
            )
        )

    init {
        // Handle post-upgrade cleanup/success detection and restore any pending APK download,
        // then stagger network tasks so the first frame paints instantly from local cache.
        viewModelScope.launch {
            handlePostUpgradeResetIfNeeded()
            restoreActiveUpdateDownload()
        }
        viewModelScope.launch {
            delay(400L)
            runCatching { repository.refreshBoguraWeather() }
        }
        if (repository.isBackendConfigured) {
            viewModelScope.launch {
                delay(900L)
                runCatching {
                    val meta = repository.getGlobalSyncMetadataSnapshot()
                    val isStale = System.currentTimeMillis() - meta.lastSuccessEpochMs > 15 * 60 * 1000L
                    if (meta.lastSuccessEpochMs == 0L || isStale) {
                        val outcome = repository.syncAll()
                        runCatching { WidgetUpdater.updateAllWidgets(getApplication()) }
                        if (outcome is SyncOutcome.Error) {
                            _lastToastMessage.value = outcome.message
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            delay(2200L)
            runCatching {
                if (preferencesRepository.isAutoUpdateCheckEnabled()) {
                    val lastCheck = preferencesRepository.getLastUpdateCheckEpochMs()
                    val sixHoursMs = 6L * 60L * 60L * 1000L
                    if (lastCheck == 0L || (System.currentTimeMillis() - lastCheck) >= sixHoursMs) {
                        performUpdateCheck(silent = true)
                    }
                }
            }
        }
    }

    private fun filterRoutinesByYearAndSession(
        all: List<ClassRoutine>,
        year: AcademicYear,
        session: String
    ): List<ClassRoutine> = all.filter { item ->
        item.academicYear.equals(year.code, ignoreCase = true) ||
            item.academicYear.equals("all", ignoreCase = true)
    }.filter { item ->
        session.equals("All", ignoreCase = true) ||
            item.session.isBlank() ||
            item.session.equals(session, ignoreCase = true)
    }

    fun observeNoticeById(id: String): Flow<Notice?> = repository.observeNoticeById(id)

    fun observeNewsById(id: String): Flow<NewsArticle?> = repository.observeNewsById(id)

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun loadGoogleHolidaysForMonth(year: Int, month: Int) {
        viewModelScope.launch {
            repository.refreshGoogleHolidaysForMonth(year, month)
        }
    }

    fun selectDay(day: DayOfWeek) {
        val current = _selectedDate.value
        val saturdayOffset = if (current.dayOfWeek == DayOfWeek.SATURDAY) 0L else current.dayOfWeek.value.toLong()
        val weekStartSaturday = current.minusDays(saturdayOffset)
        val targetOffset = if (day == DayOfWeek.SATURDAY) 0L else day.value.toLong()
        _selectedDate.value = weekStartSaturday.plusDays(targetOffset)
    }

    fun previewHomeYear(year: AcademicYear) {
        _homePreviewYear.value = year
    }

    fun previewRoutineYear(year: AcademicYear) {
        _routinePreviewYear.value = year
    }

    fun clearToastMessage() {
        _lastToastMessage.value = null
    }

    fun refreshWeatherNow(force: Boolean = false) {
        val current = uiState.value.boguraWeather
        val isStale = !current.hasData || (System.currentTimeMillis() - current.updatedAtEpochMs) > 15 * 60 * 1000L
        if (!force && !isStale) return
        viewModelScope.launch {
            runCatching { repository.refreshBoguraWeather() }
        }
    }

    fun triggerManualSync() {
        viewModelScope.launch {
            launch { runCatching { repository.refreshBoguraWeather() } }
            val outcome = repository.syncAll()
            WidgetUpdater.updateAllWidgets(getApplication())
            _lastToastMessage.value = when (outcome) {
                is SyncOutcome.Success -> "Synced ${outcome.syncedCount} items"
                is SyncOutcome.Unconfigured -> "Supabase credentials not configured"
                is SyncOutcome.Offline -> "Offline — showing cached data"
                is SyncOutcome.Error -> outcome.message
            }
        }
    }

    /**
     * Saves the student's persistent Default Year (used by Home summary default, Routine initial tab, and Widgets).
     */
    fun saveDefaultAcademicYear(year: AcademicYear, showToast: Boolean = true) {
        viewModelScope.launch {
            preferencesRepository.setAcademicYear(year)
            _homePreviewYear.value = year
            _routinePreviewYear.value = year
            WidgetUpdater.updateAllWidgets(getApplication())
            if (showToast) {
                _lastToastMessage.value = "ডিফল্ট বর্ষ সেভ হয়েছে: ${year.labelBn}"
            }
        }
    }

    fun setAcademicYear(year: AcademicYear) {
        saveDefaultAcademicYear(year, showToast = false)
    }

    fun setAcademicSession(session: String) {
        viewModelScope.launch {
            preferencesRepository.setAcademicSession(session)
            WidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun setShowPracticalSeparately(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowPracticalSeparately(enabled) }
    }

    fun setShowTeacherAndRoom(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setShowTeacherAndRoom(enabled)
            WidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun setImportantNoticesOnly(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setImportantNoticesOnly(enabled)
            WidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun setAutoSyncEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoSyncEnabled(enabled)
            val interval = uiState.value.preferences.syncIntervalHours
            SyncScheduler.schedulePeriodicSync(getApplication(), enabled, interval)
        }
    }

    fun setSyncIntervalHours(hours: Int) {
        viewModelScope.launch {
            preferencesRepository.setSyncIntervalHours(hours)
            val enabled = uiState.value.preferences.autoSyncEnabled
            SyncScheduler.schedulePeriodicSync(getApplication(), enabled, hours)
        }
    }

    fun setCompactWidgetMode(compact: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setCompactWidgetMode(compact)
            WidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun setWidgetTheme(theme: WidgetThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setWidgetTheme(theme)
            WidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun setWidgetOpacity(opacity: Float) {
        viewModelScope.launch {
            preferencesRepository.setWidgetOpacity(opacity.coerceIn(0.40f, 1.0f))
            WidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun setLiveClassNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setLiveClassNotificationEnabled(enabled)
            WidgetUpdater.updateAllWidgets(getApplication(), rescheduleAlarm = true)
        }
    }

    fun setAutoExamModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoExamModeEnabled(enabled)
            WidgetUpdater.updateAllWidgets(getApplication(), rescheduleAlarm = false)
        }
    }

    fun setWidgetThemeOverride(
        type: com.example.domain.model.WidgetType,
        theme: WidgetThemeMode?
    ) {
        viewModelScope.launch {
            preferencesRepository.setWidgetThemeOverride(type, theme)
            WidgetUpdater.updateAllWidgets(getApplication(), rescheduleAlarm = false)
        }
    }

    fun setAppIconStyle(style: AppIconStyle) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            preferencesRepository.setAppIconStyle(style.code)
            val updated = AppIconManager.applyAppIcon(context, style)
            _lastToastMessage.value = if (updated) {
                "আইকন সেভ হয়েছে: ${style.labelBn} (লঞ্চারে আপডেট হতে কয়েক সেকেন্ড লাগতে পারে)"
            } else {
                "আইকন পরিবর্তন করা যায়নি"
            }
        }
    }

    fun setNotifyUrgentNotices(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setNotifyUrgentNotices(enabled) }
    }

    fun setNotifyGeneralNotices(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setNotifyGeneralNotices(enabled) }
    }

    fun setNotifyExamUpdates(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setNotifyExamUpdates(enabled) }
    }

    fun setNotifyBloodRequests(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setNotifyBloodRequests(enabled) }
    }

    fun setClassReminderMinutes(minutes: Int) {
        viewModelScope.launch {
            preferencesRepository.setClassReminderMinutes(minutes)
            runCatching { com.example.util.ClassExamAutomationManager.rescheduleAll(getApplication()) }
        }
    }

    fun setExamReminder3hEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setExamReminder3hEnabled(enabled)
            runCatching { com.example.util.ClassExamAutomationManager.rescheduleAll(getApplication()) }
        }
    }

    fun setExamReminder1dEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setExamReminder1dEnabled(enabled)
            runCatching { com.example.util.ClassExamAutomationManager.rescheduleAll(getApplication()) }
        }
    }

    fun setAutoDndEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoDndEnabled(enabled)
            runCatching { com.example.util.ClassExamAutomationManager.rescheduleAll(getApplication()) }
        }
    }

    fun setAutoDndMode(mode: String) {
        viewModelScope.launch {
            preferencesRepository.setAutoDndMode(mode)
            runCatching { com.example.util.ClassExamAutomationManager.rescheduleAll(getApplication()) }
        }
    }

    fun exportSettingsBackup(uri: android.net.Uri) {
        viewModelScope.launch {
            val prefs = preferencesRepository.getSnapshot()
            val result = com.example.util.SettingsBackupManager.writeBackupToUri(getApplication(), uri, prefs)
            _lastToastMessage.value = if (result.isSuccess) {
                "সেটিংস ব্যাকআপ সংরক্ষণ করা হয়েছে"
            } else {
                "ব্যাকআপ সেভ করা যায়নি"
            }
        }
    }

    fun importSettingsBackup(uri: android.net.Uri) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val result = com.example.util.SettingsBackupManager.readBackupFromUri(context, uri)
            result.onSuccess { restored ->
                preferencesRepository.applyRestoredPreferences(restored)
                AppIconManager.applyAppIcon(context, AppIconStyle.fromCode(restored.appIconStyleCode))
                SyncScheduler.schedulePeriodicSync(context, restored.autoSyncEnabled, restored.syncIntervalHours)
                runCatching { WidgetUpdater.updateAllWidgets(context, rescheduleAlarm = true) }
                runCatching { com.example.util.ClassExamAutomationManager.rescheduleAll(context) }
                _lastToastMessage.value = "সেটিংস সফলভাবে রিস্টোর হয়েছে"
            }.onFailure {
                _lastToastMessage.value = "অবৈধ বা নষ্ট ব্যাকআপ ফাইল"
            }
        }
    }

    fun clearAppCache() {
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            val freed = com.example.util.OfflineDownloadRepository.clearAppCache(context)
            val label = com.example.util.OfflineDownloadRepository.formatBytes(freed)
            _lastToastMessage.value = "ক্যাশ পরিষ্কার হয়েছে ($label মুক্ত)"
        }
    }

    fun checkForUpdates() {
        viewModelScope.launch {
            performUpdateCheck(silent = false)
        }
    }

    fun setAutoUpdateCheckEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoUpdateCheckEnabled(enabled)
        }
    }

    fun dismissJustUpdatedBanner() {
        viewModelScope.launch {
            preferencesRepository.clearJustUpdatedVersionName()
        }
    }

    fun startUpdateDownload(update: UpdateCheckResult.UpdateAvailable) {
        val context = getApplication<Application>()
        downloadPollingJob?.cancel()
        downloadPollingJob = viewModelScope.launch {
            val finalState = AppUpdateDownloadManager.downloadApkDirect(
                context = context,
                rawUrl = update.apkUrl,
                versionName = update.latestVersionName,
                expectedSha256 = update.sha256,
                targetVersionCode = update.latestVersionCode,
                onStateChange = { state -> _updateDownloadState.value = state }
            )
            _updateDownloadState.value = finalState
            if (finalState is AppUpdateDownloadState.Completed) {
                preferencesRepository.setActiveUpdateDownload(
                    downloadId = finalState.downloadId,
                    versionName = finalState.versionName,
                    expectedSha256 = update.sha256,
                    fileName = finalState.fileName,
                    targetVersionCode = finalState.targetVersionCode,
                    localApkPath = finalState.localApkPath
                )
            } else {
                preferencesRepository.clearActiveUpdateDownload()
            }
        }
    }

    fun cancelUpdateDownload() {
        val current = _updateDownloadState.value
        val downloadId = (current as? AppUpdateDownloadState.Downloading)?.downloadId ?: -1L
        downloadPollingJob?.cancel()
        downloadPollingJob = null
        if (downloadId > 0L) {
            AppUpdateDownloadManager.cancelDownload(getApplication(), downloadId)
        }
        AppUpdateDownloadManager.cleanupDownloadedApks(getApplication())
        _updateDownloadState.value = AppUpdateDownloadState.Idle
        viewModelScope.launch {
            preferencesRepository.clearActiveUpdateDownload()
        }
    }

    fun openUpdateDownloadsFolder() {
        val context = getApplication<Application>()
        val completed = _updateDownloadState.value as? AppUpdateDownloadState.Completed
        if (completed != null && completed.localApkPath.isNotBlank()) {
            val launchResult = AppUpdateDownloadManager.launchApkInstaller(
                context = context,
                localApkPath = completed.localApkPath,
                sha256Status = completed.sha256Status
            )
            if (launchResult == com.example.util.ApkInstallLaunchResult.LAUNCHED) {
                return
            }
            if (launchResult == com.example.util.ApkInstallLaunchResult.NEEDS_UNKNOWN_SOURCE_PERMISSION) {
                runCatching {
                    val intent = AppUpdateDownloadManager.createUnknownAppSourcesIntent(context).apply {
                        addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                }
                return
            }
        }
        AppUpdateDownloadManager.openDownloadsFolder(context)
    }

    private suspend fun handlePostUpgradeResetIfNeeded() {
        val context = getApplication<Application>()
        val currentCode = com.example.BuildConfig.VERSION_CODE
        val lastSeen = preferencesRepository.getLastSeenAppVersionCode()
        if (lastSeen <= 0) {
            preferencesRepository.setLastSeenAppVersionCode(currentCode)
            return
        }
        if (currentCode > lastSeen) {
            preferencesRepository.setLastSeenAppVersionCode(currentCode)
            preferencesRepository.setLastNotifiedUpdateVersionCode(currentCode)
            preferencesRepository.setJustUpdatedVersionName(com.example.BuildConfig.VERSION_NAME)
            preferencesRepository.clearActiveUpdateDownload()
            AppUpdateNotificationManager.clearNotification(context)
            AppUpdateDownloadManager.cleanupDownloadedApks(context)
            _updateDownloadState.value = AppUpdateDownloadState.Idle
            _updateCheckResult.value = UpdateCheckResult.UpToDate(
                currentVersionName = com.example.BuildConfig.VERSION_NAME,
                checkedAtEpochMs = System.currentTimeMillis()
            )
        }
    }

    private suspend fun performUpdateCheck(silent: Boolean) {
        if (!silent) {
            _updateCheckResult.value = UpdateCheckResult.Checking
        }
        val result = repository.checkForAppUpdate()
        val context = getApplication<Application>()
        when (result) {
            is UpdateCheckResult.UpdateAvailable -> {
                _updateCheckResult.value = result
                preferencesRepository.setLastUpdateCheckEpochMs(result.checkedAtEpochMs)
                val lastNotified = preferencesRepository.getLastNotifiedUpdateVersionCode()
                if (result.latestVersionCode > com.example.BuildConfig.VERSION_CODE &&
                    (result.latestVersionCode > lastNotified || result.forceUpdate)
                ) {
                    val posted = AppUpdateNotificationManager.showUpdateAvailableNotification(context, result)
                    if (posted) {
                        preferencesRepository.setLastNotifiedUpdateVersionCode(result.latestVersionCode)
                    }
                }
            }
            is UpdateCheckResult.UpToDate -> {
                preferencesRepository.setLastUpdateCheckEpochMs(result.checkedAtEpochMs)
                preferencesRepository.setLastNotifiedUpdateVersionCode(com.example.BuildConfig.VERSION_CODE)
                preferencesRepository.clearActiveUpdateDownload()
                AppUpdateNotificationManager.clearNotification(context)
                AppUpdateDownloadManager.cleanupDownloadedApks(context)
                _updateDownloadState.value = AppUpdateDownloadState.Idle
                _updateCheckResult.value = result
            }
            is UpdateCheckResult.Error -> {
                if (!silent) {
                    _updateCheckResult.value = result
                }
            }
            else -> if (!silent) {
                _updateCheckResult.value = result
            }
        }
    }

    private suspend fun restoreActiveUpdateDownload() {
        val persisted = preferencesRepository.getActiveUpdateDownload() ?: return
        val context = getApplication<Application>()
        if (persisted.localApkPath.isNotBlank()) {
            val file = java.io.File(persisted.localApkPath)
            val isNewerTarget = persisted.targetVersionCode == 0 ||
                persisted.targetVersionCode > com.example.BuildConfig.VERSION_CODE
            if (file.exists() && file.length() >= 1024L && isNewerTarget) {
                val archiveInfo = AppUpdateDownloadManager.readArchivePackageInfo(context, file)
                val archiveCode = AppUpdateDownloadManager.extractArchiveVersionCode(archiveInfo)
                if (archiveCode == 0 || archiveCode > com.example.BuildConfig.VERSION_CODE) {
                    _updateDownloadState.value = AppUpdateDownloadState.Completed(
                        downloadId = persisted.downloadId.coerceAtLeast(1L),
                        fileName = persisted.fileName.ifBlank { file.name },
                        versionName = persisted.versionName,
                        sha256Status = if (persisted.expectedSha256.isNotBlank()) {
                            runCatching {
                                file.inputStream().use { stream ->
                                    AppUpdateDownloadManager.verifyStreamSha256(stream, persisted.expectedSha256)
                                }
                            }.getOrDefault(com.example.domain.model.Sha256Status.UNAVAILABLE)
                        } else {
                            com.example.domain.model.Sha256Status.NOT_PROVIDED
                        },
                        localApkPath = persisted.localApkPath,
                        targetVersionCode = if (archiveCode > 0) archiveCode else persisted.targetVersionCode
                    )
                    return
                }
            }
            AppUpdateDownloadManager.cleanupDownloadedApks(context)
            preferencesRepository.clearActiveUpdateDownload()
            return
        }

        val state = AppUpdateDownloadManager.queryDownloadState(
            context = context,
            downloadId = persisted.downloadId,
            versionName = persisted.versionName,
            fileName = persisted.fileName,
            expectedSha256 = persisted.expectedSha256,
            apkUrl = ""
        )
        _updateDownloadState.value = state
        when (state) {
            is AppUpdateDownloadState.Downloading -> {
                startPollingUpdateDownload(
                    downloadId = persisted.downloadId,
                    versionName = persisted.versionName,
                    fileName = persisted.fileName,
                    expectedSha256 = persisted.expectedSha256,
                    apkUrl = ""
                )
            }
            is AppUpdateDownloadState.Idle -> preferencesRepository.clearActiveUpdateDownload()
            else -> Unit
        }
    }

    private fun startPollingUpdateDownload(
        downloadId: Long,
        versionName: String,
        fileName: String,
        expectedSha256: String,
        apkUrl: String
    ) {
        downloadPollingJob?.cancel()
        downloadPollingJob = viewModelScope.launch {
            val context = getApplication<Application>()
            while (true) {
                val state = AppUpdateDownloadManager.queryDownloadState(
                    context = context,
                    downloadId = downloadId,
                    versionName = versionName,
                    fileName = fileName,
                    expectedSha256 = expectedSha256,
                    apkUrl = apkUrl
                )
                _updateDownloadState.value = state
                when (state) {
                    is AppUpdateDownloadState.Downloading -> delay(900L)
                    is AppUpdateDownloadState.Completed -> {
                        preferencesRepository.clearActiveUpdateDownload()
                        break
                    }
                    is AppUpdateDownloadState.Failed,
                    is AppUpdateDownloadState.Idle -> {
                        preferencesRepository.clearActiveUpdateDownload()
                        break
                    }
                }
            }
        }
    }

    fun requestPinWidget(receiverClass: Class<*>, displayName: String) {
        val context = getApplication<Application>()
        val manager = AppWidgetManager.getInstance(context)
        val provider = ComponentName(context, receiverClass)
        if (manager.isRequestPinAppWidgetSupported) {
            val requested = manager.requestPinAppWidget(provider, null, null)
            if (!requested) {
                Toast.makeText(
                    context,
                    "Add $displayName from your Home Screen widget picker.",
                    Toast.LENGTH_LONG
                ).show()
            }
        } else {
            Toast.makeText(
                context,
                "Long-press Home Screen -> Widgets -> $displayName",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    companion object {
        fun factory(app: AHCPhysicsApplication): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AppViewModel(
                        application = app,
                        repository = app.container.academicRepository,
                        preferencesRepository = app.container.preferencesRepository
                    ) as T
                }
            }
    }
}
