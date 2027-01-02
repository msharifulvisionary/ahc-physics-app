package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ClassRoutineEntity::class,
        NoticeEntity::class,
        ExamInfoEntity::class,
        ExamGroupEntity::class,
        ExamSubjectEntity::class,
        ExamGalleryEntity::class,
        NewsArticleEntity::class,
        StudyNoteEntity::class,
        SyllabusSubjectEntity::class,
        BookImageEntity::class,
        SubjectEntity::class,
        StudyResourceEntity::class,
        SyncMetadataEntity::class,
        ScrollingUpdateEntity::class,
        HeroSlideEntity::class,
        AcademicHolidayEntity::class,
        TeacherEntity::class,
        StaffEntity::class,
        GoogleHolidayEntity::class,
        QuestionSessionEntity::class,
        QuestionPaperEntity::class,
        QuestionPaperSubjectEntity::class,
        QuestionExcludedSubjectEntity::class,
        CampusLocationEntity::class,
        LeadershipProfileEntity::class,
        PhysicsQuoteEntity::class,
        BloodDonorEntity::class,
        BloodBannerSlideEntity::class,
        BloodCampaignEntity::class,
        BloodDonationEntity::class,
        StudentLocalAccountEntity::class,
        StudentTargetEntity::class,
        StudentTopicProgressEntity::class,
        StudentChapterNoteEntity::class,
        StudentStudyLogEntity::class
    ],
    version = 12,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun academicDao(): AcademicDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ahc_physics_cache.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
