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
}
