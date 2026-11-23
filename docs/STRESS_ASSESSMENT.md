# CalmWeek — Phase 4: Stress Assessment & Personalized Results Documentation

This document details the architecture, scoring formula, recommendation engine, Room database schema, and UI flow for **CalmWeek Phase 4: Stress Assessment & Personalized Results**.

---

## 📋 1. Assessment Overview & Non-Clinical Disclaimer

### Purpose
The CalmWeek Stress Assessment provides students with a 10-question self-reflection tool to evaluate perceived academic workload, examination pressure, sleep, concentration, and emotional tension during exam periods.

> [!IMPORTANT]
> **Non-Clinical Disclaimer:** This tool is a general self-reflection instrument designed for student wellness tracking. It is not a clinical or psychological diagnostic assessment and does not constitute medical advice.

---

## ❓ 2. Questionnaire & Response Scale

### Scale (1 to 5)
1. **Never** (1 point)
2. **Rarely** (2 points)
3. **Sometimes** (3 points)
4. **Often** (4 points)
5. **Almost Always** (5 points)

### Question Topics (10 Questions)
1. `q_academic_workload`: Academic Workload Overload
2. `q_exam_pressure`: Exam Worry & Pressure
3. `q_sleep_rest`: Sleep & Rest Quality
4. `q_concentration`: Concentration & Focus Difficulty
5. `q_emotional_tension`: Emotional Tension & Irritability
6. `q_time_management`: Study-Life Balance
7. `q_motivation`: Energy & Study Motivation
8. `q_social_support`: Perceived Social Support
9. `q_fatigue`: Physical & Mental Exhaustion
10. `q_relaxation`: Difficulty Unwinding in Free Time

---

## 📊 3. Scoring Engine & Provisional Categories

### Formula
$$\text{Total Score} = \sum_{i=1}^{10} \text{Score}_i \quad (\text{Range: } 10 - 50)$$

### Score Categories

| Score Range | Category | Color | Summary |
| :--- | :--- | :--- | :--- |
| **10–19** | Lower Reported Stress | Green (`#4B9C7B`) | Lower level of reported exam/academic stress. |
| **20–29** | Mild Reported Stress | Amber (`#E9B949`) | Mild academic pressure. Light adjustments help maintain balance. |
| **30–39** | Elevated Reported Stress | Orange (`#E98B4A`) | Elevated stress levels. Incorporate structured study breaks & rest. |
| **40–50** | Higher Reported Stress | Red (`#D95765`) | Significant reported stress. Prioritize self-care and seek support. |

---

## 💡 4. Rule-Based Recommendation Engine

Recommendations are generated deterministically based on answer patterns:
- **High Academic Workload ($\ge 4$):** Decompose large assignments into 20-minute study sub-tasks.
- **High Exam Pressure ($\ge 4$):** Paced exam preparation with active recall and 10-minute relaxation intervals.
- **Rest/Sleep Challenges ($\ge 4$):** 30-minute screen-free wind-down routine before sleep.
- **Concentration Difficulty ($\ge 4$):** 25-minute Pomodoro focus blocks.
- **Difficulty Relaxing ($\ge 4$):** 5-minute diaphragmatic box breathing.
- **Low Social Support ($\ge 4$):** Connect with a classmate, peer, or mentor.

---

## 🗄️ 5. Room Database Schema & Migration v1 -> v2

### Table: `assessment_records`
- `id` (TEXT, Primary Key)
- `userId` (TEXT)
- `totalScore` (INTEGER)
- `resultCategory` (TEXT)
- `assessmentVersion` (TEXT, default "1.0")
- `completedAt` (INTEGER, epoch ms)
- `createdAt` (INTEGER, epoch ms)

### Table: `assessment_answers`
- `id` (TEXT, Primary Key)
- `assessmentId` (TEXT, Foreign Key -> `assessment_records.id`, CASCADE delete)
- `questionId` (TEXT)
- `selectedScore` (INTEGER, 1..5)

### Migration
- Implemented `MIGRATION_1_2` creating tables and indices without destructive recreation.

---

## 🔄 6. Architecture & Data Flow

```text
Compose UI (Intro / Questionnaire / Review / Result / History)
       ↓
  AssessmentViewModel
       ↓
Use Cases (SubmitAssessmentUseCase, GetLatestAssessmentUseCase, GetAssessmentHistoryUseCase)
       ↓
ScoringEngine & RecommendationEngine (Pure Kotlin)
       ↓
  AssessmentRepositoryImpl
       ↓
   AssessmentDao & Room Database (v2)
```

---

## 🧪 7. Testing Instructions

### Automated Unit Tests
```bash
./gradlew testDebugUnitTest
```
- `ScoringAndRecommendationEngineTest`: Validates boundary scores (10, 20, 30, 40, 50), category assignments, and recommendation rules.
- `MoodUseCaseTest`: Tests mood tracking.
- `AuthValidationTest` & `AuthViewModelTest`: Tests authentication and validation rules.

---

## 📋 8. Definition of Done Checklist

- [x] Stress Assessment Introduction Screen with non-clinical disclaimer.
- [x] 10 student-focused questionnaire questions with 1-5 scale.
- [x] One-question-at-a-time questionnaire with progress indicator.
- [x] Answer review screen before submission.
- [x] Pure Kotlin `StressScoringEngine` (10-50 score range, 4 categories).
- [x] Deterministic `StressRecommendationEngine`.
- [x] Result screen displaying score, category badge, and personalized Bento recommendation cards.
- [x] Assessment history screen.
- [x] Room migration v1 -> v2 (`assessment_records`, `assessment_answers`).
- [x] Unit tests passing (20/20 passed).
- [x] Documentation (`docs/STRESS_ASSESSMENT.md`).
- [x] Debug build successful.
