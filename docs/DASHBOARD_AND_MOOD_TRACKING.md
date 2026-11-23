# CalmWeek — Phase 3: Home Dashboard & Daily Mood Tracking Documentation

This document details the architecture, Room database schema, offline-first repository design, and UI components for **CalmWeek Phase 3: Home Dashboard & Daily Mood Tracking**.

---

## 📱 1. Home Dashboard Layout

The Home Dashboard provides a clean, Bento-style student wellness overview:

1. **Header:**
   - Dynamic time-of-day greeting (`"Good morning, Alex!"`, `"Good afternoon..."`, `"Good evening..."`) using the authenticated user's first name.
   - Current date formatted (`"EEE, MMM d"`).
   - Profile avatar icon and notification placeholder.
2. **Daily Mood Status Bento Card:**
   - Displays today's recorded mood status (emoji, label, intensity rating 1-5, and optional note).
   - Shows **"Complete Daily Check-in"** if unrecorded, or **"Edit Today's Check-in"** if already submitted.
3. **Weekly Mood Overview:**
   - 7-day visualization (Mon to Sun) showing recorded mood emojis or missing check-in dashes.
   - Weekly check-in counter (`"Check-ins completed this week: X/7"`).
4. **Quick Access Bento Grid:**
   - Placeholders for future modules: **Stress Assessment** (Phase 4), **Study Planner** (Phase 5), **AI Support** (Phase 6), and **Relaxation Hub** (Phase 7) labeled with "Coming Soon" badges.
5. **Quick Action Buttons:**
   - **Mood History** button -> Navigates to `ScreenRoute.MoodHistory`.
   - **Showcase UI** button -> Navigates to Design System Showcase.
   - **Log Out** button -> Clears active session and returns to Sign In.

---

## 🧘 2. Daily Mood Check-in Flow

The check-in flow is presented via a modal bottom sheet (`MoodCheckInSheet`):

1. **Mood Selection:** 5 options:
   - `VERY_HAPPY` (🤩) — Very Happy
   - `HAPPY` (🙂) — Happy
   - `NEUTRAL` (😐) — Neutral
   - `LOW` (🙁) — Low
   - `VERY_LOW` (😫) — Very Low
2. **Intensity Selection:** Slider from `1` to `5` with descriptive labels ("Very Mild", "Mild", "Moderate", "Strong", "Very Intense").
3. **Optional Note:** Multiline text field ("What influenced your mood today?").
4. **Save Action:** Saves or updates today's entry, displays a success confirmation banner on the dashboard, and updates the weekly visualization.

---

## 🗄️ 3. Room Database & Entity Schema

Room Database: `CalmWeekDatabase` (`calmweek_db`)

### Entity: `MoodEntity` (`mood_entries`)

| Column | Type | Description |
| :--- | :--- | :--- |
| `id` | `TEXT` (Primary Key) | UUID string |
| `userId` | `TEXT` | Foreign key / User isolation identifier |
| `mood` | `TEXT` | Mood enum name (`VERY_HAPPY`, `HAPPY`, `NEUTRAL`, `LOW`, `VERY_LOW`) |
| `intensity` | `INTEGER` | Intensity rating (1 to 5) |
| `note` | `TEXT` | Optional text note |
| `createdAt` | `INTEGER` | Creation epoch timestamp in ms |
| `updatedAt` | `INTEGER` | Last update epoch timestamp in ms |
| `localDate` | `TEXT` | Date in `YYYY-MM-DD` format |

### Unique Constraint & Daily Uniqueness
- **Index:** `Index(value = ["userId", "localDate"], unique = true)`
- Prevents duplicate entries for the same user on the same calendar date.
- Re-submitting on the same day updates the existing record via `OnConflictStrategy.REPLACE` and repository check logic.

---

## 🔄 4. Offline-First Architecture

```text
Compose UI (HomeScreen / MoodCheckInSheet / MoodHistoryScreen)
       ↓
  ViewModel (MoodViewModel)
       ↓
Use Cases (GetTodayMoodUseCase, SaveMoodCheckInUseCase, GetWeeklyMoodOverviewUseCase, GetMoodHistoryUseCase)
       ↓
  Repository (MoodRepositoryImpl)
       ↓
   Room DAO (MoodDao) & Room Database (CalmWeekDatabase)
```

- **Offline-First:** All mood entries are written directly to Room and observed via Kotlin Coroutines `Flow`. No internet connection is required.

---

## 🧪 5. Testing Instructions

### Automated Unit Tests
```bash
./gradlew testDebugUnitTest
```
- `MoodUseCaseTest`: Tests saving new mood, updating existing same-day mood without duplicates, and retrieving 7-day overview & history.
- `AuthValidationTest`: Tests authentication validation rules.
- `AuthViewModelTest`: Tests auth viewmodel state & callbacks.
- `ComponentUnitTest`: Tests design system component models.

---

## 📋 6. Definition of Done Checklist

- [x] Functional Home dashboard with personalized time-of-day greeting.
- [x] Daily mood check-in flow with 5 mood options, 1-5 intensity slider, and optional note.
- [x] Room database persistence with unique `(userId, localDate)` constraint.
- [x] Updating existing daily check-in without duplicate entries.
- [x] 7-day weekly mood overview visualization & check-in counter.
- [x] Mood History screen with reverse chronological listing and empty state.
- [x] Offline-first architecture (Room + Flow + StateFlow + MVVM + Repository).
- [x] Unit tests passing (15/15 passed).
- [x] Documentation (`docs/DASHBOARD_AND_MOOD_TRACKING.md`).
- [x] Debug build successful.
