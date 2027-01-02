package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import com.example.data.local.AcademicDao
import com.example.data.local.StudentChapterNoteEntity
import com.example.data.local.StudentLocalAccountEntity
import com.example.data.local.StudentStudyLogEntity
import com.example.data.local.StudentTargetEntity
import com.example.data.local.StudentTopicProgressEntity
import com.example.data.remote.BdLoginRequestDto
import com.example.data.remote.BdRegisterRequestDto
import com.example.data.remote.BdSessionTokenRequestDto
import com.example.data.remote.BdUpdateProfileRequestDto
import com.example.data.remote.CloudinaryConfig
import com.example.data.remote.CloudinaryUploadResult
import com.example.data.remote.CloudinaryUploadService
import com.example.data.remote.SupabaseApiService
import com.example.data.remote.SupabaseConfig
import com.example.domain.model.AcademicYear
import com.example.domain.model.DailyStudyActivity
import com.example.domain.model.StudentPortalLogic
import com.example.domain.model.StudentProfile
import com.example.domain.model.StudyTargetPlan
import com.example.domain.model.TopicProgressRecord
import com.example.domain.model.TopicProgressStatus
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.LocalDate
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class StudentPortalSessionState(
    val profile: StudentProfile? = null,
    val targetPlan: StudyTargetPlan = StudyTargetPlan(),
    val progressMap: Map<String, TopicProgressRecord> = emptyMap(),
    val chapterNotes: Map<String, String> = emptyMap(),
    val studyLogs: List<DailyStudyActivity> = emptyList(),
    val hasPendingSync: Boolean = false
)

sealed class StudentAuthOutcome {
    data class Success(val profile: StudentProfile, val isCloudSynced: Boolean) : StudentAuthOutcome()
    data class Error(val message: String) : StudentAuthOutcome()
}

class StudentPortalRepository(
    context: Context,
    private val dao: AcademicDao,
    private val supabaseConfig: SupabaseConfig,
    private val supabaseApi: SupabaseApiService?
) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(
        "bd_student_portal_session",
        Context.MODE_PRIVATE
    )

    private val activeStudentIdFlow = MutableStateFlow(prefs.getString(KEY_ACTIVE_STUDENT_ID, null))

    fun getCloudinaryConfig(): CloudinaryConfig {
        val buildDefault = CloudinaryConfig.fromBuildConfig()
        val savedCloud = prefs.getString(KEY_CLOUDINARY_CLOUD_NAME, "").orEmpty().trim()
        val savedPreset = prefs.getString(KEY_CLOUDINARY_UPLOAD_PRESET, "").orEmpty().trim()
        return CloudinaryConfig(
            cloudName = savedCloud.ifBlank { buildDefault.cloudName },
            uploadPreset = savedPreset.ifBlank { buildDefault.uploadPreset }
        )
    }

    fun saveCloudinaryConfig(cloudName: String, uploadPreset: String) {
        prefs.edit()
            .putString(KEY_CLOUDINARY_CLOUD_NAME, cloudName.trim())
            .putString(KEY_CLOUDINARY_UPLOAD_PRESET, uploadPreset.trim())
            .apply()
    }

    private fun readSessionToken(): String = prefs.getString(KEY_SESSION_TOKEN, "").orEmpty()

    private fun saveActiveSession(studentId: String, sessionToken: String) {
        prefs.edit()
            .putString(KEY_ACTIVE_STUDENT_ID, studentId)
            .putString(KEY_SESSION_TOKEN, sessionToken)
            .apply()
        activeStudentIdFlow.value = studentId
    }

    private fun clearActiveSession() {
        prefs.edit()
            .remove(KEY_ACTIVE_STUDENT_ID)
            .remove(KEY_SESSION_TOKEN)
            .apply()
        activeStudentIdFlow.value = null
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeSessionState(): Flow<StudentPortalSessionState> =
        activeStudentIdFlow.flatMapLatest { studentId ->
            if (studentId.isNullOrBlank()) {
                flowOf(StudentPortalSessionState())
            } else {
                combine(
                    dao.observeStudentAccountById(studentId),
                    dao.observeStudentTarget(studentId),
                    dao.observeTopicProgress(studentId),
                    dao.observeChapterNotes(studentId),
                    dao.observeStudyLogs(studentId)
                ) { account, target, progress, notes, logs ->
                    if (account == null) {
                        StudentPortalSessionState()
                    } else {
                        val hasPending = (target?.pendingSync == true) ||
                            progress.any { it.pendingSync } ||
                            notes.any { it.pendingSync } ||
                            logs.any { it.pendingSync }
                        StudentPortalSessionState(
                            profile = account.toDomain(),
                            targetPlan = target?.toDomain() ?: StudyTargetPlan(),
                            progressMap = progress.associate {
                                it.topicKey to TopicProgressRecord(
                                    topicKey = it.topicKey,
                                    subjectId = it.subjectId,
                                    chapterIndex = it.chapterIndex,
                                    topicIndex = it.topicIndex,
                                    status = TopicProgressStatus.fromCode(it.status),
                                    completedDateIso = it.completedDateIso
                                )
                            },
                            chapterNotes = notes.associate { it.chapterKey to it.noteText },
                            studyLogs = logs.map {
                                DailyStudyActivity(
                                    dateIso = it.dateIso,
                                    topicsCompleted = it.topicsCompleted,
                                    minutesStudied = it.minutesStudied
                                )
                            },
                            hasPendingSync = hasPending
                        )
                    }
                }
            }
        }

    suspend fun registerStudent(
        fullName: String,
        academicSession: String,
        academicYear: AcademicYear,
        rollNumber: String,
        registrationNumber: String,
        username: String,
        password: String,
        confirmPassword: String
    ): StudentAuthOutcome = withContext(Dispatchers.IO) {
        val validation = StudentPortalLogic.validateRegistrationForm(
            fullName = fullName,
            academicSession = academicSession,
            rollNumber = rollNumber,
            registrationNumber = registrationNumber,
            username = username,
            password = password,
            confirmPassword = confirmPassword
        )
        if (!validation.isValid) {
            return@withContext StudentAuthOutcome.Error(validation.errorMessage ?: "তথ্য সঠিক নয়")
        }

        val cleanName = fullName.trim()
        val cleanSession = academicSession.trim()
        val cleanRoll = rollNumber.trim()
        val cleanReg = registrationNumber.trim()
        val cleanUsername = username.trim().lowercase()

        val api = supabaseApi
        if (api != null && supabaseConfig.isSupabaseConfigured) {
            val remoteResult = runCatching {
                val resp = api.bdRegisterStudent(
                    BdRegisterRequestDto(
                        fullName = cleanName,
                        academicSession = cleanSession,
                        academicYear = academicYear.code,
                        rollNumber = cleanRoll,
                        registrationNumber = cleanReg,
                        username = cleanUsername,
                        password = password
                    )
                )
                resp
            }
            val resp = remoteResult.getOrNull()
            if (resp != null && resp.isSuccessful) {
                val jsonText = resp.body()?.string().orEmpty()
                val json = runCatching { JSONObject(jsonText) }.getOrNull()
                if (json != null) {
                    if (json.optBoolean("ok", false)) {
                        val token = json.optString("session_token", "")
                        val studentObj = json.optJSONObject("student")
                        if (studentObj != null && token.isNotBlank()) {
                            val entity = studentObj.toAccountEntity(isCloudSynced = true)
                            dao.upsertStudentAccount(entity)
                            dao.upsertStudentTarget(StudentTargetEntity(studentId = entity.id))
                            saveActiveSession(entity.id, token)
                            return@withContext StudentAuthOutcome.Success(entity.toDomain(), true)
                        }
                    } else {
                        val err = json.optString("error", "রেজিস্ট্রেশন সম্পন্ন করা যায়নি")
                        return@withContext StudentAuthOutcome.Error(err)
                    }
                }
            } else if (resp != null && resp.code() in 400..499 && resp.code() != 404) {
                val errBody = runCatching { resp.errorBody()?.string().orEmpty() }.getOrDefault("")
                val msg = extractRpcErrorMessage(errBody) ?: "রেজিস্ট্রেশন ব্যর্থ হয়েছে (${resp.code()})"
                return@withContext StudentAuthOutcome.Error(msg)
            }
            // Fall through to local offline registration ONLY if unconfigured / HTTP 404 RPC missing / network unreachable
        }

        registerLocalOfflineAccount(
            cleanName = cleanName,
            cleanSession = cleanSession,
            academicYear = academicYear,
            cleanRoll = cleanRoll,
            cleanReg = cleanReg,
            cleanUsername = cleanUsername,
            password = password
        )
    }

    private suspend fun registerLocalOfflineAccount(
        cleanName: String,
        cleanSession: String,
        academicYear: AcademicYear,
        cleanRoll: String,
        cleanReg: String,
        cleanUsername: String,
        password: String
    ): StudentAuthOutcome {
        if (dao.findStudentByUsername(cleanUsername) != null) {
            return StudentAuthOutcome.Error("এই ইউজারনেম ইতিমধ্যে ব্যবহৃত হয়েছে")
        }
        if (dao.findStudentBySessionAndRoll(cleanSession, cleanRoll) != null) {
            return StudentAuthOutcome.Error("এই সেশনে এই রোল নম্বর ইতিমধ্যে নিবন্ধিত")
        }
        if (dao.findStudentByRegistration(cleanReg) != null) {
            return StudentAuthOutcome.Error("এই রেজিস্ট্রেশন নম্বর ইতিমধ্যে নিবন্ধিত")
        }

        val salt = generateRandomSalt()
        val hash = hashPasswordPbkdf2(password, salt)
        val newId = "local_${UUID.randomUUID()}"
        val account = StudentLocalAccountEntity(
            id = newId,
            fullName = cleanName,
            academicSession = cleanSession,
            academicYear = academicYear.code,
            rollNumber = cleanRoll,
            registrationNumber = cleanReg,
            username = cleanUsername,
            passwordHash = hash,
            passwordSalt = salt,
            createdAt = LocalDate.now().toString(),
            isCloudSynced = false
        )
        dao.upsertStudentAccount(account)
        if (dao.getStudentTargetSnapshot(newId) == null) {
            dao.upsertStudentTarget(StudentTargetEntity(studentId = newId))
        }
        saveActiveSession(newId, "")
        return StudentAuthOutcome.Success(account.toDomain(), isCloudSynced = false)
    }

    suspend fun loginStudent(
        identifier: String,
        password: String
    ): StudentAuthOutcome = withContext(Dispatchers.IO) {
        val validation = StudentPortalLogic.validateLoginForm(identifier, password)
        if (!validation.isValid) {
            return@withContext StudentAuthOutcome.Error(validation.errorMessage ?: "তথ্য সঠিক নয়")
        }

        val cleanIdent = identifier.trim()
        val api = supabaseApi
        if (api != null && supabaseConfig.isSupabaseConfigured) {
            val remoteResult = runCatching {
                api.bdLoginStudent(BdLoginRequestDto(identifier = cleanIdent, password = password))
            }
            val resp = remoteResult.getOrNull()
            if (resp != null && resp.isSuccessful) {
                val jsonText = resp.body()?.string().orEmpty()
                val json = runCatching { JSONObject(jsonText) }.getOrNull()
                if (json != null) {
                    if (json.optBoolean("ok", false)) {
                        val token = json.optString("session_token", "")
                        val studentObj = json.optJSONObject("student")
                        if (studentObj != null && token.isNotBlank()) {
                            val entity = studentObj.toAccountEntity(isCloudSynced = true)
                            dao.upsertStudentAccount(entity)
                            hydrateCloudPayloadIntoRoom(entity.id, json)
                            saveActiveSession(entity.id, token)
                            return@withContext StudentAuthOutcome.Success(entity.toDomain(), true)
                        }
                    } else {
                        val err = json.optString("error", "ভুল ইউজারনেম/রোল অথবা পাসওয়ার্ড")
                        return@withContext StudentAuthOutcome.Error(err)
                    }
                }
            } else if (resp != null && resp.code() in 400..499 && resp.code() != 404) {
                val errBody = runCatching { resp.errorBody()?.string().orEmpty() }.getOrDefault("")
                val msg = extractRpcErrorMessage(errBody) ?: "লগইন ব্যর্থ হয়েছে (${resp.code()})"
                return@withContext StudentAuthOutcome.Error(msg)
            }
        }

        val localAccount = dao.findStudentAccountByIdentifier(cleanIdent)
            ?: return@withContext StudentAuthOutcome.Error("অ্যাকাউন্ট পাওয়া যায়নি বা ইন্টারনেট সংযোগ নেই")

        if (localAccount.passwordHash.isBlank() || localAccount.passwordSalt.isBlank()) {
            return@withContext StudentAuthOutcome.Error("ক্লাউড অ্যাকাউন্ট লগইনের জন্য ইন্টারনেট সংযোগ প্রয়োজন")
        }

        if (!verifyPasswordPbkdf2(password, localAccount.passwordSalt, localAccount.passwordHash)) {
            return@withContext StudentAuthOutcome.Error("ভুল ইউজারনেম/রোল অথবা পাসওয়ার্ড")
        }

        if (dao.getStudentTargetSnapshot(localAccount.id) == null) {
            dao.upsertStudentTarget(StudentTargetEntity(studentId = localAccount.id))
        }
        saveActiveSession(localAccount.id, "")
        StudentAuthOutcome.Success(localAccount.toDomain(), isCloudSynced = false)
    }

    suspend fun logoutStudent() = withContext(Dispatchers.IO) {
        val token = readSessionToken()
        val api = supabaseApi
        if (api != null && supabaseConfig.isSupabaseConfigured && token.isNotBlank()) {
            runCatching { api.bdLogoutStudent(BdSessionTokenRequestDto(token)) }
        }
        clearActiveSession()
    }

    suspend fun updateStudentProfile(
        fullName: String,
        academicSession: String,
        academicYear: AcademicYear,
        rollNumber: String,
        registrationNumber: String
    ): StudentAuthOutcome = withContext(Dispatchers.IO) {
        val studentId = activeStudentIdFlow.value
            ?: return@withContext StudentAuthOutcome.Error("কোনো সক্রিয় অ্যাকাউন্ট নেই")
        val existing = dao.getStudentAccountById(studentId)
            ?: return@withContext StudentAuthOutcome.Error("প্রোফাইল পাওয়া যায়নি")

        val cleanName = fullName.trim()
        val cleanSession = academicSession.trim()
        val cleanRoll = rollNumber.trim()
        val cleanReg = registrationNumber.trim()
        if (cleanName.length < 2 || cleanRoll.isBlank() || cleanReg.isBlank() || cleanSession.length < 4) {
            return@withContext StudentAuthOutcome.Error("সবগুলো প্রোফাইল তথ্য সঠিকভাবে দিন")
        }

        val token = readSessionToken()
        val api = supabaseApi
        var cloudSynced = existing.isCloudSynced
        if (api != null && supabaseConfig.isSupabaseConfigured && token.isNotBlank()) {
            val remote = runCatching {
                api.bdUpdateStudentProfile(
                    BdUpdateProfileRequestDto(
                        sessionToken = token,
                        fullName = cleanName,
                        academicSession = cleanSession,
                        academicYear = academicYear.code,
                        rollNumber = cleanRoll,
                        registrationNumber = cleanReg
                    )
                )
            }.getOrNull()
            if (remote != null && remote.isSuccessful) {
                val json = runCatching { JSONObject(remote.body()?.string().orEmpty()) }.getOrNull()
                if (json != null && !json.optBoolean("ok", false)) {
                    return@withContext StudentAuthOutcome.Error(
                        json.optString("error", "প্রোফাইল আপডেট করা যায়নি")
                    )
                }
                cloudSynced = true
            }
        }

        val updated = existing.copy(
            fullName = cleanName,
            academicSession = cleanSession,
            academicYear = academicYear.code,
            rollNumber = cleanRoll,
            registrationNumber = cleanReg,
            isCloudSynced = cloudSynced
        )
        dao.upsertStudentAccount(updated)
        StudentAuthOutcome.Success(updated.toDomain(), cloudSynced)
    }

    suspend fun updateAvatarUrl(rawUrl: String): StudentAuthOutcome = withContext(Dispatchers.IO) {
        val studentId = activeStudentIdFlow.value
            ?: return@withContext StudentAuthOutcome.Error("কোনো সক্রিয় অ্যাকাউন্ট নেই")
        val existing = dao.getStudentAccountById(studentId)
            ?: return@withContext StudentAuthOutcome.Error("প্রোফাইল পাওয়া যায়নি")

        val clean = rawUrl.trim()
        if (clean.isNotEmpty() &&
            !CloudinaryUploadService.isValidImageUrl(clean) &&
            !clean.startsWith("file://")
        ) {
            return@withContext StudentAuthOutcome.Error("সঠিক https:// ছবির লিংক দিন")
        }
        val updated = existing.copy(avatarUrl = clean)
        dao.upsertStudentAccount(updated)
        StudentAuthOutcome.Success(updated.toDomain(), existing.isCloudSynced)
    }

    suspend fun uploadAndSaveAvatarBitmap(bitmap: Bitmap): StudentAuthOutcome = withContext(Dispatchers.IO) {
        val studentId = activeStudentIdFlow.value
            ?: return@withContext StudentAuthOutcome.Error("কোনো সক্রিয় অ্যাকাউন্ট নেই")
        val existing = dao.getStudentAccountById(studentId)
            ?: return@withContext StudentAuthOutcome.Error("প্রোফাইল পাওয়া যায়নি")

        val jpegBytes = ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            out.toByteArray()
        }

        // Save local copy immediately so profile avatar displays offline and instantaneously
        val avatarDir = File(appContext.filesDir, "student_avatars").apply { mkdirs() }
        val localFile = File(avatarDir, "avatar_${studentId.replace(Regex("[^a-zA-Z0-9_-]"), "_")}_${System.currentTimeMillis()}.jpg")
        // Remove previous avatar files for this student
        avatarDir.listFiles()?.forEach { f ->
            if (f.name.startsWith("avatar_${studentId.replace(Regex("[^a-zA-Z0-9_-]"), "_")}_")) {
                f.delete()
            }
        }
        runCatching {
            FileOutputStream(localFile).use { it.write(jpegBytes) }
        }
        val localUriString = "file://${localFile.absolutePath}"

        val config = getCloudinaryConfig()
        if (config.isConfigured) {
            when (val upload = CloudinaryUploadService.uploadAvatarJpeg(jpegBytes, config)) {
                is CloudinaryUploadResult.Success -> {
                    val updated = existing.copy(avatarUrl = upload.secureUrl)
                    dao.upsertStudentAccount(updated)
                    return@withContext StudentAuthOutcome.Success(updated.toDomain(), isCloudSynced = true)
                }
                is CloudinaryUploadResult.Error -> {
                    // Persist local copy so the user's crop isn't lost, and report Cloudinary error
                    val updated = existing.copy(avatarUrl = localUriString)
                    dao.upsertStudentAccount(updated)
                    return@withContext StudentAuthOutcome.Error(
                        "ছবি লোকালে সেভ হয়েছে, তবে Cloudinary আপলোড হয়নি: ${upload.message}"
                    )
                }
            }
        }

        val updated = existing.copy(avatarUrl = localUriString)
        dao.upsertStudentAccount(updated)
        StudentAuthOutcome.Success(updated.toDomain(), isCloudSynced = false)
    }

    suspend fun setTopicStatus(
        topicKey: String,
        subjectId: String,
        chapterIndex: Int,
        topicIndex: Int,
        newStatus: TopicProgressStatus
    ) = withContext(Dispatchers.IO) {
        val studentId = activeStudentIdFlow.value ?: return@withContext
        val todayIso = LocalDate.now().toString()
        val rowKey = "${studentId}::${topicKey}"
        val previous = dao.getTopicProgressByRowKey(rowKey)
        val prevStatus = TopicProgressStatus.fromCode(previous?.status)

        val completedDate = if (newStatus == TopicProgressStatus.COMPLETED) {
            previous?.completedDateIso?.takeIf { it.isNotBlank() } ?: todayIso
        } else {
            ""
        }

        dao.upsertTopicProgress(
            StudentTopicProgressEntity(
                rowKey = rowKey,
                studentId = studentId,
                topicKey = topicKey,
                subjectId = subjectId,
                chapterIndex = chapterIndex,
                topicIndex = topicIndex,
                status = newStatus.code,
                completedDateIso = completedDate,
                pendingSync = true
            )
        )

        val delta = when {
            prevStatus != TopicProgressStatus.COMPLETED && newStatus == TopicProgressStatus.COMPLETED -> 1
            prevStatus == TopicProgressStatus.COMPLETED &&
                newStatus != TopicProgressStatus.COMPLETED &&
                previous?.completedDateIso == todayIso -> -1
            else -> 0
        }
        if (delta != 0) {
            adjustTodayStudyLog(studentId, todayIso, delta)
        }
    }

    suspend fun setChapterTopicsCompleted(
        subjectId: String,
        chapterIndex: Int,
        topicKeys: List<String>,
        markCompleted: Boolean
    ) = withContext(Dispatchers.IO) {
        val studentId = activeStudentIdFlow.value ?: return@withContext
        val todayIso = LocalDate.now().toString()
        val targetStatus = if (markCompleted) TopicProgressStatus.COMPLETED else TopicProgressStatus.PENDING
        var delta = 0
        val entities = topicKeys.mapIndexed { idx, key ->
            val rowKey = "${studentId}::${key}"
            val prev = dao.getTopicProgressByRowKey(rowKey)
            val prevStatus = TopicProgressStatus.fromCode(prev?.status)
            if (markCompleted && prevStatus != TopicProgressStatus.COMPLETED) {
                delta += 1
            } else if (!markCompleted && prevStatus == TopicProgressStatus.COMPLETED && prev?.completedDateIso == todayIso) {
                delta -= 1
            }
            StudentTopicProgressEntity(
                rowKey = rowKey,
                studentId = studentId,
                topicKey = key,
                subjectId = subjectId,
                chapterIndex = chapterIndex,
                topicIndex = idx,
                status = targetStatus.code,
                completedDateIso = if (markCompleted) todayIso else "",
                pendingSync = true
            )
        }
        if (entities.isNotEmpty()) {
            dao.upsertTopicProgressList(entities)
        }
        if (delta != 0) {
            adjustTodayStudyLog(studentId, todayIso, delta)
        }
    }

    suspend fun saveChapterNote(chapterKey: String, noteText: String) = withContext(Dispatchers.IO) {
        val studentId = activeStudentIdFlow.value ?: return@withContext
        val rowKey = "${studentId}::${chapterKey}"
        dao.upsertChapterNote(
            StudentChapterNoteEntity(
                rowKey = rowKey,
                studentId = studentId,
                chapterKey = chapterKey,
                noteText = noteText.trim(),
                updatedAtEpochMs = System.currentTimeMillis(),
                pendingSync = true
            )
        )
    }

    suspend fun updateStudyTarget(plan: StudyTargetPlan) = withContext(Dispatchers.IO) {
        val studentId = activeStudentIdFlow.value ?: return@withContext
        dao.upsertStudentTarget(
            StudentTargetEntity(
                studentId = studentId,
                targetExamDateIso = plan.targetExamDateIso.trim(),
                targetExamTitle = plan.targetExamTitle.trim(),
                dailyTopicGoal = plan.dailyTopicGoal.coerceIn(1, 30),
                weeklyChapterGoal = plan.weeklyChapterGoal.coerceIn(1, 20),
                reminderEnabled = plan.reminderEnabled,
                reminderTime = plan.reminderTime.ifBlank { "20:00" },
                pendingSync = true
            )
        )
    }

    suspend fun syncWithCloud(): Boolean = withContext(Dispatchers.IO) {
        val studentId = activeStudentIdFlow.value ?: return@withContext false
        val token = readSessionToken()
        val api = supabaseApi ?: return@withContext false
        if (!supabaseConfig.isSupabaseConfigured || token.isBlank()) return@withContext false

        val target = dao.getStudentTargetSnapshot(studentId)
        val progress = dao.getTopicProgressSnapshot(studentId)
        val notes = dao.getChapterNotesSnapshot(studentId)
        val logs = dao.getStudyLogsSnapshot(studentId)

        val hasDirty = (target?.pendingSync == true) ||
            progress.any { it.pendingSync } ||
            notes.any { it.pendingSync } ||
            logs.any { it.pendingSync }

        if (hasDirty) {
            val payload = JSONObject().apply {
                put("p_session_token", token)
                if (target != null) {
                    put("p_target", JSONObject().apply {
                        put("target_exam_date", target.targetExamDateIso.ifBlank { JSONObject.NULL })
                        put("target_exam_title", target.targetExamTitle)
                        put("daily_topic_goal", target.dailyTopicGoal)
                        put("weekly_chapter_goal", target.weeklyChapterGoal)
                        put("reminder_enabled", target.reminderEnabled)
                        put("reminder_time", target.reminderTime)
                    })
                }
                put("p_progress", JSONArray().apply {
                    progress.filter { it.pendingSync }.forEach { item ->
                        put(JSONObject().apply {
                            put("topic_key", item.topicKey)
                            put("subject_id", item.subjectId)
                            put("chapter_index", item.chapterIndex)
                            put("topic_index", item.topicIndex)
                            put("status", item.status)
                            put("completed_date", item.completedDateIso.ifBlank { JSONObject.NULL })
                        })
                    }
                })
                put("p_notes", JSONArray().apply {
                    notes.filter { it.pendingSync }.forEach { note ->
                        put(JSONObject().apply {
                            put("chapter_key", note.chapterKey)
                            put("note_text", note.noteText)
                        })
                    }
                })
                put("p_study_logs", JSONArray().apply {
                    logs.filter { it.pendingSync }.forEach { log ->
                        put(JSONObject().apply {
                            put("study_date", log.dateIso)
                            put("topics_completed", log.topicsCompleted)
                            put("minutes_studied", log.minutesStudied)
                        })
                    }
                })
            }

            val reqBody = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val pushResp = runCatching { api.bdSyncStudentPortalData(reqBody) }.getOrNull()
            if (pushResp != null && pushResp.isSuccessful) {
                val pushJson = runCatching { JSONObject(pushResp.body()?.string().orEmpty()) }.getOrNull()
                if (pushJson?.optBoolean("ok", false) == true) {
                    dao.markTargetSynced(studentId)
                    dao.markTopicProgressSynced(studentId)
                    dao.markChapterNotesSynced(studentId)
                    dao.markStudyLogsSynced(studentId)
                }
            }
        }

        val pullResp = runCatching {
            api.bdFetchStudentPortalData(BdSessionTokenRequestDto(token))
        }.getOrNull()
        if (pullResp != null && pullResp.isSuccessful) {
            val pullJson = runCatching { JSONObject(pullResp.body()?.string().orEmpty()) }.getOrNull()
            if (pullJson?.optBoolean("ok", false) == true) {
                hydrateCloudPayloadIntoRoom(studentId, pullJson)
                return@withContext true
            }
        }
        false
    }

    private suspend fun adjustTodayStudyLog(studentId: String, dateIso: String, delta: Int) {
        val rowKey = "${studentId}::${dateIso}"
        val current = dao.getStudyLogByRowKey(rowKey)
        val nextCount = ((current?.topicsCompleted ?: 0) + delta).coerceAtLeast(0)
        val nextMinutes = (current?.minutesStudied ?: 0) + if (delta > 0) delta * 25 else 0
        dao.upsertStudyLog(
            StudentStudyLogEntity(
                rowKey = rowKey,
                studentId = studentId,
                dateIso = dateIso,
                topicsCompleted = nextCount,
                minutesStudied = nextMinutes.coerceAtLeast(0),
                pendingSync = true
            )
        )
    }

    private suspend fun hydrateCloudPayloadIntoRoom(studentId: String, root: JSONObject) {
        val targetObj = root.optJSONObject("target")
        if (targetObj != null) {
            dao.upsertStudentTarget(
                StudentTargetEntity(
                    studentId = studentId,
                    targetExamDateIso = targetObj.optString("target_exam_date", "")
                        .takeUnless { it == "null" } ?: "",
                    targetExamTitle = targetObj.optString("target_exam_title", ""),
                    dailyTopicGoal = targetObj.optInt("daily_topic_goal", 3).coerceIn(1, 30),
                    weeklyChapterGoal = targetObj.optInt("weekly_chapter_goal", 2).coerceIn(1, 20),
                    reminderEnabled = targetObj.optBoolean("reminder_enabled", false),
                    reminderTime = targetObj.optString("reminder_time", "20:00"),
                    pendingSync = false
                )
            )
        } else if (dao.getStudentTargetSnapshot(studentId) == null) {
            dao.upsertStudentTarget(StudentTargetEntity(studentId = studentId, pendingSync = false))
        }

        val progressArr = root.optJSONArray("progress")
        if (progressArr != null) {
            val items = mutableListOf<StudentTopicProgressEntity>()
            for (i in 0 until progressArr.length()) {
                val obj = progressArr.optJSONObject(i) ?: continue
                val topicKey = obj.optString("topic_key", "").takeIf { it.isNotBlank() } ?: continue
                items += StudentTopicProgressEntity(
                    rowKey = "${studentId}::${topicKey}",
                    studentId = studentId,
                    topicKey = topicKey,
                    subjectId = obj.optString("subject_id", ""),
                    chapterIndex = obj.optInt("chapter_index", 0),
                    topicIndex = obj.optInt("topic_index", 0),
                    status = obj.optString("status", TopicProgressStatus.PENDING.code),
                    completedDateIso = obj.optString("completed_date", "").takeUnless { it == "null" } ?: "",
                    pendingSync = false
                )
            }
            if (items.isNotEmpty()) dao.upsertTopicProgressList(items)
        }

        val notesArr = root.optJSONArray("notes")
        if (notesArr != null) {
            val items = mutableListOf<StudentChapterNoteEntity>()
            for (i in 0 until notesArr.length()) {
                val obj = notesArr.optJSONObject(i) ?: continue
                val chapterKey = obj.optString("chapter_key", "").takeIf { it.isNotBlank() } ?: continue
                items += StudentChapterNoteEntity(
                    rowKey = "${studentId}::${chapterKey}",
                    studentId = studentId,
                    chapterKey = chapterKey,
                    noteText = obj.optString("note_text", ""),
                    updatedAtEpochMs = System.currentTimeMillis(),
                    pendingSync = false
                )
            }
            if (items.isNotEmpty()) dao.upsertChapterNotes(items)
        }

        val logsArr = root.optJSONArray("study_logs")
        if (logsArr != null) {
            val items = mutableListOf<StudentStudyLogEntity>()
            for (i in 0 until logsArr.length()) {
                val obj = logsArr.optJSONObject(i) ?: continue
                val dateIso = obj.optString("study_date", "").takeIf { it.isNotBlank() && it != "null" } ?: continue
                items += StudentStudyLogEntity(
                    rowKey = "${studentId}::${dateIso}",
                    studentId = studentId,
                    dateIso = dateIso,
                    topicsCompleted = obj.optInt("topics_completed", 0),
                    minutesStudied = obj.optInt("minutes_studied", 0),
                    pendingSync = false
                )
            }
            if (items.isNotEmpty()) dao.upsertStudyLogs(items)
        }
    }

    private fun extractRpcErrorMessage(raw: String): String? = runCatching {
        val obj = JSONObject(raw)
        obj.optString("message").takeIf { it.isNotBlank() }
            ?: obj.optString("error").takeIf { it.isNotBlank() }
    }.getOrNull()

    private fun JSONObject.toAccountEntity(isCloudSynced: Boolean): StudentLocalAccountEntity {
        val rawAvatar = optString("avatar_url", "").takeIf { it.isNotBlank() && it != "null" }.orEmpty()
        return StudentLocalAccountEntity(
            id = optString("id", UUID.randomUUID().toString()),
            fullName = optString("full_name", ""),
            academicSession = optString("academic_session", ""),
            academicYear = optString("academic_year", AcademicYear.FIRST.code),
            rollNumber = optString("roll_number", ""),
            registrationNumber = optString("registration_number", ""),
            username = optString("username", ""),
            passwordHash = "",
            passwordSalt = "",
            createdAt = optString("created_at", ""),
            isCloudSynced = isCloudSynced,
            avatarUrl = rawAvatar
        )
    }

    private fun StudentLocalAccountEntity.toDomain(): StudentProfile = StudentProfile(
        id = id,
        fullName = fullName,
        academicSession = academicSession,
        academicYear = AcademicYear.fromCode(academicYear),
        rollNumber = rollNumber,
        registrationNumber = registrationNumber,
        username = username,
        createdAt = createdAt,
        isCloudSynced = isCloudSynced,
        avatarUrl = avatarUrl
    )

    private fun StudentTargetEntity.toDomain(): StudyTargetPlan = StudyTargetPlan(
        targetExamDateIso = targetExamDateIso,
        targetExamTitle = targetExamTitle,
        dailyTopicGoal = dailyTopicGoal,
        weeklyChapterGoal = weeklyChapterGoal,
        reminderEnabled = reminderEnabled,
        reminderTime = reminderTime
    )

    private fun generateRandomSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun hashPasswordPbkdf2(password: String, saltBase64: String): String {
        val saltBytes = Base64.decode(saltBase64, Base64.NO_WRAP)
        val spec = PBEKeySpec(password.toCharArray(), saltBytes, 310_000, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val derived = factory.generateSecret(spec).encoded
        spec.clearPassword()
        return Base64.encodeToString(derived, Base64.NO_WRAP)
    }

    private fun verifyPasswordPbkdf2(password: String, saltBase64: String, expectedHashBase64: String): Boolean {
        val actual = Base64.decode(hashPasswordPbkdf2(password, saltBase64), Base64.NO_WRAP)
        val expected = Base64.decode(expectedHashBase64, Base64.NO_WRAP)
        return MessageDigest.isEqual(actual, expected)
    }

    companion object {
        private const val KEY_ACTIVE_STUDENT_ID = "active_student_id"
        private const val KEY_SESSION_TOKEN = "active_session_token"
        private const val KEY_CLOUDINARY_CLOUD_NAME = "cloudinary_cloud_name"
        private const val KEY_CLOUDINARY_UPLOAD_PRESET = "cloudinary_upload_preset"
    }
}
