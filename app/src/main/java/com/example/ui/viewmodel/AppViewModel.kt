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
import com.example.domain.model.BoguraWeatherInfo
import com.example.domain.model.BookImageItem
import com.example.domain.model.ClassRoutine
import com.example.domain.model.ClassScheduleHighlight
import com.example.domain.model.DayHolidayStatus
import com.example.domain.model.ExamCountdown
import com.example.domain.model.ExamGalleryItem
import com.example.domain.model.ExamGroup
import com.example.domain.model.ExamInfo
import com.example.domain.model.ExamSubjectItem
import com.example.domain.model.HeroSlide
import com.example.domain.model.HolidayScheduleLogic
import com.example.domain.model.NewsArticle
import com.example.domain.model.Notice
import com.example.domain.model.ScrollingUpdate
import com.example.domain.model.StudyNote
import com.example.domain.model.SubjectSyllabusItem
import com.example.domain.model.SyllabusSubjectItem
import com.example.domain.model.SyncMetadata
import com.example.domain.model.SyncOutcome
import com.example.domain.model.SyncStatus
import com.example.domain.model.UpdateCheckResult
import com.example.domain.model.UserPreferences
import com.example.widget.WidgetUpdater
import com.example.worker.SyncScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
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
    val lastSyncToastMessage: String? = null,
    val updateCheckResult: UpdateCheckResult = UpdateCheckResult.Idle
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
    val boguraWeather: BoguraWeatherInfo
)

private data class UiControlBundle(
    val isSyncing: Boolean,
    val selectedDate: LocalDate,
    val homePreviewYear: AcademicYear?,
    val routinePreviewYear: AcademicYear?,
    val toastMessage: String?,
    val updateResult: UpdateCheckResult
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
        repository.observeSyllabusSubjects(),
        repository.observeBookImages(),
        repository.observeSubjects()
    ) { syllabus, books, bookSubjects ->
        Triple(syllabus, books, bookSubjects)
    }

    private val homeLiveBundleFlow = combine(
        repository.observeScrollingUpdates(),
        preferencesRepository.marqueeDurationFlow,
        repository.observeHeroSlides(),
        repository.observeHolidays(),
        preferencesRepository.weatherFlow
    ) { updates, duration, slides, holidays, weather ->
        HomeLiveBundle(updates, duration, slides, holidays, weather)
    }

    private val controlsBundleFlow = combine(
        repository.isSyncing,
        _selectedDate,
        combine(_homePreviewYear, _routinePreviewYear) { h, r -> h to r },
        _lastToastMessage,
        _updateCheckResult
    ) { isSyncing, selectedDate, years, toastMessage, updateResult ->
        UiControlBundle(
            isSyncing = isSyncing,
            selectedDate = selectedDate,
            homePreviewYear = years.first,
            routinePreviewYear = years.second,
            toastMessage = toastMessage,
            updateResult = updateResult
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
            syllabusSubjects = reference.first,
            bookImages = reference.second,
            bookListSubjects = reference.third,
            lastSyncToastMessage = controls.toastMessage,
            updateCheckResult = controls.updateResult
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppUiState(
            isBackendConfigured = repository.isBackendConfigured,
            isUpdateCheckConfigured = repository.isUpdateCheckConfigured
        )
    )

    init {
        viewModelScope.launch {
            repository.refreshBoguraWeather()
        }
        if (repository.isBackendConfigured) {
            viewModelScope.launch {
                val meta = repository.getGlobalSyncMetadataSnapshot()
                val isStale = System.currentTimeMillis() - meta.lastSuccessEpochMs > 15 * 60 * 1000L
                if (meta.lastSuccessEpochMs == 0L || isStale) {
                    val outcome = repository.syncAll()
                    WidgetUpdater.updateAllWidgets(getApplication())
                    if (outcome is SyncOutcome.Error) {
                        _lastToastMessage.value = outcome.message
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

    fun triggerManualSync() {
        viewModelScope.launch {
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

    fun checkForUpdates() {
        viewModelScope.launch {
            _updateCheckResult.value = UpdateCheckResult.Checking
            _updateCheckResult.value = repository.checkForAppUpdate()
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
