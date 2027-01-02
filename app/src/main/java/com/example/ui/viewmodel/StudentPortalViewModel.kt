package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AHCPhysicsApplication
import com.example.data.local.PreferencesRepository
import com.example.data.repository.AcademicRepository
import com.example.data.repository.StudentAuthOutcome
import com.example.data.repository.StudentPortalRepository
import com.example.data.repository.StudentPortalSessionState
import com.example.domain.model.AcademicYear
import com.example.domain.model.ExamInfo
import com.example.domain.model.StudentPortalAnalytics
import com.example.domain.model.StudentPortalLogic
import com.example.domain.model.StudentProfile
import com.example.domain.model.StudyTargetPlan
import com.example.domain.model.TopicProgressStatus
import android.graphics.Bitmap
import com.example.data.remote.CloudinaryConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StudentPortalUiState(
    val isLoggedIn: Boolean = false,
    val profile: StudentProfile? = null,
    val targetPlan: StudyTargetPlan = StudyTargetPlan(),
    val analytics: StudentPortalAnalytics = StudentPortalAnalytics(),
    val upcomingExams: List<ExamInfo> = emptyList(),
    val chapterNotes: Map<String, String> = emptyMap(),
    val isAuthLoading: Boolean = false,
    val isAvatarUploading: Boolean = false,
    val authErrorMessage: String? = null,
    val portalStatusMessage: String? = null,
    val isPortalSyncing: Boolean = false,
    val hasPendingSync: Boolean = false,
    val isSyllabusLoaded: Boolean = false,
    val cloudinaryConfig: CloudinaryConfig = CloudinaryConfig("", "")
)

class StudentPortalViewModel(
    application: Application,
    private val academicRepository: AcademicRepository,
    private val portalRepository: StudentPortalRepository,
    private val preferencesRepository: PreferencesRepository
) : AndroidViewModel(application) {

    private val _isAuthLoading = MutableStateFlow(false)
    private val _isAvatarUploading = MutableStateFlow(false)
    private val _authErrorMessage = MutableStateFlow<String?>(null)
    private val _portalStatusMessage = MutableStateFlow<String?>(null)
    private val _isPortalSyncing = MutableStateFlow(false)
    private val _cloudinaryConfig = MutableStateFlow(portalRepository.getCloudinaryConfig())

    val uiState: StateFlow<StudentPortalUiState> = combine(
        portalRepository.observeSessionState(),
        academicRepository.observeSyllabusSubjects(),
        academicRepository.observeExams(),
        combine(
            _isAuthLoading,
            _authErrorMessage,
            _portalStatusMessage,
            _isPortalSyncing,
            _isAvatarUploading
        ) { a, b, c, d, e ->
            listOf(a, b, c, d, e)
        },
        _cloudinaryConfig
    ) { session: StudentPortalSessionState, syllabusSubjects, exams, flags, cloudinaryCfg ->
        val authLoading = flags[0] as Boolean
        val authError = flags[1] as String?
        val statusMsg = flags[2] as String?
        val portalSyncing = flags[3] as Boolean
        val avatarUploading = flags[4] as Boolean
        val profile = session.profile
        val analytics = if (profile != null) {
            StudentPortalLogic.computeAnalytics(
                studentYear = profile.academicYear,
                allSyllabusSubjects = syllabusSubjects,
                progressMap = session.progressMap,
                chapterNotesMap = session.chapterNotes,
                targetPlan = session.targetPlan,
                studyLogs = session.studyLogs
            )
        } else {
            StudentPortalAnalytics()
        }
        val yearExams = if (profile != null) {
            exams.filter {
                it.academicYear.equals(profile.academicYear.code, ignoreCase = true) ||
                    it.academicYear.equals("all", ignoreCase = true)
            }
        } else {
            exams
        }

        StudentPortalUiState(
            isLoggedIn = profile != null,
            profile = profile,
            targetPlan = session.targetPlan,
            analytics = analytics,
            upcomingExams = yearExams,
            chapterNotes = session.chapterNotes,
            isAuthLoading = authLoading,
            isAvatarUploading = avatarUploading,
            authErrorMessage = authError,
            portalStatusMessage = statusMsg,
            isPortalSyncing = portalSyncing,
            hasPendingSync = session.hasPendingSync,
            isSyllabusLoaded = syllabusSubjects.isNotEmpty(),
            cloudinaryConfig = cloudinaryCfg
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = StudentPortalUiState()
        )

    fun clearAuthError() {
        _authErrorMessage.value = null
    }

    fun clearPortalStatusMessage() {
        _portalStatusMessage.value = null
    }

    fun registerStudent(
        fullName: String,
        academicSession: String,
        academicYear: AcademicYear,
        rollNumber: String,
        registrationNumber: String,
        username: String,
        password: String,
        confirmPassword: String
    ) {
        if (_isAuthLoading.value) return
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authErrorMessage.value = null
            when (
                val outcome = portalRepository.registerStudent(
                    fullName = fullName,
                    academicSession = academicSession,
                    academicYear = academicYear,
                    rollNumber = rollNumber,
                    registrationNumber = registrationNumber,
                    username = username,
                    password = password,
                    confirmPassword = confirmPassword
                )
            ) {
                is StudentAuthOutcome.Success -> {
                    preferencesRepository.setAcademicYear(outcome.profile.academicYear)
                    preferencesRepository.setAcademicSession(outcome.profile.academicSession)
                    _portalStatusMessage.value = if (outcome.isCloudSynced) {
                        "অ্যাকাউন্ট সফলভাবে নিবন্ধিত হয়েছে"
                    } else {
                        "অফলাইন প্রোফাইল তৈরি হয়েছে"
                    }
                }
                is StudentAuthOutcome.Error -> {
                    _authErrorMessage.value = outcome.message
                }
            }
            _isAuthLoading.value = false
        }
    }

    fun loginStudent(identifier: String, password: String) {
        if (_isAuthLoading.value) return
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authErrorMessage.value = null
            when (val outcome = portalRepository.loginStudent(identifier, password)) {
                is StudentAuthOutcome.Success -> {
                    preferencesRepository.setAcademicYear(outcome.profile.academicYear)
                    preferencesRepository.setAcademicSession(outcome.profile.academicSession)
                    _portalStatusMessage.value = "লগইন সফল হয়েছে"
                }
                is StudentAuthOutcome.Error -> {
                    _authErrorMessage.value = outcome.message
                }
            }
            _isAuthLoading.value = false
        }
    }

    fun logoutStudent() {
        viewModelScope.launch {
            portalRepository.logoutStudent()
            _portalStatusMessage.value = "লগআউট সম্পন্ন হয়েছে"
        }
    }

    fun updateProfile(
        fullName: String,
        academicSession: String,
        academicYear: AcademicYear,
        rollNumber: String,
        registrationNumber: String
    ) {
        if (_isAuthLoading.value) return
        viewModelScope.launch {
            _isAuthLoading.value = true
            when (
                val outcome = portalRepository.updateStudentProfile(
                    fullName = fullName,
                    academicSession = academicSession,
                    academicYear = academicYear,
                    rollNumber = rollNumber,
                    registrationNumber = registrationNumber
                )
            ) {
                is StudentAuthOutcome.Success -> {
                    preferencesRepository.setAcademicYear(outcome.profile.academicYear)
                    preferencesRepository.setAcademicSession(outcome.profile.academicSession)
                    _portalStatusMessage.value = "প্রোফাইল আপডেট হয়েছে"
                }
                is StudentAuthOutcome.Error -> {
                    _portalStatusMessage.value = outcome.message
                }
            }
            _isAuthLoading.value = false
        }
    }

    fun uploadCroppedAvatar(bitmap: Bitmap) {
        if (_isAvatarUploading.value) return
        viewModelScope.launch {
            _isAvatarUploading.value = true
            when (val outcome = portalRepository.uploadAndSaveAvatarBitmap(bitmap)) {
                is StudentAuthOutcome.Success -> {
                    _portalStatusMessage.value = if (outcome.isCloudSynced) {
                        "প্রোফাইল ছবি Cloudinary-তে আপলোড হয়েছে"
                    } else {
                        "প্রোফাইল ছবি ডিভাইসে সেভ হয়েছে"
                    }
                }
                is StudentAuthOutcome.Error -> {
                    _portalStatusMessage.value = outcome.message
                }
            }
            _isAvatarUploading.value = false
        }
    }

    fun updateAvatarUrl(url: String) {
        viewModelScope.launch {
            when (val outcome = portalRepository.updateAvatarUrl(url)) {
                is StudentAuthOutcome.Success -> {
                    _portalStatusMessage.value = if (url.isBlank()) {
                        "প্রোফাইল ছবি মুছে ফেলা হয়েছে"
                    } else {
                        "প্রোফাইল ছবির লিংক সেভ হয়েছে"
                    }
                }
                is StudentAuthOutcome.Error -> {
                    _portalStatusMessage.value = outcome.message
                }
            }
        }
    }

    fun saveCloudinaryConfig(cloudName: String, uploadPreset: String) {
        portalRepository.saveCloudinaryConfig(cloudName, uploadPreset)
        _cloudinaryConfig.value = portalRepository.getCloudinaryConfig()
        _portalStatusMessage.value = "Cloudinary সেটিংস সংরক্ষণ করা হয়েছে"
    }

    fun setTopicStatus(
        topicKey: String,
        subjectId: String,
        chapterIndex: Int,
        topicIndex: Int,
        status: TopicProgressStatus
    ) {
        viewModelScope.launch {
            portalRepository.setTopicStatus(topicKey, subjectId, chapterIndex, topicIndex, status)
            portalRepository.syncWithCloud()
        }
    }

    fun setChapterAllCompleted(
        subjectId: String,
        chapterIndex: Int,
        topicKeys: List<String>,
        markCompleted: Boolean
    ) {
        viewModelScope.launch {
            portalRepository.setChapterTopicsCompleted(subjectId, chapterIndex, topicKeys, markCompleted)
            portalRepository.syncWithCloud()
        }
    }

    fun saveChapterNote(chapterKey: String, noteText: String) {
        viewModelScope.launch {
            portalRepository.saveChapterNote(chapterKey, noteText)
            portalRepository.syncWithCloud()
            _portalStatusMessage.value = "অধ্যায়ের নোট সংরক্ষণ করা হয়েছে"
        }
    }

    fun updateStudyTarget(plan: StudyTargetPlan) {
        viewModelScope.launch {
            portalRepository.updateStudyTarget(plan)
            portalRepository.syncWithCloud()
            _portalStatusMessage.value = "টার্গেট ও রিমাইন্ডার সেভ হয়েছে"
        }
    }

    fun syncPortalAndSyllabus() {
        if (_isPortalSyncing.value) return
        viewModelScope.launch {
            _isPortalSyncing.value = true
            runCatching { academicRepository.syncAll() }
            val synced = portalRepository.syncWithCloud()
            _isPortalSyncing.value = false
            _portalStatusMessage.value = if (synced) {
                "প্রোফাইল ও সিলেবাস অগ্রগতি সিঙ্ক হয়েছে"
            } else {
                "লোকাল ডেটা আপডেট করা হয়েছে"
            }
        }
    }

    companion object {
        fun factory(app: AHCPhysicsApplication): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return StudentPortalViewModel(
                        application = app,
                        academicRepository = app.container.academicRepository,
                        portalRepository = app.container.studentPortalRepository,
                        preferencesRepository = app.container.preferencesRepository
                    ) as T
                }
            }
    }
}
