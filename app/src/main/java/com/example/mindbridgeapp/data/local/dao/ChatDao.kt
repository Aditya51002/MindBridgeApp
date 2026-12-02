package com.example.mindbridgeapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.mindbridgeapp.data.local.entity.ChatMessageEntity
import com.example.mindbridgeapp.data.local.entity.ConversationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {

    // Conversation operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertConversation(conversation: ConversationEntity)

    @Update
    fun updateConversation(conversation: ConversationEntity)

    @Query("DELETE FROM chat_conversations WHERE id = :conversationId AND userId = :userId")
    fun deleteConversation(conversationId: String, userId: String)

    @Query("SELECT * FROM chat_conversations WHERE userId = :userId ORDER BY updatedAt DESC")
    fun getConversationsForUser(userId: String): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM chat_conversations WHERE userId = :userId AND conversationType = :conversationType ORDER BY updatedAt DESC")
    fun getConversationsForUserByType(userId: String, conversationType: String): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM chat_conversations WHERE id = :conversationId AND userId = :userId LIMIT 1")
    fun getConversationById(conversationId: String, userId: String): Flow<ConversationEntity?>

    // Message operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertMessage(message: ChatMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertMessages(messages: List<ChatMessageEntity>)

    @Query("SELECT * FROM chat_messages WHERE conversationId = :conversationId ORDER BY createdAt ASC")
    fun getMessagesForConversation(conversationId: String): Flow<List<ChatMessageEntity>>

    @Query("DELETE FROM chat_messages WHERE conversationId = :conversationId")
    fun deleteMessagesForConversation(conversationId: String)

    @Query("UPDATE chat_messages SET conversationId = :newConversationId WHERE conversationId = :oldConversationId")
    fun reassignMessagesConversationId(oldConversationId: String, newConversationId: String)
}
