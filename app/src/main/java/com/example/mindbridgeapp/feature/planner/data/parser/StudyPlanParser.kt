package com.example.mindbridgeapp.feature.planner.data.parser

import com.example.mindbridgeapp.feature.planner.domain.model.GeneratedStudyPlan
import com.example.mindbridgeapp.feature.planner.domain.model.ProposedStudySession
import com.example.mindbridgeapp.feature.planner.domain.model.TaskPriority
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.util.UUID

sealed class StudyPlanParseResult {
    data class StructuredPlan(val plan: GeneratedStudyPlan) : StudyPlanParseResult()
    data class PlainText(val text: String) : StudyPlanParseResult()
    data class MalformedPlan(val error: String, val rawText: String) : StudyPlanParseResult()
}

/**
 * Parses backend AI responses into either a typed [GeneratedStudyPlan], plain conversational text,
 * or an explicit [StudyPlanParseResult.MalformedPlan] error. Handles raw JSON, Markdown-fenced JSON,
 * nested plan wrappers (`studyPlan`, `plan`, `data`), and nullable/flexible field names.
 */
object StudyPlanParser {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val fenceRegex = Regex("```(?:json)?\\s*([\\s\\S]*?)```", RegexOption.IGNORE_CASE)

    fun parse(rawContent: String): StudyPlanParseResult {
        val trimmed = rawContent.trim()
        if (trimmed.isEmpty()) return StudyPlanParseResult.PlainText("")

        val candidateJson = extractJsonCandidate(trimmed)
        if (candidateJson == null) {
            return if (looksLikeBrokenPlanIntent(trimmed)) {
                StudyPlanParseResult.MalformedPlan(
                    error = "Received an incomplete study plan payload from the server.",
                    rawText = trimmed
                )
            } else {
                StudyPlanParseResult.PlainText(trimmed)
            }
        }

        val rootElement = try {
            json.parseToJsonElement(candidateJson)
        } catch (e: Exception) {
            return if (looksLikeBrokenPlanIntent(candidateJson) || looksLikeBrokenPlanIntent(trimmed)) {
                StudyPlanParseResult.MalformedPlan(
                    error = "Study plan response could not be parsed: ${e.message ?: "invalid JSON"}",
                    rawText = trimmed
                )
            } else {
                StudyPlanParseResult.PlainText(trimmed)
            }
        }

        val rootObj = rootElement as? JsonObject ?: return StudyPlanParseResult.PlainText(trimmed)

        val discriminator = rootObj.stringOrNull("type") ?: rootObj.stringOrNull("kind")
        val planObj = unwrapPlanObject(rootObj)

        val hasPlanDiscriminator = discriminator.equals("STUDY_PLAN", ignoreCase = true) ||
            discriminator.equals("study_plan", ignoreCase = true)
        val hasPlanFields = planObj.containsKey("sessions") || planObj.containsKey("planId")

        if (!hasPlanDiscriminator && !hasPlanFields) {
            return StudyPlanParseResult.PlainText(trimmed)
        }

        val sessionsArray = planObj["sessions"] as? JsonArray
        if (sessionsArray == null || sessionsArray.isEmpty()) {
            return StudyPlanParseResult.MalformedPlan(
                error = "Study plan did not contain any scheduled sessions.",
                rawText = trimmed
            )
        }

        val parsedSessions = sessionsArray.mapIndexedNotNull { index, el ->
            val obj = el as? JsonObject ?: return@mapIndexedNotNull null
            parseSession(obj, index)
        }

        if (parsedSessions.isEmpty()) {
            return StudyPlanParseResult.MalformedPlan(
                error = "Study plan sessions were missing required fields (title, date, or time).",
                rawText = trimmed
            )
        }

        val planId = planObj.stringOrNull("planId")
            ?: planObj.stringOrNull("id")
            ?: UUID.randomUUID().toString()
        val title = planObj.stringOrNull("title") ?: "AI Study Plan"
        val summary = planObj.stringOrNull("summary")
            ?: planObj.stringOrNull("explanation")
            ?: "Personalized study schedule"
        val status = planObj.stringOrNull("status") ?: "DRAFT"

        return StudyPlanParseResult.StructuredPlan(
            GeneratedStudyPlan(
                planId = planId,
                title = title,
                summary = summary,
                status = status,
                sessions = parsedSessions,
                subject = planObj.stringOrNull("subject"),
                units = planObj.stringOrNull("units"),
                examDate = planObj.stringOrNull("examDate"),
                explanation = planObj.stringOrNull("explanation")
            )
        )
    }

    private fun extractJsonCandidate(trimmed: String): String? {
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            return trimmed
        }
        val fenceMatch = fenceRegex.find(trimmed)
        if (fenceMatch != null) {
            val inner = fenceMatch.groupValues[1].trim()
            if (inner.startsWith("{")) return inner
        }
        val firstBrace = trimmed.indexOf('{')
        val lastBrace = trimmed.lastIndexOf('}')
        if (firstBrace >= 0 && lastBrace > firstBrace) {
            val slice = trimmed.substring(firstBrace, lastBrace + 1).trim()
            if (slice.contains("\"sessions\"") || slice.contains("\"planId\"") || slice.contains("\"STUDY_PLAN\"")) {
                return slice
            }
        }
        return null
    }

    private fun unwrapPlanObject(root: JsonObject): JsonObject {
        val nested = (root["studyPlan"] ?: root["plan"] ?: root["data"]) as? JsonObject
        return nested ?: root
    }

    private fun parseSession(obj: JsonObject, index: Int): ProposedStudySession? {
        val title = obj.stringOrNull("title") ?: return null
        val date = obj.stringOrNull("date") ?: obj.stringOrNull("scheduledDate") ?: return null
        val startTime = obj.stringOrNull("startTime") ?: "09:00"
        val duration = obj.intOrNull("durationMinutes")
            ?: obj.intOrNull("duration")
            ?: 45
        val endTime = obj.stringOrNull("endTime") ?: computeEndTime(startTime, duration)
        val priorityStr = obj.stringOrNull("priority")
        val priority = TaskPriority.fromName(priorityStr?.uppercase())

        return ProposedStudySession(
            temporaryId = obj.stringOrNull("temporaryId") ?: obj.stringOrNull("id") ?: "session_$index",
            subjectId = obj.stringOrNull("subjectId") ?: obj.stringOrNull("subject") ?: "",
            title = title,
            description = obj.stringOrNull("description") ?: obj.stringOrNull("focusTopic").orEmpty(),
            date = date,
            startTime = startTime,
            endTime = endTime,
            durationMinutes = duration.coerceAtLeast(5),
            sessionType = obj.stringOrNull("sessionType") ?: "FOCUS",
            priority = priority
        )
    }

    private fun computeEndTime(startTime: String, durationMinutes: Int): String {
        val parts = startTime.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: return startTime
        val min = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val total = (hour * 60 + min + durationMinutes) % (24 * 60)
        return "%02d:%02d".format(total / 60, total % 60)
    }

    private fun looksLikeBrokenPlanIntent(text: String): Boolean {
        return text.contains("\"STUDY_PLAN\"") ||
            (text.contains("\"planId\"") && text.contains("\"sessions\""))
    }

    private fun JsonObject.stringOrNull(key: String): String? {
        val primitive = this[key] as? JsonPrimitive ?: return null
        return primitive.contentOrNull?.takeIf { it.isNotBlank() && it != "null" }
    }

    private fun JsonObject.intOrNull(key: String): Int? {
        return (this[key] as? JsonPrimitive)?.intOrNull
    }
}
