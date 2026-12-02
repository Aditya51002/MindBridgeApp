package com.example.mindbridgeapp

import com.example.mindbridgeapp.feature.planner.data.parser.StudyPlanParseResult
import com.example.mindbridgeapp.feature.planner.data.parser.StudyPlanParser
import com.example.mindbridgeapp.feature.planner.domain.model.TaskPriority
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyPlanParserTest {

    @Test
    fun parse_markdownFencedJson_extractsStructuredPlan() {
        val response = """
            Here is your personalized exam study schedule:
            ```json
            {
              "planId": "plan_99",
              "title": "DBMS Final Prep",
              "subject": "DBMS",
              "units": "Unit 1 - Unit 3",
              "examDate": "2026-12-18",
              "summary": "Balanced revision with breaks.",
              "sessions": [
                {
                  "title": "Normalization Practice",
                  "date": "2026-12-10",
                  "startTime": "18:00",
                  "durationMinutes": 50,
                  "priority": "high"
                }
              ]
            }
            ```
        """.trimIndent()

        val result = StudyPlanParser.parse(response)
        assertTrue(result is StudyPlanParseResult.StructuredPlan)
        val plan = (result as StudyPlanParseResult.StructuredPlan).plan
        assertEquals("plan_99", plan.planId)
        assertEquals("DBMS", plan.subject)
        assertEquals("2026-12-18", plan.examDate)
        assertEquals(1, plan.sessions.size)
        assertEquals(TaskPriority.HIGH, plan.sessions.first().priority)
        assertEquals("18:50", plan.sessions.first().endTime)
    }

    @Test
    fun parse_nestedPlanWrapper_extractsStructuredPlan() {
        val response = """
            {
              "type": "STUDY_PLAN",
              "studyPlan": {
                "id": "plan_nested_1",
                "title": "Algorithms Sprint",
                "sessions": [
                  {
                    "title": "Dynamic Programming",
                    "scheduledDate": "2026-12-12",
                    "startTime": "09:00",
                    "duration": 60,
                    "sessionType": "FOCUS",
                    "priority": "MEDIUM"
                  }
                ]
              }
            }
        """.trimIndent()

        val result = StudyPlanParser.parse(response)
        assertTrue(result is StudyPlanParseResult.StructuredPlan)
        val plan = (result as StudyPlanParseResult.StructuredPlan).plan
        assertEquals("plan_nested_1", plan.planId)
        assertEquals("2026-12-12", plan.sessions.first().date)
        assertEquals("10:00", plan.sessions.first().endTime)
    }

    @Test
    fun parse_plainText_returnsPlainTextResult() {
        val result = StudyPlanParser.parse("Take a 5-minute breathing break and start with one small topic.")
        assertTrue(result is StudyPlanParseResult.PlainText)
    }

    @Test
    fun parse_malformedStudyPlanJson_returnsMalformedErrorInsteadOfPlainText() {
        val broken = """
            {
              "type": "STUDY_PLAN",
              "planId": "broken_1",
              "sessions": []
            }
        """.trimIndent()

        val result = StudyPlanParser.parse(broken)
        assertTrue(result is StudyPlanParseResult.MalformedPlan)
    }
}
