package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
    version = 13,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun academicDao(): AcademicDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE bd_student_accounts ADD COLUMN avatarUrl TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ahc_physics_cache.db"
                ).addMigrations(MIGRATION_12_13)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
