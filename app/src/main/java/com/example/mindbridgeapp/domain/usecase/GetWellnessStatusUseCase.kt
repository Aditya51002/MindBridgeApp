package com.example.mindbridgeapp.domain.usecase

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.core.common.asResult
import com.example.mindbridgeapp.domain.model.StudentWellnessStatus
import com.example.mindbridgeapp.domain.repository.WellnessRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetWellnessStatusUseCase @Inject constructor(
    private val wellnessRepository: WellnessRepository
) {
    operator fun invoke(): Flow<Result<StudentWellnessStatus>> {
        return wellnessRepository.getFoundationStatus().asResult()
    }
}
