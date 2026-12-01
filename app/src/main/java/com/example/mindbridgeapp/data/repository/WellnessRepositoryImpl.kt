package com.example.mindbridgeapp.data.repository

import com.example.mindbridgeapp.domain.model.StudentWellnessStatus
import com.example.mindbridgeapp.domain.repository.WellnessRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class WellnessRepositoryImpl @Inject constructor() : WellnessRepository {
    override fun getFoundationStatus(): Flow<StudentWellnessStatus> = flow {
        emit(StudentWellnessStatus())
    }
}
