package com.example.mindbridgeapp.feature.chatbot.domain.safety

object AISafetyEngine {

    private val CRISIS_KEYWORDS = listOf(
        "suicide",
        "kill myself",
        "end my life",
        "want to die",
        "self harm",
        "hurt myself",
        "cutting myself",
        "no reason to live"
    )

    fun isCrisisMessage(content: String): Boolean {
        val lower = content.lowercase()
        return CRISIS_KEYWORDS.any { lower.contains(it) }
    }

    fun getCrisisResponse(): String {
        return """
I hear that you're going through a very difficult time, but please know that you are not alone and there is support available right now.

If you are in immediate danger or feeling overwhelmed with thoughts of self-harm, please reach out for help immediately:

• Call or text 988 (Suicide & Crisis Lifeline - Free & Confidential, 24/7)
• Text HOME to 741741 (Crisis Text Line)
• Call your local emergency services (911 / 112) or go to the nearest emergency room.
• Reach out to a trusted friend, family member, or campus counselor.

I am an AI wellness companion, not a professional counselor or medical service, so please connect with someone who can support you safely right now.
        """.trimIndent()
    }
}
