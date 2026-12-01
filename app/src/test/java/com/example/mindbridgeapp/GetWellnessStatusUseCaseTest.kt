package com.example.mindbridgeapp

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.data.repository.WellnessRepositoryImpl
import com.example.mindbridgeapp.domain.usecase.GetWellnessStatusUseCase
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetWellnessStatusUseCaseTest {

    @Test
    fun getWellnessStatus_emitsLoadingThenSuccess() = runTest {
        val repository = WellnessRepositoryImpl()
        val useCase = GetWellnessStatusUseCase(repository)

        val emissions = useCase().toList()

        assertEquals(2, emissions.size)
        assertTrue(emissions[0] is Result.Loading)
        assertTrue(emissions[1] is Result.Success)

        val successData = (emissions[1] as Result.Success).data
        assertEquals("CalmWeek", successData.appName)
    }
}
