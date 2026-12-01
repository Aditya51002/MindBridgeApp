package com.example.mindbridgeapp.feature.planner.domain.preferences

data class TimerPreferences(
    val focusDurationMinutes: Int = 25,
    val shortBreakDurationMinutes: Int = 5,
    val longBreakDurationMinutes: Int = 15,
    val sessionsBeforeLongBreak: Int = 4,
    val completionSoundEnabled: Boolean = true,
    val completionSoundUri: String? = null,
    val completionVibrationEnabled: Boolean = true,
    val buttonHapticsEnabled: Boolean = true,
    val lastMinuteWarningEnabled: Boolean = false,
    val autoStartNextBreak: Boolean = false,
    val autoStartNextFocus: Boolean = false,
    val keepScreenAwake: Boolean = false,
    val reducedMotion: Boolean = false
)
