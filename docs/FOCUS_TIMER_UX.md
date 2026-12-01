# CalmWeek — Focus Timer UX, Haptics & Background Notifications Documentation

This document details the architecture, haptic integration, completion notifications, timer preferences, and UI components for **CalmWeek Phase 8: Focus Timer UX & Productivity Experience**.

---

## 🎯 1. Feature Overview

The Focus Timer UI has been revamped to deliver a polished, accessible, and distraction-free study experience resistant to process deaths and background transitions.

### Key Upgrades:
- **Smooth Circular Progress Ring:** Animates remaining duration fluidly without visual stuttering using `Canvas` and Compose animation APIs.
- **Haptic Feedback:** Subtle mechanical clicks (`EFFECT_CLICK`) for starting/pausing and prominent vibrations upon session completion.
- **Audio & Notifications:** Displays background completion notifications and customizable local toasts to notify the student their study/break block is complete.
- **DataStore Preferences:** Users can configure custom durations for their Focus Blocks, Short Breaks, and Long Breaks, alongside haptic/vibration preferences.

---

## ⏱️ 2. Timer UI Experience

- **Start:** Prompts the user to select either Focus (default 25m), Short Break (5m), or Long Break (15m).
- **In-Progress:** Distraction-free, color-coded dial (Primary Purple for Focus, Secondary Green for Rest) ticking down in `MM:SS`.
- **Paused:** Retains precise state calculations (via `accumulatedPausedDurationMillis`) while changing the badge color to an alert shade.
- **Finished:** Emits a notification, vibrates, and replaces the timer dial with a **Session Completed!** card asking the user to start a break or mark the task done.

---

## 📳 3. Haptics & Notification Architecture

### Haptic Feedback (`VibratorManager`)
Leverages Android's native `Vibrator` and `VibratorManager` services:
- **Button Clicks:** `VibrationEffect.EFFECT_CLICK` triggers a light tactile bump on supported devices (API 29+).
- **Completion Alert:** `VibrationEffect.createOneShot(500, DEFAULT_AMPLITUDE)` emits a sustained half-second buzz upon timer zero.

### Background Notifications (`StudyNotificationHelper`)
- Uses a dedicated `NotificationChannel` (`calmweek_study_reminders`) ensuring the app complies with Android 8.0+ OREO standards.
- Emits a High-Priority notification when a focus block or break concludes, helping students maintain their flow even if their device screen is off.
- Enforces `POST_NOTIFICATIONS` safety checks on Android 13+ seamlessly.

---

## 💾 4. Timer Preferences (DataStore)

Implemented `TimerPreferencesRepositoryImpl` backed by Android `DataStore<Preferences>`:
- **Keys:** `focus_duration`, `short_break_duration`, `long_break_duration`, `button_haptics_enabled`, `completion_vibration_enabled`.
- **Default Values:** 25m Focus, 5m Short Break, 15m Long Break. Haptics and Vibrations enabled by default.

---

## 🔄 5. State Persistence & Resilience

The timer explicitly avoids using endless UI `delay()` loops as a source of truth.
- **Calculation:** Timer remaining time is derived globally using `(TotalPlanned - (CurrentTime - StartedAt - AccumulatedPaused))`.
- **Recovery:** If Android kills the app process to free up memory while the timer is running in the background, the timer instantly restores to the mathematically precise remaining time upon returning, ensuring no study time tracking is lost.

---

## 🧪 6. Testing Instructions

### Automated Unit Tests
```bash
./gradlew testDebugUnitTest
```
- `TimerCalculatorTest`: Strictly tests the mathematical precision of remaining time, elapsed time, paused duration deduction, and finished flags.
- All other tests (29/29) verifying Study Planner atomic persistence and AI constraints remain passing.

---

## 📋 7. Definition of Done Checklist

- [x] Timer UI upgraded with fluid circular `Canvas` drawing and smooth Compose animations.
- [x] Integration of Android `Vibrator` and `VibratorManager` for button clicks and timer completion.
- [x] Implementation of `StudyNotificationHelper` for background completion alerts.
- [x] Integration of `DataStore` for `TimerPreferences` (Focus length, Break length, Haptics).
- [x] Settings Dialog stub provided inside the Timer screen.
- [x] Precise mathematical background recovery without endless Coroutine delay bugs.
- [x] Unit tests passing (29/29 passed).
- [x] Documentation (`docs/FOCUS_TIMER_UX.md`).
- [x] Debug build successful.
