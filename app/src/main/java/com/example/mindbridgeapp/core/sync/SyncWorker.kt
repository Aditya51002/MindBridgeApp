package com.example.mindbridgeapp.core.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.mindbridgeapp.feature.auth.domain.repository.AuthRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first

@EntryPoint
@InstallIn(SingletonComponent::class)
interface SyncWorkerEntryPoint {
    fun syncRepository(): SyncRepository
    fun authRepository(): AuthRepository
}

class SyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val entryPoint = EntryPointAccessors.fromApplication(
            applicationContext,
            SyncWorkerEntryPoint::class.java
        )
        val session = entryPoint.authRepository().observeSession().first()
        val userId = session.userId.orEmpty()
        if (userId.isBlank() || !session.isLoggedIn) {
            return Result.success()
        }

        val ok = entryPoint.syncRepository().syncNow(userId)
        return if (ok) Result.success() else Result.retry()
    }
}
