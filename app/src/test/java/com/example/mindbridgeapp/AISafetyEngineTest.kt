package com.example.mindbridgeapp

import com.example.mindbridgeapp.feature.chatbot.data.remote.MockAIGateway
import com.example.mindbridgeapp.feature.chatbot.domain.safety.AISafetyEngine
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AISafetyEngineTest {

    @Test
    fun isCrisisMessage_detectsCrisisKeywords() {
        assertTrue(AISafetyEngine.isCrisisMessage("I am feeling hopeless and want to end my life."))
        assertTrue(AISafetyEngine.isCrisisMessage("I want to hurt myself"))
        assertTrue(AISafetyEngine.isCrisisMessage("Thinking about suicide lately"))
    }

    @Test
    fun isCrisisMessage_ignoresStandardStudyStress() {
        assertFalse(AISafetyEngine.isCrisisMessage("I have three exams this week and feel stressed."))
        assertFalse(AISafetyEngine.isCrisisMessage("Can you help me organize my study schedule?"))
    }

    @Test
    fun mockAIGateway_crisisInput_returnsSafetyHelplines() {
        val response = MockAIGateway.generateResponse("I want to hurt myself.")
        assertTrue(response.contains("988"))
        assertTrue(response.contains("Crisis Lifeline"))
    }

    @Test
    fun mockAIGateway_examStressInput_returnsSupportiveStudyAdvice() {
        val response = MockAIGateway.generateResponse("I am feeling stressed about exams.")
        assertTrue(response.contains("25-minute study block") || response.contains("Exam pressure"))
    }
}
