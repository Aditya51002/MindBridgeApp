package com.example.mindbridgeapp.feature.planner.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.mindbridgeapp.feature.notifications.NotificationHistoryStore
import com.example.mindbridgeapp.feature.planner.domain.model.SessionType
import com.example.mindbridgeapp.feature.planner.domain.repository.PlannerRepository
import com.example.mindbridgeapp.feature.planner.domain.repository.TimerPreferencesRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@EntryPoint
@InstallIn(SingletonComponent::class)
interface TimerReceiverEntryPoint {
    fun timerAlarmStorage(): TimerAlarmStorage
    fun timerPreferencesRepository(): TimerPreferencesRepository
    fun notificationHistoryStore(): NotificationHistoryStore
    fun alarmScheduler(): StudyTimerAlarmScheduler
    fun plannerRepository(): PlannerRepository
}

class StudyTimerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val sessionId = intent.getStringExtra(StudyTimerAlarmScheduler.EXTRA_SESSION_ID) ?: return
        val userId = intent.getStringExtra(StudyTimerAlarmScheduler.EXTRA_USER_ID).orEmpty()
        val title = intent.getStringExtra(StudyTimerAlarmScheduler.EXTRA_TITLE) ?: "Study Session"
        val sessionTypeStr = intent.getStringExtra(StudyTimerAlarmScheduler.EXTRA_SESSION_TYPE) ?: SessionType.FOCUS.name
        val sessionType = SessionType.fromName(sessionTypeStr)

        val pendingResult = goAsync()
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            TimerReceiverEntryPoint::class.java
        )

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val alarmStorage = entryPoint.timerAlarmStorage()
                val shouldNotify = alarmStorage.tryMarkSessionNotified(sessionId)
                alarmStorage.clear()

                // Ensure Room session state is marked COMPLETED even if the app UI is not in the foreground
                if (userId.isNotBlank()) {
                    entryPoint.plannerRepository().finishSession(userId, sessionId)
                }

                if (!shouldNotify) return@launch

                val prefs = entryPoint.timerPreferencesRepository().getPreferences().first()
                val isBreak = sessionType == SessionType.SHORT_BREAK || sessionType == SessionType.LONG_BREAK
                val notifTitle = if (isBreak) "Break time is over!" else "Study session completed!"
                val notifBody = if (isBreak) {
                    "Hope you feel refreshed. Ready to get back to studying?"
                } else {
                    "Great work! Your study block is complete. Time to take a short break."
                }

                entryPoint.notificationHistoryStore().addNotification(
                    id = "timer_$sessionId",
                    title = notifTitle,
                    message = notifBody,
                    type = if (isBreak) "BREAK_COMPLETE" else "STUDY_COMPLETE"
                )

                StudyNotificationHelper.showTimerCompletionNotification(
                    context = context.applicationContext,
                    sessionId = sessionId,
                    sessionTitle = title,
                    sessionType = sessionType,
                    soundEnabled = prefs.completionSoundEnabled,
                    vibrationEnabled = prefs.completionVibrationEnabled
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
