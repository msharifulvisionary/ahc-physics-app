package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AcademicDao {

    // Routines
    @Query("SELECT * FROM class_routines ORDER BY dayOfWeek ASC, startTime ASC")
    fun observeAllRoutines(): Flow<List<ClassRoutineEntity>>

    @Query("SELECT * FROM class_routines WHERE dayOfWeek = :dayOfWeek ORDER BY startTime ASC")
    suspend fun getRoutinesForDaySnapshot(dayOfWeek: Int): List<ClassRoutineEntity>

    @Query("SELECT * FROM class_routines ORDER BY dayOfWeek ASC, startTime ASC")
    suspend fun getAllRoutinesSnapshot(): List<ClassRoutineEntity>

    @Query("DELETE FROM class_routines")
    suspend fun clearRoutines()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutines(items: List<ClassRoutineEntity>)

    @Transaction
    suspend fun replaceRoutines(items: List<ClassRoutineEntity>) {
        clearRoutines()
        if (items.isNotEmpty()) insertRoutines(items)
    }

    // Notices
    @Query("SELECT * FROM notices ORDER BY publishedAt DESC")
    fun observeAllNotices(): Flow<List<NoticeEntity>>

    @Query("SELECT * FROM notices WHERE id = :id LIMIT 1")
    fun observeNoticeById(id: String): Flow<NoticeEntity?>

    @Query("SELECT * FROM notices ORDER BY publishedAt DESC LIMIT :limit")
    suspend fun getLatestNoticesSnapshot(limit: Int): List<NoticeEntity>

    @Query("DELETE FROM notices")
    suspend fun clearNotices()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotices(items: List<NoticeEntity>)

    @Transaction
    suspend fun replaceNotices(items: List<NoticeEntity>) {
        clearNotices()
        if (items.isNotEmpty()) insertNotices(items)
    }

    // Exams (Countdown)
    @Query("SELECT * FROM exams ORDER BY examDateIso ASC")
    fun observeAllExams(): Flow<List<ExamInfoEntity>>

    @Query("SELECT * FROM exams ORDER BY examDateIso ASC")
    suspend fun getExamsSnapshot(): List<ExamInfoEntity>

    @Query("DELETE FROM exams")
    suspend fun clearExams()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExams(items: List<ExamInfoEntity>)

    @Transaction
    suspend fun replaceExams(items: List<ExamInfoEntity>) {
        clearExams()
        if (items.isNotEmpty()) insertExams(items)
    }

    // Exam Groups, Subjects & Gallery
    @Query("SELECT * FROM exam_groups ORDER BY createdAt DESC")
    fun observeExamGroups(): Flow<List<ExamGroupEntity>>

    @Query("SELECT * FROM exam_groups ORDER BY createdAt DESC")
    suspend fun getExamGroupsSnapshot(): List<ExamGroupEntity>

    @Query("DELETE FROM exam_groups")
    suspend fun clearExamGroups()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamGroups(items: List<ExamGroupEntity>)

    @Transaction
    suspend fun replaceExamGroups(items: List<ExamGroupEntity>) {
        clearExamGroups()
        if (items.isNotEmpty()) insertExamGroups(items)
    }

    @Query("SELECT * FROM exam_subjects ORDER BY examDate ASC")
    fun observeExamSubjects(): Flow<List<ExamSubjectEntity>>

    @Query("SELECT * FROM exam_subjects ORDER BY examDate ASC, displayOrder ASC")
    suspend fun getExamSubjectsSnapshot(): List<ExamSubjectEntity>

    @Query("DELETE FROM exam_subjects")
    suspend fun clearExamSubjects()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamSubjects(items: List<ExamSubjectEntity>)

    @Transaction
    suspend fun replaceExamSubjects(items: List<ExamSubjectEntity>) {
        clearExamSubjects()
        if (items.isNotEmpty()) insertExamSubjects(items)
    }

    @Query("SELECT * FROM exam_gallery ORDER BY createdAt DESC")
    fun observeExamGallery(): Flow<List<ExamGalleryEntity>>

    @Query("SELECT * FROM exam_gallery ORDER BY createdAt DESC")
    suspend fun getExamGallerySnapshot(): List<ExamGalleryEntity>

    @Query("DELETE FROM exam_gallery")
    suspend fun clearExamGallery()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamGallery(items: List<ExamGalleryEntity>)

    @Transaction
    suspend fun replaceExamGallery(items: List<ExamGalleryEntity>) {
        clearExamGallery()
        if (items.isNotEmpty()) insertExamGallery(items)
    }

    // News Articles
    @Query("SELECT * FROM news_articles ORDER BY createdAt DESC")
    fun observeNewsArticles(): Flow<List<NewsArticleEntity>>

    @Query("SELECT * FROM news_articles WHERE id = :id LIMIT 1")
    fun observeNewsById(id: String): Flow<NewsArticleEntity?>

    @Query("DELETE FROM news_articles")
    suspend fun clearNewsArticles()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNewsArticles(items: List<NewsArticleEntity>)

    @Transaction
    suspend fun replaceNewsArticles(items: List<NewsArticleEntity>) {
        clearNewsArticles()
        if (items.isNotEmpty()) insertNewsArticles(items)
    }

    // Study Notes
    @Query("SELECT * FROM study_notes ORDER BY createdAt DESC")
    fun observeStudyNotes(): Flow<List<StudyNoteEntity>>

    @Query("DELETE FROM study_notes")
    suspend fun clearStudyNotes()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyNotes(items: List<StudyNoteEntity>)

    @Transaction
    suspend fun replaceStudyNotes(items: List<StudyNoteEntity>) {
        clearStudyNotes()
        if (items.isNotEmpty()) insertStudyNotes(items)
    }

    // Syllabus Subjects (Subject Index)
    @Query("SELECT * FROM syllabus_subjects ORDER BY id ASC")
    fun observeSyllabusSubjects(): Flow<List<SyllabusSubjectEntity>>

    @Query("DELETE FROM syllabus_subjects")
    suspend fun clearSyllabusSubjects()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyllabusSubjects(items: List<SyllabusSubjectEntity>)

    @Transaction
    suspend fun replaceSyllabusSubjects(items: List<SyllabusSubjectEntity>) {
        clearSyllabusSubjects()
        if (items.isNotEmpty()) insertSyllabusSubjects(items)
    }

    // Book Images
    @Query("SELECT * FROM book_images ORDER BY displayOrder ASC, id ASC")
    fun observeBookImages(): Flow<List<BookImageEntity>>

    @Query("DELETE FROM book_images")
    suspend fun clearBookImages()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookImages(items: List<BookImageEntity>)

    @Transaction
    suspend fun replaceBookImages(items: List<BookImageEntity>) {
        clearBookImages()
        if (items.isNotEmpty()) insertBookImages(items)
    }

    // Subjects (Book List & Marking Evaluation)
    @Query("SELECT * FROM subjects ORDER BY displayOrder ASC, id ASC")
    fun observeSubjects(): Flow<List<SubjectEntity>>

    @Query("DELETE FROM subjects")
    suspend fun clearSubjects()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(items: List<SubjectEntity>)

    @Transaction
    suspend fun replaceSubjects(items: List<SubjectEntity>) {
        clearSubjects()
        if (items.isNotEmpty()) insertSubjects(items)
    }

    // Study Resources (Widgets & legacy summary)
    @Query("SELECT * FROM study_resources ORDER BY updatedAt DESC")
    fun observeAllStudyResources(): Flow<List<StudyResourceEntity>>

    @Query("SELECT * FROM study_resources ORDER BY updatedAt DESC LIMIT :limit")
    suspend fun getStudyResourcesSnapshot(limit: Int): List<StudyResourceEntity>

    @Query("DELETE FROM study_resources")
    suspend fun clearStudyResources()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyResources(items: List<StudyResourceEntity>)

    @Transaction
    suspend fun replaceStudyResources(items: List<StudyResourceEntity>) {
        clearStudyResources()
        if (items.isNotEmpty()) insertStudyResources(items)
    }

    // Sync metadata
    @Query("SELECT * FROM sync_metadata WHERE entityKey = :key LIMIT 1")
    fun observeSyncMetadata(key: String): Flow<SyncMetadataEntity?>

    @Query("SELECT * FROM sync_metadata WHERE entityKey = :key LIMIT 1")
    suspend fun getSyncMetadataSnapshot(key: String): SyncMetadataEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSyncMetadata(metadata: SyncMetadataEntity)

    // Scrolling Updates Ticker
    @Query("SELECT * FROM scrolling_updates ORDER BY createdAt DESC")
    fun observeScrollingUpdates(): Flow<List<ScrollingUpdateEntity>>

    @Query("DELETE FROM scrolling_updates")
    suspend fun clearScrollingUpdates()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScrollingUpdates(items: List<ScrollingUpdateEntity>)

    @Transaction
    suspend fun replaceScrollingUpdates(items: List<ScrollingUpdateEntity>) {
        clearScrollingUpdates()
        if (items.isNotEmpty()) insertScrollingUpdates(items)
    }

    // Sliding Hero Gallery
    @Query("SELECT * FROM hero_slides ORDER BY displayOrder ASC, id ASC")
    fun observeHeroSlides(): Flow<List<HeroSlideEntity>>

    @Query("DELETE FROM hero_slides")
    suspend fun clearHeroSlides()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHeroSlides(items: List<HeroSlideEntity>)

    @Transaction
    suspend fun replaceHeroSlides(items: List<HeroSlideEntity>) {
        clearHeroSlides()
        if (items.isNotEmpty()) insertHeroSlides(items)
    }

    // Academic Holidays
    @Query("SELECT * FROM academic_holidays ORDER BY startDate ASC")
    fun observeHolidays(): Flow<List<AcademicHolidayEntity>>

    @Query("SELECT * FROM academic_holidays ORDER BY startDate ASC")
    suspend fun getHolidaysSnapshot(): List<AcademicHolidayEntity>

    @Query("DELETE FROM academic_holidays")
    suspend fun clearHolidays()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHolidays(items: List<AcademicHolidayEntity>)

    @Transaction
    suspend fun replaceHolidays(items: List<AcademicHolidayEntity>) {
        clearHolidays()
        if (items.isNotEmpty()) insertHolidays(items)
    }

    // Teachers
    @Query("SELECT * FROM teachers ORDER BY displayOrder ASC, createdAt DESC")
    fun observeTeachers(): Flow<List<TeacherEntity>>

    @Query("DELETE FROM teachers")
    suspend fun clearTeachers()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeachers(items: List<TeacherEntity>)

    @Transaction
    suspend fun replaceTeachers(items: List<TeacherEntity>) {
        clearTeachers()
        if (items.isNotEmpty()) insertTeachers(items)
    }

    // Staff
    @Query("SELECT * FROM staff ORDER BY displayOrder ASC, createdAt DESC")
    fun observeStaff(): Flow<List<StaffEntity>>

    @Query("DELETE FROM staff")
    suspend fun clearStaff()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaff(items: List<StaffEntity>)

    @Transaction
    suspend fun replaceStaff(items: List<StaffEntity>) {
        clearStaff()
        if (items.isNotEmpty()) insertStaff(items)
    }

    // Google Calendar Public Holidays
    @Query("SELECT * FROM google_holidays ORDER BY dateIso ASC")
    fun observeGoogleHolidays(): Flow<List<GoogleHolidayEntity>>

    @Query("SELECT * FROM google_holidays ORDER BY dateIso ASC")
    suspend fun getGoogleHolidaysSnapshot(): List<GoogleHolidayEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoogleHolidays(items: List<GoogleHolidayEntity>)

    // Question Sessions
    @Query("SELECT * FROM question_sessions ORDER BY displayOrder ASC, createdAt ASC")
    fun observeQuestionSessions(): Flow<List<QuestionSessionEntity>>

    @Query("DELETE FROM question_sessions")
    suspend fun clearQuestionSessions()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestionSessions(items: List<QuestionSessionEntity>)

    @Transaction
    suspend fun replaceQuestionSessions(items: List<QuestionSessionEntity>) {
        clearQuestionSessions()
        if (items.isNotEmpty()) insertQuestionSessions(items)
    }

    // Question Papers
    @Query("SELECT * FROM question_papers ORDER BY examDate ASC, createdAt ASC")
    fun observeQuestionPapers(): Flow<List<QuestionPaperEntity>>

    @Query("DELETE FROM question_papers")
    suspend fun clearQuestionPapers()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestionPapers(items: List<QuestionPaperEntity>)

    @Transaction
    suspend fun replaceQuestionPapers(items: List<QuestionPaperEntity>) {
        clearQuestionPapers()
        if (items.isNotEmpty()) insertQuestionPapers(items)
    }

    // Question Paper Subjects
    @Query("SELECT * FROM question_paper_subjects ORDER BY id ASC")
    fun observeQuestionPaperSubjects(): Flow<List<QuestionPaperSubjectEntity>>

    @Query("DELETE FROM question_paper_subjects")
    suspend fun clearQuestionPaperSubjects()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestionPaperSubjects(items: List<QuestionPaperSubjectEntity>)

    @Transaction
    suspend fun replaceQuestionPaperSubjects(items: List<QuestionPaperSubjectEntity>) {
        clearQuestionPaperSubjects()
        if (items.isNotEmpty()) insertQuestionPaperSubjects(items)
    }

    // Question Excluded Subjects
    @Query("SELECT * FROM question_excluded_subjects")
    fun observeQuestionExcludedSubjects(): Flow<List<QuestionExcludedSubjectEntity>>

    @Query("DELETE FROM question_excluded_subjects")
    suspend fun clearQuestionExcludedSubjects()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestionExcludedSubjects(items: List<QuestionExcludedSubjectEntity>)

    @Transaction
    suspend fun replaceQuestionExcludedSubjects(items: List<QuestionExcludedSubjectEntity>) {
        clearQuestionExcludedSubjects()
        if (items.isNotEmpty()) insertQuestionExcludedSubjects(items)
    }

    // Campus Locations
    @Query("SELECT * FROM campus_locations ORDER BY orderIndex ASC, name ASC")
    fun observeCampusLocations(): Flow<List<CampusLocationEntity>>

    @Query("DELETE FROM campus_locations")
    suspend fun clearCampusLocations()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampusLocations(items: List<CampusLocationEntity>)

    @Transaction
    suspend fun replaceCampusLocations(items: List<CampusLocationEntity>) {
        clearCampusLocations()
        if (items.isNotEmpty()) insertCampusLocations(items)
    }

    // Leadership Profiles
    @Query("SELECT * FROM leadership_profiles ORDER BY sortOrder ASC, id ASC")
    fun observeLeadershipProfiles(): Flow<List<LeadershipProfileEntity>>

    @Query("DELETE FROM leadership_profiles")
    suspend fun clearLeadershipProfiles()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeadershipProfiles(items: List<LeadershipProfileEntity>)

    @Transaction
    suspend fun replaceLeadershipProfiles(items: List<LeadershipProfileEntity>) {
        clearLeadershipProfiles()
        if (items.isNotEmpty()) insertLeadershipProfiles(items)
    }

    // Physics Quotes
    @Query("SELECT * FROM physics_quotes ORDER BY createdAt ASC, id ASC")
    fun observePhysicsQuotes(): Flow<List<PhysicsQuoteEntity>>

    @Query("DELETE FROM physics_quotes")
    suspend fun clearPhysicsQuotes()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhysicsQuotes(items: List<PhysicsQuoteEntity>)

    @Transaction
    suspend fun replacePhysicsQuotes(items: List<PhysicsQuoteEntity>) {
        clearPhysicsQuotes()
        if (items.isNotEmpty()) insertPhysicsQuotes(items)
    }

    // Blood Donors
    @Query("SELECT * FROM blood_donors ORDER BY roll ASC")
    fun observeBloodDonors(): Flow<List<BloodDonorEntity>>

    @Query("DELETE FROM blood_donors")
    suspend fun clearBloodDonors()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBloodDonors(items: List<BloodDonorEntity>)

    @Transaction
    suspend fun replaceBloodDonors(items: List<BloodDonorEntity>) {
        clearBloodDonors()
        if (items.isNotEmpty()) insertBloodDonors(items)
    }

    // Blood Banner Slides
    @Query("SELECT * FROM blood_banner_slides ORDER BY createdAt DESC")
    fun observeBloodBannerSlides(): Flow<List<BloodBannerSlideEntity>>

    @Query("DELETE FROM blood_banner_slides")
    suspend fun clearBloodBannerSlides()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBloodBannerSlides(items: List<BloodBannerSlideEntity>)

    @Transaction
    suspend fun replaceBloodBannerSlides(items: List<BloodBannerSlideEntity>) {
        clearBloodBannerSlides()
        if (items.isNotEmpty()) insertBloodBannerSlides(items)
    }

    // Blood Campaigns
    @Query("SELECT * FROM blood_campaigns ORDER BY createdAt DESC")
    fun observeBloodCampaigns(): Flow<List<BloodCampaignEntity>>

    @Query("DELETE FROM blood_campaigns")
    suspend fun clearBloodCampaigns()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBloodCampaigns(items: List<BloodCampaignEntity>)

    @Transaction
    suspend fun replaceBloodCampaigns(items: List<BloodCampaignEntity>) {
        clearBloodCampaigns()
        if (items.isNotEmpty()) insertBloodCampaigns(items)
    }

    // Blood Donations
    @Query("SELECT * FROM blood_donations ORDER BY createdAt DESC")
    fun observeBloodDonations(): Flow<List<BloodDonationEntity>>

    @Query("DELETE FROM blood_donations")
    suspend fun clearBloodDonations()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBloodDonations(items: List<BloodDonationEntity>)

    @Transaction
    suspend fun replaceBloodDonations(items: List<BloodDonationEntity>) {
        clearBloodDonations()
        if (items.isNotEmpty()) insertBloodDonations(items)
    }

    // Student Portal (App-only bd_* tables)
    @Query("SELECT * FROM bd_student_accounts WHERE id = :studentId LIMIT 1")
    fun observeStudentAccountById(studentId: String): Flow<StudentLocalAccountEntity?>

    @Query("SELECT * FROM bd_student_accounts WHERE id = :studentId LIMIT 1")
    suspend fun getStudentAccountById(studentId: String): StudentLocalAccountEntity?

    @Query("SELECT * FROM bd_student_accounts WHERE lower(username) = lower(:identifier) OR rollNumber = :identifier LIMIT 1")
    suspend fun findStudentAccountByIdentifier(identifier: String): StudentLocalAccountEntity?

    @Query("SELECT * FROM bd_student_accounts WHERE lower(username) = lower(:username) LIMIT 1")
    suspend fun findStudentByUsername(username: String): StudentLocalAccountEntity?

    @Query("SELECT * FROM bd_student_accounts WHERE academicSession = :session AND rollNumber = :roll LIMIT 1")
    suspend fun findStudentBySessionAndRoll(session: String, roll: String): StudentLocalAccountEntity?

    @Query("SELECT * FROM bd_student_accounts WHERE registrationNumber = :regNo LIMIT 1")
    suspend fun findStudentByRegistration(regNo: String): StudentLocalAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudentAccount(account: StudentLocalAccountEntity)

    @Query("SELECT * FROM bd_student_targets WHERE studentId = :studentId LIMIT 1")
    fun observeStudentTarget(studentId: String): Flow<StudentTargetEntity?>

    @Query("SELECT * FROM bd_student_targets WHERE studentId = :studentId LIMIT 1")
    suspend fun getStudentTargetSnapshot(studentId: String): StudentTargetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudentTarget(target: StudentTargetEntity)

    @Query("SELECT * FROM bd_student_topic_progress WHERE studentId = :studentId")
    fun observeTopicProgress(studentId: String): Flow<List<StudentTopicProgressEntity>>

    @Query("SELECT * FROM bd_student_topic_progress WHERE studentId = :studentId")
    suspend fun getTopicProgressSnapshot(studentId: String): List<StudentTopicProgressEntity>

    @Query("SELECT * FROM bd_student_topic_progress WHERE rowKey = :rowKey LIMIT 1")
    suspend fun getTopicProgressByRowKey(rowKey: String): StudentTopicProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTopicProgress(item: StudentTopicProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTopicProgressList(items: List<StudentTopicProgressEntity>)

    @Query("SELECT * FROM bd_student_chapter_notes WHERE studentId = :studentId")
    fun observeChapterNotes(studentId: String): Flow<List<StudentChapterNoteEntity>>

    @Query("SELECT * FROM bd_student_chapter_notes WHERE studentId = :studentId")
    suspend fun getChapterNotesSnapshot(studentId: String): List<StudentChapterNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChapterNote(item: StudentChapterNoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChapterNotes(items: List<StudentChapterNoteEntity>)

    @Query("SELECT * FROM bd_student_study_logs WHERE studentId = :studentId ORDER BY dateIso ASC")
    fun observeStudyLogs(studentId: String): Flow<List<StudentStudyLogEntity>>

    @Query("SELECT * FROM bd_student_study_logs WHERE studentId = :studentId ORDER BY dateIso ASC")
    suspend fun getStudyLogsSnapshot(studentId: String): List<StudentStudyLogEntity>

    @Query("SELECT * FROM bd_student_study_logs WHERE rowKey = :rowKey LIMIT 1")
    suspend fun getStudyLogByRowKey(rowKey: String): StudentStudyLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudyLog(item: StudentStudyLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudyLogs(items: List<StudentStudyLogEntity>)

    @Query("UPDATE bd_student_topic_progress SET pendingSync = 0 WHERE studentId = :studentId")
    suspend fun markTopicProgressSynced(studentId: String)

    @Query("UPDATE bd_student_chapter_notes SET pendingSync = 0 WHERE studentId = :studentId")
    suspend fun markChapterNotesSynced(studentId: String)

    @Query("UPDATE bd_student_targets SET pendingSync = 0 WHERE studentId = :studentId")
    suspend fun markTargetSynced(studentId: String)

    @Query("UPDATE bd_student_study_logs SET pendingSync = 0 WHERE studentId = :studentId")
    suspend fun markStudyLogsSynced(studentId: String)
}
