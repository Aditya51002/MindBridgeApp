package com.example.mindbridgeapp

import com.example.mindbridgeapp.feature.chatbot.data.remote.GeneratePlanRequest
import com.example.mindbridgeapp.feature.chatbot.data.remote.MockAIGateway
import com.example.mindbridgeapp.feature.chatbot.data.remote.MockStudyPlanGenerator
import com.example.mindbridgeapp.feature.planner.domain.model.GeneratedStudyPlan
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyPlanTest {

    private val jsonParser = Json { ignoreUnknownKeys = true }

    @Test
    fun mockStudyPlanGenerator_createsValidStructuredPlan() {
        val request = GeneratePlanRequest(
            studentRequirements = "I have Java on Nov 27 and DBMS on Nov 29.",
            existingSubjects = emptyList(),
            availabilityContext = "5 hours daily"
        )

        val response = MockStudyPlanGenerator.generateMockPlan(request)

        assertNotNull(response.planId)
        assertEquals("DRAFT", response.status)
        assertTrue(response.sessions.isNotEmpty())
    }

    @Test
    fun mockAIGateway_timetableQuery_returnsParsableJsonString() {
        val query = "Can you generate a study timetable for my upcoming DBMS exam?"
        val aiResponse = MockAIGateway.generateResponse(query)

        assertTrue(aiResponse.startsWith("{") && aiResponse.contains("planId"))

        val parsedPlan = jsonParser.decodeFromString<GeneratedStudyPlan>(aiResponse)
        assertNotNull(parsedPlan.planId)
        assertEquals("DRAFT", parsedPlan.status)
        assertTrue(parsedPlan.sessions.isNotEmpty())
    }
}
