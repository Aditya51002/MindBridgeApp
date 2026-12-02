package com.example.mindbridgeapp

import com.example.mindbridgeapp.feature.planner.domain.model.GeneratedStudyPlan
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyPlanTest {

    private val jsonParser = Json { ignoreUnknownKeys = true }

    @Test
    fun generatedStudyPlan_decodesApiJsonPayload() {
        val apiJson = """
            {
              "planId": "plan_123",
              "title": "DBMS & Java Exam Prep",
              "summary": "Balanced 2-day revision plan",
              "status": "DRAFT",
              "sessions": [
                {
                  "temporaryId": "tmp_1",
                  "subjectId": "sub_dbms",
                  "title": "DBMS Normalization Review",
                  "description": "Practice BCNF and 3NF problems",
                  "date": "2026-12-03",
                  "startTime": "09:00",
                  "endTime": "10:00",
                  "durationMinutes": 60,
                  "sessionType": "FOCUS",
                  "priority": "HIGH"
                }
              ]
            }
        """.trimIndent()

        val parsedPlan = jsonParser.decodeFromString<GeneratedStudyPlan>(apiJson)
        assertNotNull(parsedPlan.planId)
        assertEquals("DRAFT", parsedPlan.status)
        assertTrue(parsedPlan.sessions.isNotEmpty())
        assertEquals("DBMS Normalization Review", parsedPlan.sessions.first().title)
    }
}
