package com.example.mindbridgeapp.feature.planner.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.mindbridgeapp.feature.planner.domain.model.SessionType
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class StudyTimerBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            TimerReceiverEntryPoint::class.java
        )

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val storage = entryPoint.timerAlarmStorage()
                val state = storage.getState() ?: return@launch
                if (!state.isPaused) {
                    val remaining = state.endWallClockMillis - System.currentTimeMillis()
                    if (remaining > 1_000L) {
                        entryPoint.alarmScheduler().scheduleForSession(
                            sessionId = state.sessionId,
                            title = state.title,
                            sessionType = SessionType.fromName(state.sessionType),
                            remainingMillis = remaining,
                            durationMinutes = state.durationMinutes
                        )
                    } else {
                        storage.clear()
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
