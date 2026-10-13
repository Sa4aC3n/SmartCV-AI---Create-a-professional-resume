package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CandidateProfileEntity::class,
        ExperienceEntity::class,
        EducationEntity::class,
        SkillEntity::class,
        ProjectEntity::class,
        CertificationEntity::class,
        CourseEntity::class,
        LanguageProficiencyEntity::class,
        ActivityAwardEntity::class,
        ScoreHistoryEntity::class,
        JobApplicationEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun jobApplicationDao(): JobApplicationDao
    abstract fun scoreHistoryDao(): ScoreHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smart_cv_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
