package com.example.mindbridgeapp.domain.di

import com.example.mindbridgeapp.data.repository.WellnessRepositoryImpl
import com.example.mindbridgeapp.domain.repository.WellnessRepository
import com.example.mindbridgeapp.feature.assessment.data.repository.AssessmentRepositoryImpl
import com.example.mindbridgeapp.feature.assessment.domain.repository.AssessmentRepository
import com.example.mindbridgeapp.feature.auth.data.repository.AuthRepositoryImpl
import com.example.mindbridgeapp.feature.auth.domain.repository.AuthRepository
import com.example.mindbridgeapp.feature.chatbot.data.repository.ChatRepositoryImpl
import com.example.mindbridgeapp.feature.chatbot.domain.repository.ChatRepository
import com.example.mindbridgeapp.feature.mood.data.repository.MoodRepositoryImpl
import com.example.mindbridgeapp.feature.mood.domain.repository.MoodRepository
import com.example.mindbridgeapp.feature.learningprofile.data.repository.LearningProfileRepositoryImpl
import com.example.mindbridgeapp.feature.learningprofile.domain.repository.LearningProfileRepository
import com.example.mindbridgeapp.feature.planner.data.repository.PlannerRepositoryImpl
import com.example.mindbridgeapp.feature.planner.data.repository.StudyPlanRepositoryImpl
import com.example.mindbridgeapp.feature.planner.data.repository.TimerPreferencesRepositoryImpl
import com.example.mindbridgeapp.feature.planner.domain.repository.PlannerRepository
import com.example.mindbridgeapp.feature.planner.domain.repository.StudyPlanRepository
import com.example.mindbridgeapp.feature.planner.domain.repository.TimerPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DomainModule {

    @Binds
    @Singleton
    abstract fun bindWellnessRepository(
        impl: WellnessRepositoryImpl
    ): WellnessRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindMoodRepository(
        impl: MoodRepositoryImpl
    ): MoodRepository

    @Binds
    @Singleton
    abstract fun bindAssessmentRepository(
        impl: AssessmentRepositoryImpl
    ): AssessmentRepository

    @Binds
    @Singleton
    abstract fun bindLearningProfileRepository(
        impl: LearningProfileRepositoryImpl
    ): LearningProfileRepository

    @Binds
    @Singleton
    abstract fun bindPlannerRepository(
        impl: PlannerRepositoryImpl
    ): PlannerRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(
        impl: ChatRepositoryImpl
    ): ChatRepository

    @Binds
    @Singleton
    abstract fun bindStudyPlanRepository(
        impl: StudyPlanRepositoryImpl
    ): StudyPlanRepository

    @Binds
    @Singleton
    abstract fun bindTimerPreferencesRepository(
        impl: TimerPreferencesRepositoryImpl
    ): TimerPreferencesRepository
}
