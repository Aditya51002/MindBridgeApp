# CalmWeek — Phase 5: Smart Study Planner & Study Session Tracking Documentation

This document details the architecture, Room database schema, timestamp-derived timer engine, and UI components for **CalmWeek Phase 5: Smart Study Planner & Study Session Tracking**.

---

## 📱 1. Feature Overview

The Smart Study Planner enables students to manage subjects, schedule study tasks, track daily and weekly study goals, and run focused study sessions using a Pomodoro-style timer:

1. **Planner Dashboard:**
   - Daily progress bar displaying completed vs total tasks.
   - Interactive date selector for current week.
   - Subject filtering chips and Add Subject modal dialog.
   - Scheduled task list with priority indicators (`Low`, `Medium`, `High`), estimated duration, completion toggle, and **"Start Session"** action.
   - Supportive empty state: *"Your week is a blank page. Let's plan one small step."*
2. **Subject Management:**
   - Color-coded academic subjects (`name`, `description`, `colorKey`).
3. **Study Task Management:**
   - Title, description, subject assignment, scheduled date (`YYYY-MM-DD`), optional start time (`HH:mm`), estimated duration, and priority.
4. **Resilient Study Timer:**
   - Timestamp-derived state calculation resistant to process recreation and screen rotation.
   - Preset focus/break durations (25m Focus, 5m Short Break, 15m Long Break).
   - Session states: `NOT_STARTED`, `RUNNING`, `PAUSED`, `COMPLETED`, `CANCELLED`.
   - Excludes paused duration and break time from actual focus time calculations.
5. **Study History & Reminders:**
   - Total focus duration in hours/minutes and list of completed sessions.
   - Break reminders and notifications upon session completion.

---

## ⏱️ 2. Resilient Timer Architecture & Focus Calculation

### State Derivation
Timer state is calculated dynamically from persisted timestamps rather than relying on an in-memory countdown loop:

$$\text{Elapsed Active} = (\text{CurrentTime} - \text{StartedAt}) - \text{AccumulatedPausedDuration}$$

$$\text{Remaining Millis} = \max\Big(0, \, (\text{PlannedDurationMinutes} \times 60000) - \text{Elapsed Active}\Big)$$

- **Process Recreation:** When the activity or process is destroyed and recreated, the timer state is recovered instantly from Room database timestamps without loss of precision or drift.
- **Actual Focus Duration:** Accurately logged as $(\text{EndedAt} - \text{StartedAt}) - \text{AccumulatedPausedDuration}$.

---

## 🗄️ 3. Room Database Schema & Migration v2 -> v3

### Table: `subjects`
- `id` (TEXT, Primary Key)
- `userId` (TEXT)
- `name` (TEXT)
- `description` (TEXT)
- `colorKey` (TEXT)
- `createdAt` (INTEGER)
- `updatedAt` (INTEGER)

### Table: `study_tasks`
- `id` (TEXT, Primary Key)
- `userId` (TEXT)
- `subjectId` (TEXT, Nullable)
- `title` (TEXT)
- `description` (TEXT)
- `scheduledDate` (TEXT)
- `startTime` (TEXT)
- `estimatedDurationMinutes` (INTEGER)
- `priority` (TEXT: `LOW`, `MEDIUM`, `HIGH`)
- `status` (TEXT: `PENDING`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`)
- `createdAt` (INTEGER)
- `updatedAt` (INTEGER)
- `completedAt` (INTEGER)

### Table: `study_sessions`
- `id` (TEXT, Primary Key)
- `userId` (TEXT)
- `taskId` (TEXT, Nullable)
- `subjectId` (TEXT, Nullable)
- `title` (TEXT)
- `startedAt` (INTEGER)
- `plannedDurationMinutes` (INTEGER)
- `accumulatedPausedDurationMillis` (INTEGER)
- `lastPausedAt` (INTEGER)
- `endedAt` (INTEGER)
- `actualFocusDurationMillis` (INTEGER)
- `status` (TEXT: `NOT_STARTED`, `RUNNING`, `PAUSED`, `COMPLETED`, `CANCELLED`)
- `sessionType` (TEXT: `FOCUS`, `SHORT_BREAK`, `LONG_BREAK`)

### Migration
- Implemented `MIGRATION_2_3` creating `subjects`, `study_tasks`, and `study_sessions` tables and indices without data loss.

---

## 🔄 4. Architecture

```text
Compose UI (PlannerDashboard / TaskSheet / SubjectDialog / Session / History)
       ↓
  PlannerViewModel & StudyTimerViewModel
       ↓
Use Cases (GetTasksForDateUseCase, SaveTaskUseCase, StartStudySessionUseCase, etc.)
       ↓
  TimerCalculator (Pure Kotlin)
       ↓
  PlannerRepositoryImpl
       ↓
   PlannerDao & Room Database (v3)
```

---

## 🧪 5. Testing Instructions

### Automated Unit Tests
```bash
./gradlew testDebugUnitTest
```
- `TimerCalculatorTest`: Tests active elapsed time, pause deduction, process recreation state derivation, and completion logic.
- `ScoringAndRecommendationEngineTest`: Tests stress assessment scoring.
- `MoodUseCaseTest`: Tests mood tracking.
- `AuthValidationTest` & `AuthViewModelTest`: Tests authentication and session management.

---

## 📋 6. Definition of Done Checklist

- [x] Study Planner Dashboard with daily/weekly views and progress bar.
- [x] Subject management dialog with color selection.
- [x] Task creation and editing bottom sheet with priority levels.
- [x] Resilient study session timer with timestamp-derived remaining time.
- [x] Session lifecycle (Start, Pause, Resume, Finish, Cancel).
- [x] Accurate focus duration calculation excluding paused duration.
- [x] Study Session History with total focus time summary.
- [x] Break reminder notifications.
- [x] Room migration v2 -> v3 (`subjects`, `study_tasks`, `study_sessions`).
- [x] Unit tests passing (23/23 passed).
- [x] Documentation (`docs/STUDY_PLANNER.md`).
- [x] Debug build successful.
