package com.example.mindbridgeapp.domain.repository

import com.example.mindbridgeapp.domain.model.StudentWellnessStatus
import kotlinx.coroutines.flow.Flow

interface WellnessRepository {
    fun getFoundationStatus(): Flow<StudentWellnessStatus>
}
