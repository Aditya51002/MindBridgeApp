package com.example.mindbridgeapp.feature.planner.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import com.example.mindbridgeapp.feature.planner.domain.model.SessionType
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

enum class AlarmSchedulePrecision {
    EXACT,
    INEXACT_FALLBACK
}

@Singleton
class StudyTimerAlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val alarmStorage: TimerAlarmStorage
) {
    companion object {
        const val ACTION_TIMER_EXPIRED = "com.example.mindbridgeapp.ACTION_STUDY_TIMER_EXPIRED"
        const val EXTRA_SESSION_ID = "extra_session_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_SESSION_TYPE = "extra_session_type"
        const val EXTRA_USER_ID = "extra_user_id"
    }

    fun canScheduleExactAlarms(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarmManager.canScheduleExactAlarms()
    }

    private fun requestCodeForSession(sessionId: String): Int = sessionId.hashCode()

    private fun buildPendingIntent(
        sessionId: String,
        userId: String,
        title: String,
        sessionType: SessionType
    ): PendingIntent {
        val intent = Intent(context, StudyTimerAlarmReceiver::class.java).apply {
            action = ACTION_TIMER_EXPIRED
            putExtra(EXTRA_SESSION_ID, sessionId)
            putExtra(EXTRA_USER_ID, userId)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_SESSION_TYPE, sessionType.name)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCodeForSession(sessionId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    suspend fun scheduleForSession(
        sessionId: String,
        userId: String = "",
        title: String,
        sessionType: SessionType,
        remainingMillis: Long,
        durationMinutes: Int
    ): AlarmSchedulePrecision {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Cancel any prior active session alarm so two timers cannot overlap
        val previous = alarmStorage.getState()
        if (previous != null) {
            cancelPendingIntentForSession(alarmManager, previous.sessionId)
        }

        val pendingIntent = buildPendingIntent(sessionId, userId, title, sessionType)
        val safeRemaining = remainingMillis.coerceAtLeast(1_000L)
        val triggerElapsed = SystemClock.elapsedRealtime() + safeRemaining
        val endWallClock = System.currentTimeMillis() + safeRemaining

        alarmStorage.saveScheduledAlarm(
            PersistedTimerAlarm(
                sessionId = sessionId,
                title = title,
                sessionType = sessionType.name,
                durationMinutes = durationMinutes,
                endWallClockMillis = endWallClock,
                endElapsedRealtimeMillis = triggerElapsed,
                isPaused = false,
                remainingMillisWhenPaused = 0L
            )
        )

        return if (canScheduleExactAlarms()) {
            try {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    triggerElapsed,
                    pendingIntent
                )
                AlarmSchedulePrecision.EXACT
            } catch (_: SecurityException) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    triggerElapsed,
                    pendingIntent
                )
                AlarmSchedulePrecision.INEXACT_FALLBACK
            }
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                triggerElapsed,
                pendingIntent
            )
            AlarmSchedulePrecision.INEXACT_FALLBACK
        }
    }

    suspend fun pauseAlarm(
        sessionId: String,
        remainingMillis: Long
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelPendingIntentForSession(alarmManager, sessionId)
        alarmStorage.markPaused(remainingMillis)
    }

    suspend fun cancelAlarm() {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val previous = alarmStorage.getState()
        if (previous != null) {
            cancelPendingIntentForSession(alarmManager, previous.sessionId)
        }
        alarmStorage.clear()
    }

    private fun cancelPendingIntentForSession(alarmManager: AlarmManager, sessionId: String) {
        val intent = Intent(context, StudyTimerAlarmReceiver::class.java).apply {
            action = ACTION_TIMER_EXPIRED
        }
        val existing = PendingIntent.getBroadcast(
            context,
            requestCodeForSession(sessionId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (existing != null) {
            alarmManager.cancel(existing)
            existing.cancel()
        }
    }
}
