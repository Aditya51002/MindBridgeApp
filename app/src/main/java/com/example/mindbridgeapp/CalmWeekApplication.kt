package com.example.mindbridgeapp

import android.app.Application
import com.example.mindbridgeapp.core.sync.ConnectivityMonitor
import com.example.mindbridgeapp.core.sync.SyncScheduler
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class CalmWeekApplication : Application() {

    @Inject lateinit var syncScheduler: SyncScheduler
    @Inject lateinit var connectivityMonitor: ConnectivityMonitor

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        syncScheduler.schedulePeriodicSync()
        syncScheduler.scheduleImmediateSync()

        appScope.launch {
            connectivityMonitor.isOnline
                .filter { it }
                .collect {
                    syncScheduler.scheduleImmediateSync()
                }
        }
    }
}
