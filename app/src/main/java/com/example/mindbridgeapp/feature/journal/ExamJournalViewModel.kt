package com.example.mindbridgeapp.feature.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.core.sync.RemoteJournalDto
import com.example.mindbridgeapp.core.sync.SyncRepository
import com.example.mindbridgeapp.data.local.dao.JournalDao
import com.example.mindbridgeapp.data.local.entity.JournalEntryEntity
import com.example.mindbridgeapp.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.example.mindbridgeapp.feature.mood.domain.model.MoodType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ExamJournalViewModel @Inject constructor(
    private val observeAuthSessionUseCase: ObserveAuthSessionUseCase,
    private val journalDao: JournalDao,
    private val syncRepository: SyncRepository,
    private val json: Json
) : ViewModel() {

    val entries: StateFlow<List<ExamJournalEntryUi>> = observeAuthSessionUseCase()
        .flatMapLatest { session ->
            val userId = session.userId.orEmpty()
            if (userId.isEmpty()) {
                flowOf(emptyList())
            } else {
                journalDao.getEntriesForUser(userId).map { list ->
                    list.map { entity ->
                        ExamJournalEntryUi(
                            id = entity.id,
                            date = entity.date,
                            prompt = entity.prompt,
                            content = entity.content,
                            mood = entity.mood?.let { name -> MoodType.entries.find { it.name == name } }
                        )
                    }
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun saveEntry(
        existingId: String?,
        prompt: String,
        content: String,
        mood: MoodType?
    ) {
        viewModelScope.launch {
            val userId = observeAuthSessionUseCase().first().userId.orEmpty()
            if (userId.isBlank()) return@launch

            val now = System.currentTimeMillis()
            val id = existingId ?: UUID.randomUUID().toString()
            val isUpdate = existingId != null
            val existing = if (isUpdate) withContext(Dispatchers.IO) { journalDao.getById(id, userId) } else null

            val entity = JournalEntryEntity(
                id = id,
                userId = userId,
                date = existing?.date ?: DateUtils.getTodayLocalDate(),
                prompt = prompt,
                content = content,
                mood = mood?.name,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
                isDeleted = false
            )

            withContext(Dispatchers.IO) {
                journalDao.upsert(entity)
            }

            val dto = RemoteJournalDto(
                id = entity.id,
                date = entity.date,
                prompt = entity.prompt,
                content = entity.content,
                mood = entity.mood,
                createdAt = entity.createdAt,
                updatedAt = entity.updatedAt,
                isDeleted = false
            )
            syncRepository.enqueueChange(
                userId = userId,
                entityType = "JOURNAL",
                entityId = entity.id,
                operation = if (isUpdate) "UPDATE" else "CREATE",
                payloadJson = json.encodeToString(dto),
                clientUpdatedAt = now
            )
        }
    }

    fun deleteEntry(entryId: String) {
        viewModelScope.launch {
            val userId = observeAuthSessionUseCase().first().userId.orEmpty()
            if (userId.isBlank()) return@launch
            val now = System.currentTimeMillis()

            val existing = withContext(Dispatchers.IO) {
                val item = journalDao.getById(entryId, userId)
                journalDao.softDelete(entryId, userId, now)
                item
            }

            if (existing != null) {
                val dto = RemoteJournalDto(
                    id = existing.id,
                    date = existing.date,
                    prompt = existing.prompt,
                    content = existing.content,
                    mood = existing.mood,
                    createdAt = existing.createdAt,
                    updatedAt = now,
                    isDeleted = true
                )
                syncRepository.enqueueChange(
                    userId = userId,
                    entityType = "JOURNAL",
                    entityId = existing.id,
                    operation = "DELETE",
                    payloadJson = json.encodeToString(dto),
                    clientUpdatedAt = now
                )
            }
        }
    }
}
