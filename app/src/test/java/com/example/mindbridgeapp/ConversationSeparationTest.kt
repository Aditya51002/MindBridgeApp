package com.example.mindbridgeapp

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.data.local.entity.ConversationEntity
import com.example.mindbridgeapp.feature.chatbot.data.mapper.toDomain
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatContextPreferences
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatMessage
import com.example.mindbridgeapp.feature.chatbot.domain.model.Conversation
import com.example.mindbridgeapp.feature.chatbot.domain.model.ConversationType
import com.example.mindbridgeapp.feature.chatbot.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversationSeparationTest {

    @Test
    fun conversationEntity_mapsConversationTypeCorrectly() {
        val legacyEntity = ConversationEntity("c1", "u1", "Legacy", 1L, 1L)
        val studyEntity = ConversationEntity("c2", "u1", "Study", 2L, 2L, ConversationType.STUDY_PLANNER.value)

        assertEquals(ConversationType.WELLNESS, legacyEntity.toDomain().conversationType)
        assertEquals(ConversationType.STUDY_PLANNER, studyEntity.toDomain().conversationType)
    }

    @Test
    fun fakeChatRepository_isolatesWellnessAndStudyPlannerHistories() = runTest {
        val repo = InMemoryTypedChatRepository()
        repo.createConversation("u1", "Anxiety Support", ConversationType.WELLNESS)
        repo.createConversation("u1", "DBMS Exam Plan", ConversationType.STUDY_PLANNER)

        val wellness = repo.getConversations("u1", ConversationType.WELLNESS).first()
        val planner = repo.getConversations("u1", ConversationType.STUDY_PLANNER).first()

        assertEquals(1, wellness.size)
        assertEquals("Anxiety Support", wellness.first().title)
        assertEquals(1, planner.size)
        assertEquals("DBMS Exam Plan", planner.first().title)
        assertTrue(wellness.none { it.conversationType == ConversationType.STUDY_PLANNER })
        assertTrue(planner.none { it.conversationType == ConversationType.WELLNESS })
    }
}

private class InMemoryTypedChatRepository : ChatRepository {
    private val conversations = MutableStateFlow<List<Conversation>>(emptyList())

    override fun getConversations(userId: String, conversationType: ConversationType): Flow<List<Conversation>> {
        return conversations.map { list ->
            list.filter { it.userId == userId && it.conversationType == conversationType }
        }
    }

    override fun getMessages(userId: String, conversationId: String): Flow<List<ChatMessage>> {
        return MutableStateFlow(emptyList())
    }

    override suspend fun createConversation(
        userId: String,
        initialTitle: String?,
        conversationType: ConversationType
    ): Result<Conversation> {
        val conv = Conversation(
            id = "conv_${conversations.value.size + 1}",
            userId = userId,
            title = initialTitle ?: "Chat",
            createdAt = 1L,
            updatedAt = 1L,
            conversationType = conversationType
        )
        conversations.value = conversations.value + conv
        return Result.Success(conv)
    }

    override suspend fun sendMessage(
        userId: String,
        conversationId: String,
        content: String,
        contextPreferences: ChatContextPreferences
    ): Result<ChatMessage> {
        return Result.Error(message = "Not used in separation test")
    }

    override suspend fun deleteConversation(userId: String, conversationId: String): Result<Unit> {
        conversations.value = conversations.value.filterNot { it.id == conversationId && it.userId == userId }
        return Result.Success(Unit)
    }
}
