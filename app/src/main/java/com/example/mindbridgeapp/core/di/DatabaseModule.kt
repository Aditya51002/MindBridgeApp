package com.example.mindbridgeapp.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.example.mindbridgeapp.data.local.dao.AssessmentDao
import com.example.mindbridgeapp.data.local.dao.ChatDao
import com.example.mindbridgeapp.data.local.dao.JournalDao
import com.example.mindbridgeapp.data.local.dao.MoodDao
import com.example.mindbridgeapp.data.local.dao.PendingSyncDao
import com.example.mindbridgeapp.data.local.dao.PlannerDao
import com.example.mindbridgeapp.data.local.dao.RecommendationDao
import com.example.mindbridgeapp.data.local.dao.StudyPlanDao
import com.example.mindbridgeapp.data.local.database.CalmWeekDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "calmweek_preferences")

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDataStorePreferences(
        @ApplicationContext context: Context
    ): DataStore<Preferences> {
        return context.dataStore
    }

    @Provides
    @Singleton
    fun provideCalmWeekDatabase(
        @ApplicationContext context: Context
    ): CalmWeekDatabase {
        return Room.databaseBuilder(
            context,
            CalmWeekDatabase::class.java,
            "calmweek_db"
        )
            .addMigrations(
                CalmWeekDatabase.MIGRATION_1_2,
                CalmWeekDatabase.MIGRATION_2_3,
                CalmWeekDatabase.MIGRATION_3_4,
                CalmWeekDatabase.MIGRATION_4_5,
                CalmWeekDatabase.MIGRATION_5_6,
                CalmWeekDatabase.MIGRATION_6_7,
                CalmWeekDatabase.MIGRATION_7_8
            )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideMoodDao(
        database: CalmWeekDatabase
    ): MoodDao {
        return database.moodDao()
    }

    @Provides
    @Singleton
    fun provideAssessmentDao(
        database: CalmWeekDatabase
    ): AssessmentDao {
        return database.assessmentDao()
    }

    @Provides
    @Singleton
    fun providePlannerDao(
        database: CalmWeekDatabase
    ): PlannerDao {
        return database.plannerDao()
    }

    @Provides
    @Singleton
    fun provideChatDao(
        database: CalmWeekDatabase
    ): ChatDao {
        return database.chatDao()
    }

    @Provides
    @Singleton
    fun provideRecommendationDao(
        database: CalmWeekDatabase
    ): RecommendationDao {
        return database.recommendationDao()
    }

    @Provides
    @Singleton
    fun provideStudyPlanDao(
        database: CalmWeekDatabase
    ): StudyPlanDao {
        return database.studyPlanDao()
    }

    @Provides
    @Singleton
    fun provideJournalDao(
        database: CalmWeekDatabase
    ): JournalDao {
        return database.journalDao()
    }

    @Provides
    @Singleton
    fun providePendingSyncDao(
        database: CalmWeekDatabase
    ): PendingSyncDao {
        return database.pendingSyncDao()
    }
}
