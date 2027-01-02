package com.example.domain.model

import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.ceil

enum class TopicProgressStatus(
    val code: String,
    val labelBn: String,
    val labelEn: String
) {
    PENDING("PENDING", "বাকি", "Pending"),
    REVIEW("REVIEW", "রিভিশন", "Review"),
    COMPLETED("COMPLETED", "সম্পন্ন", "Done");

    fun nextStatus(): TopicProgressStatus = when (this) {
        PENDING -> REVIEW
        REVIEW -> COMPLETED
        COMPLETED -> PENDING
    }

    companion object {
        fun fromCode(raw: String?): TopicProgressStatus =
            entries.firstOrNull { it.code.equals(raw?.trim(), ignoreCase = true) } ?: PENDING
    }
}

enum class PaceStatus {
    NO_EXAM_SET,
    COMPLETED,
    EXPIRED,
    ON_TRACK,
    NEEDS_BOOST
}

data class StudentProfile(
    val id: String,
    val fullName: String,
    val academicSession: String,
    val academicYear: AcademicYear,
    val rollNumber: String,
    val registrationNumber: String,
    val username: String,
    val createdAt: String = "",
    val isCloudSynced: Boolean = false,
    val avatarUrl: String = ""
)

data class TopicProgressRecord(
    val topicKey: String,
    val subjectId: String,
    val chapterIndex: Int,
    val topicIndex: Int,
    val status: TopicProgressStatus,
    val completedDateIso: String = ""
)

data class ChapterProgressNote(
    val chapterKey: String,
    val noteText: String,
    val updatedAtEpochMs: Long = 0L
)

data class StudyTargetPlan(
    val targetExamDateIso: String = "",
    val targetExamTitle: String = "",
    val dailyTopicGoal: Int = 3,
    val weeklyChapterGoal: Int = 2,
    val reminderEnabled: Boolean = false,
    val reminderTime: String = "20:00"
)

data class DailyStudyActivity(
    val dateIso: String,
    val topicsCompleted: Int,
    val minutesStudied: Int = 0
)

data class TrackedTopicItem(
    val topicKey: String,
    val subjectId: String,
    val chapterIndex: Int,
    val topicIndex: Int,
    val title: String,
    val status: TopicProgressStatus
)

data class ChapterProgressSummary(
    val chapterKey: String,
    val subjectId: String,
    val chapterIndex: Int,
    val title: String,
    val completedTopics: Int,
    val reviewTopics: Int,
    val totalTopics: Int,
    val percent: Float,
    val noteText: String,
    val topics: List<TrackedTopicItem>
) {
    val isCompleted: Boolean get() = totalTopics > 0 && completedTopics >= totalTopics
}

data class SubjectProgressSummary(
    val subjectId: String,
    val subjectName: String,
    val subjectCode: String,
    val completedTopics: Int,
    val reviewTopics: Int,
    val totalTopics: Int,
    val completedChapters: Int,
    val totalChapters: Int,
    val percent: Float,
    val chapters: List<ChapterProgressSummary>
) {
    val isCompleted: Boolean get() = totalTopics > 0 && completedTopics >= totalTopics
}

data class DailyStudyBarPoint(
    val dateIso: String,
    val dayShortBn: String,
    val topicsCompleted: Int
)

data class SuggestedTopicItem(
    val topicKey: String,
    val subjectId: String,
    val subjectName: String,
    val chapterIndex: Int,
    val chapterTitle: String,
    val topicIndex: Int,
    val topicTitle: String,
    val status: TopicProgressStatus
)

data class StudentPortalAnalytics(
    val overallPercent: Float = 0f,
    val totalSubjects: Int = 0,
    val completedSubjects: Int = 0,
    val totalChapters: Int = 0,
    val completedChapters: Int = 0,
    val totalTopics: Int = 0,
    val completedTopics: Int = 0,
    val reviewTopics: Int = 0,
    val pendingTopics: Int = 0,
    val subjectSummaries: List<SubjectProgressSummary> = emptyList(),
    val todayCompletedCount: Int = 0,
    val dailyGoal: Int = 3,
    val daysUntilExam: Long? = null,
    val requiredTopicsPerDay: Double = 0.0,
    val paceStatus: PaceStatus = PaceStatus.NO_EXAM_SET,
    val currentStreakDays: Int = 0,
    val weeklyActivity7Days: List<DailyStudyBarPoint> = emptyList(),
    val nextSuggestedTopics: List<SuggestedTopicItem> = emptyList()
)

data class RegistrationFormValidation(
    val isValid: Boolean,
    val errorMessage: String? = null
)

object StudentPortalLogic {

    private val usernamePattern = Regex("^[a-zA-Z0-9._-]{3,32}$")

    fun buildTopicKey(subjectId: String, chapterIndex: Int, topicIndex: Int): String =
        "${subjectId.trim()}::ch_${chapterIndex}::tp_${topicIndex}"

    fun buildChapterKey(subjectId: String, chapterIndex: Int): String =
        "${subjectId.trim()}::ch_${chapterIndex}"

    fun validateRegistrationForm(
        fullName: String,
        academicSession: String,
        rollNumber: String,
        registrationNumber: String,
        username: String,
        password: String,
        confirmPassword: String
    ): RegistrationFormValidation {
        if (fullName.trim().length < 2) {
            return RegistrationFormValidation(false, "শিক্ষার্থীর পূর্ণ নাম কমপক্ষে ২ অক্ষরের হতে হবে")
        }
        if (academicSession.trim().length < 4 || academicSession.equals("All", ignoreCase = true)) {
            return RegistrationFormValidation(false, "সঠিক সেশন নির্বাচন করুন (যেমন: 2024-25)")
        }
        if (rollNumber.trim().isEmpty()) {
            return RegistrationFormValidation(false, "রোল নম্বর দিন")
        }
        if (registrationNumber.trim().isEmpty()) {
            return RegistrationFormValidation(false, "রেজিস্ট্রেশন নম্বর দিন")
        }
        val cleanUser = username.trim()
        if (!usernamePattern.matches(cleanUser)) {
            return RegistrationFormValidation(
                false,
                "ইউজারনেম ৩-৩২ অক্ষরের হতে হবে (ইংরেজি অক্ষর, সংখ্যা, '.', '_', '-')"
            )
        }
        if (password.length < 6) {
            return RegistrationFormValidation(false, "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে")
        }
        if (password != confirmPassword) {
            return RegistrationFormValidation(false, "পাসওয়ার্ড ও কনফার্ম পাসওয়ার্ড মিলছে না")
        }
        return RegistrationFormValidation(true, null)
    }

    fun validateLoginForm(
        identifier: String,
        password: String
    ): RegistrationFormValidation {
        if (identifier.trim().isEmpty()) {
            return RegistrationFormValidation(false, "ইউজারনেম বা রোল নম্বর দিন")
        }
        if (password.isEmpty()) {
            return RegistrationFormValidation(false, "পাসওয়ার্ড দিন")
        }
        return RegistrationFormValidation(true, null)
    }

    fun filterSyllabusForYear(
        allSubjects: List<SyllabusSubjectItem>,
        academicYear: AcademicYear
    ): List<SyllabusSubjectItem> {
        return allSubjects.filter { item ->
            item.academicYear.equals(academicYear.code, ignoreCase = true) ||
                item.academicYear.equals("all", ignoreCase = true)
        }
    }

    fun computeAnalytics(
        studentYear: AcademicYear,
        allSyllabusSubjects: List<SyllabusSubjectItem>,
        progressMap: Map<String, TopicProgressRecord>,
        chapterNotesMap: Map<String, String>,
        targetPlan: StudyTargetPlan,
        studyLogs: List<DailyStudyActivity>,
        today: LocalDate = LocalDate.now()
    ): StudentPortalAnalytics {
        val yearSubjects = filterSyllabusForYear(allSyllabusSubjects, studentYear)
        val subjectSummaries = yearSubjects.map { subject ->
            val chapterList = subject.chapters.mapIndexed { chapterIdx, chapter ->
                val rawTopics = if (chapter.topics.isNotEmpty()) {
                    chapter.topics
                } else {
                    listOf(chapter.title)
                }
                val trackedTopics = rawTopics.mapIndexed { topicIdx, topicTitle ->
                    val key = buildTopicKey(subject.id, chapterIdx, topicIdx)
                    val status = progressMap[key]?.status ?: TopicProgressStatus.PENDING
                    TrackedTopicItem(
                        topicKey = key,
                        subjectId = subject.id,
                        chapterIndex = chapterIdx,
                        topicIndex = topicIdx,
                        title = topicTitle,
                        status = status
                    )
                }
                val completedCount = trackedTopics.count { it.status == TopicProgressStatus.COMPLETED }
                val reviewCount = trackedTopics.count { it.status == TopicProgressStatus.REVIEW }
                val chTotal = trackedTopics.size
                val chPercent = if (chTotal > 0) completedCount.toFloat() / chTotal.toFloat() else 0f
                val chKey = buildChapterKey(subject.id, chapterIdx)
                ChapterProgressSummary(
                    chapterKey = chKey,
                    subjectId = subject.id,
                    chapterIndex = chapterIdx,
                    title = chapter.title,
                    completedTopics = completedCount,
                    reviewTopics = reviewCount,
                    totalTopics = chTotal,
                    percent = chPercent,
                    noteText = chapterNotesMap[chKey].orEmpty(),
                    topics = trackedTopics
                )
            }
            val subjTotalTopics = chapterList.sumOf { it.totalTopics }
            val subjCompletedTopics = chapterList.sumOf { it.completedTopics }
            val subjReviewTopics = chapterList.sumOf { it.reviewTopics }
            val subjCompletedChapters = chapterList.count { it.isCompleted }
            val subjPercent = if (subjTotalTopics > 0) {
                subjCompletedTopics.toFloat() / subjTotalTopics.toFloat()
            } else {
                0f
            }
            SubjectProgressSummary(
                subjectId = subject.id,
                subjectName = subject.subjectName,
                subjectCode = subject.subjectCode,
                completedTopics = subjCompletedTopics,
                reviewTopics = subjReviewTopics,
                totalTopics = subjTotalTopics,
                completedChapters = subjCompletedChapters,
                totalChapters = chapterList.size,
                percent = subjPercent,
                chapters = chapterList
            )
        }

        val totalTopics = subjectSummaries.sumOf { it.totalTopics }
        val completedTopics = subjectSummaries.sumOf { it.completedTopics }
        val reviewTopics = subjectSummaries.sumOf { it.reviewTopics }
        val pendingTopics = (totalTopics - completedTopics - reviewTopics).coerceAtLeast(0)
        val totalChapters = subjectSummaries.sumOf { it.totalChapters }
        val completedChapters = subjectSummaries.sumOf { it.completedChapters }
        val completedSubjects = subjectSummaries.count { it.isCompleted }
        val overallPercent = if (totalTopics > 0) {
            completedTopics.toFloat() / totalTopics.toFloat()
        } else {
            0f
        }

        val logByDate = studyLogs.associateBy { it.dateIso }
        val todayIso = today.toString()
        val todayCompleted = logByDate[todayIso]?.topicsCompleted ?: 0

        val parsedTargetDate = runCatching {
            if (targetPlan.targetExamDateIso.isNotBlank()) LocalDate.parse(targetPlan.targetExamDateIso) else null
        }.getOrNull()

        val daysLeft = parsedTargetDate?.let { ChronoUnit.DAYS.between(today, it) }
        val remainingToFinish = (totalTopics - completedTopics).coerceAtLeast(0)
        val dailyGoal = targetPlan.dailyTopicGoal.coerceIn(1, 30)

        val (paceStatus, requiredPerDay) = when {
            totalTopics > 0 && remainingToFinish == 0 -> PaceStatus.COMPLETED to 0.0
            parsedTargetDate == null -> PaceStatus.NO_EXAM_SET to dailyGoal.toDouble()
            daysLeft != null && daysLeft <= 0L -> PaceStatus.EXPIRED to remainingToFinish.toDouble()
            daysLeft != null && daysLeft > 0L -> {
                val needed = remainingToFinish.toDouble() / daysLeft.toDouble()
                val status = if (ceil(needed).toInt() <= dailyGoal) {
                    PaceStatus.ON_TRACK
                } else {
                    PaceStatus.NEEDS_BOOST
                }
                status to needed
            }
            else -> PaceStatus.NO_EXAM_SET to dailyGoal.toDouble()
        }

        // Consecutive streak days (checks today first; if today has 0 yet, allows yesterday as active streak start)
        var streak = 0
        var cursor = today
        if ((logByDate[cursor.toString()]?.topicsCompleted ?: 0) <= 0) {
            cursor = today.minusDays(1)
        }
        while (true) {
            val count = logByDate[cursor.toString()]?.topicsCompleted ?: 0
            if (count > 0) {
                streak++
                cursor = cursor.minusDays(1)
            } else {
                break
            }
        }

        // 7-day trend ending today
        val weeklyPoints = (6 downTo 0).map { offset ->
            val d = today.minusDays(offset.toLong())
            val iso = d.toString()
            DailyStudyBarPoint(
                dateIso = iso,
                dayShortBn = bengaliShortDay(d),
                topicsCompleted = logByDate[iso]?.topicsCompleted ?: 0
            )
        }

        // Up to 4 actionable suggestions: prioritize REVIEW first, then earliest PENDING topics
        val reviewSuggestions = mutableListOf<SuggestedTopicItem>()
        val pendingSuggestions = mutableListOf<SuggestedTopicItem>()
        for (subj in subjectSummaries) {
            for (ch in subj.chapters) {
                for (tp in ch.topics) {
                    if (tp.status == TopicProgressStatus.REVIEW && reviewSuggestions.size < 4) {
                        reviewSuggestions += SuggestedTopicItem(
                            topicKey = tp.topicKey,
                            subjectId = subj.subjectId,
                            subjectName = subj.subjectName,
                            chapterIndex = ch.chapterIndex,
                            chapterTitle = ch.title,
                            topicIndex = tp.topicIndex,
                            topicTitle = tp.title,
                            status = tp.status
                        )
                    } else if (tp.status == TopicProgressStatus.PENDING && pendingSuggestions.size < 4) {
                        pendingSuggestions += SuggestedTopicItem(
                            topicKey = tp.topicKey,
                            subjectId = subj.subjectId,
                            subjectName = subj.subjectName,
                            chapterIndex = ch.chapterIndex,
                            chapterTitle = ch.title,
                            topicIndex = tp.topicIndex,
                            topicTitle = tp.title,
                            status = tp.status
                        )
                    }
                }
            }
        }
        val combinedSuggestions = (reviewSuggestions + pendingSuggestions).take(4)

        return StudentPortalAnalytics(
            overallPercent = overallPercent,
            totalSubjects = subjectSummaries.size,
            completedSubjects = completedSubjects,
            totalChapters = totalChapters,
            completedChapters = completedChapters,
            totalTopics = totalTopics,
            completedTopics = completedTopics,
            reviewTopics = reviewTopics,
            pendingTopics = pendingTopics,
            subjectSummaries = subjectSummaries,
            todayCompletedCount = todayCompleted,
            dailyGoal = dailyGoal,
            daysUntilExam = daysLeft,
            requiredTopicsPerDay = requiredPerDay,
            paceStatus = paceStatus,
            currentStreakDays = streak,
            weeklyActivity7Days = weeklyPoints,
            nextSuggestedTopics = combinedSuggestions
        )
    }

    private fun bengaliShortDay(date: LocalDate): String = when (date.dayOfWeek) {
        java.time.DayOfWeek.SATURDAY -> "শনি"
        java.time.DayOfWeek.SUNDAY -> "রবি"
        java.time.DayOfWeek.MONDAY -> "সোম"
        java.time.DayOfWeek.TUESDAY -> "মঙ্গল"
        java.time.DayOfWeek.WEDNESDAY -> "বুধ"
        java.time.DayOfWeek.THURSDAY -> "বৃহঃ"
        java.time.DayOfWeek.FRIDAY -> "শুক্র"
        else -> date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
    }
}
