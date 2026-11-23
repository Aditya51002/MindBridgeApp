package com.example.mindbridgeapp.feature.planner.domain.model

import androidx.compose.ui.graphics.Color
import com.example.mindbridgeapp.core.designsystem.color.ColorTokens

enum class TaskPriority(
    val label: String,
    val color: Color
) {
    LOW("Low", ColorTokens.StressLow),
    MEDIUM("Medium", ColorTokens.StressModerate),
    HIGH("High", ColorTokens.StressHigh);

    companion object {
        fun fromName(name: String?): TaskPriority {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: MEDIUM
        }
    }
}

enum class TaskStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    companion object {
        fun fromName(name: String?): TaskStatus {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: PENDING
        }
    }
}

enum class SessionStatus {
    NOT_STARTED,
    RUNNING,
    PAUSED,
    COMPLETED,
    CANCELLED;

    companion object {
        fun fromName(name: String?): SessionStatus {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: NOT_STARTED
        }
    }
}

enum class SessionType(val defaultMinutes: Int) {
    FOCUS(25),
    SHORT_BREAK(5),
    LONG_BREAK(15);

    companion object {
        fun fromName(name: String?): SessionType {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: FOCUS
        }
    }
}
