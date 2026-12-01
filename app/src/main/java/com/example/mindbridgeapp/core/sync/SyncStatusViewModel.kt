package com.example.mindbridgeapp.core.sync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindbridgeapp.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SyncStatusViewModel @Inject constructor(
    private val observeAuthSessionUseCase: ObserveAuthSessionUseCase,
    private val syncRepository: SyncRepository
) : ViewModel() {

    val syncSummary: StateFlow<SyncSummary> = observeAuthSessionUseCase()
        .flatMapLatest { session ->
            val userId = session.userId.orEmpty()
            if (userId.isEmpty()) flowOf(SyncSummary())
            else syncRepository.observeSyncSummary(userId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SyncSummary())

    fun syncNow() {
        viewModelScope.launch {
            val userId = observeAuthSessionUseCase().first().userId.orEmpty()
            if (userId.isNotBlank()) {
                syncRepository.syncNow(userId)
            }
        }
    }
}
