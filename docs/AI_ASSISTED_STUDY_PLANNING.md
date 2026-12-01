# CalmWeek - AI-Assisted Study Planning & Automatic Timetable Integration

This document details the architecture, structured JSON contracts, Room database schema, atomic acceptance workflow, and UI components for **CalmWeek AI-Assisted Study Planning**.

---

## 🎯 1. Feature Overview & Core Principle

The AI-Assisted Study Planning workflow connects the **AI Wellness Assistant** (Phase 6) with the **Smart Study Planner** (Phase 5).

> [!IMPORTANT]
> **Core Principle:** *AI proposes, the student approves, and the application executes.*
> The AI generates a draft timetable proposal in structured JSON. The AI cannot directly modify the active schedule or database. The proposed timetable remains a draft until the student explicitly reviews, edits, and taps **Accept Plan**.

---

## 🔄 2. User Workflow & Plan Lifecycle

```text
Student Conversations with AI
       ↓
AI Generates Structured JSON Proposal (`DRAFT`)
       ↓
Interactive Timetable Preview Card Rendered in Chat
       ↓
Student Reviews / Edits / Removes Sessions
       ↓
Student Clicks "Accept Plan"
       ↓
Atomic Room Transaction (`StudyPlanDao.acceptPlan`)
       ↓
Timetable Saved as `ACTIVE` & Appears in Study Planner Dashboard
```

1. **Conversation:** Student states exam dates, subjects, and study availability (e.g. *"I have Java on Nov 27 and DBMS on Nov 29. I can study 5 hours daily."*).
2. **Proposal:** AI generates a `DRAFT` plan with individual proposed sessions.
3. **Preview & Edit:** Rendered as an interactive card in `ChatScreen` via `StudyPlanPreviewCard`. Student can remove or adjust sessions.
4. **Explicit Acceptance:** Tapping **Accept Plan** triggers an atomic Room database transaction (`StudyPlanDao.acceptPlan`), converting the draft into an `ACTIVE` `StudyPlanEntity` and inserting corresponding `StudyTaskEntity` items.

---

## 📄 3. Structured Output & API Contract

### REST API Endpoint (`AIApiService`)
`POST /api/v1/ai/study-plans/generate`

#### Request Payload (`GeneratePlanRequest`)
```json
{
  "studentRequirements": "I have Java on Nov 27 and DBMS on Nov 29. I can study 5 hours daily.",
  "existingSubjects": [
    { "id": "subj_1", "name": "Java" },
    { "id": "subj_2", "name": "DBMS" }
  ],
  "availabilityContext": "5 hours daily"
}
```

#### Response Payload (`GeneratePlanResponse`)
```json
{
  "planId": "b1a2c3d4-5678-90ef-1234-56789abcdef0",
  "title": "Personalized Exam Preparation Plan",
  "summary": "A proposed timetable tailored to your upcoming examinations and available study hours.",
  "status": "DRAFT",
  "sessions": [
    {
      "temporaryId": "sess_1",
      "subjectId": "subj_2",
      "title": "DBMS Concept Revision",
      "description": "Revise normalization and transactions",
      "date": "2026-11-24",
      "startTime": "09:00",
      "endTime": "10:30",
      "durationMinutes": 90,
      "sessionType": "FOCUS",
      "priority": "HIGH"
    },
    {
      "temporaryId": "sess_2",
      "subjectId": "subj_1",
      "title": "Java Practice Questions",
      "description": "Practice stream API and multithreading",
      "date": "2026-11-24",
      "startTime": "10:45",
      "endTime": "11:45",
      "durationMinutes": 60,
      "sessionType": "FOCUS",
      "priority": "MEDIUM"
    }
  ]
}
```

---

## 🗄️ 4. Room Database Schema & Atomic Acceptance Transaction

### Table: `study_plans`
- `id` (TEXT, Primary Key)
- `userId` (TEXT)
- `title` (TEXT)
- `description` (TEXT)
- `status` (TEXT: `DRAFT`, `ACCEPTED`, `ACTIVE`, `COMPLETED`, `ARCHIVED`, `REJECTED`)
- `source` (TEXT: `AI_GENERATED`, `MANUAL`)
- `generationId` (TEXT)
- `createdAt` (INTEGER)
- `updatedAt` (INTEGER)
- `acceptedAt` (INTEGER)
- `timezone` (TEXT)

### Table: `study_tasks` (Extended)
- `studyPlanId` (TEXT, Nullable — references `study_plans.id`)
- `source` (TEXT, default `"MANUAL"`)

### Atomic Transaction (`StudyPlanDao`)
```kotlin
@Transaction
open fun acceptPlan(plan: StudyPlanEntity, tasks: List<StudyTaskEntity>): Boolean {
    val rowId = insertStudyPlan(plan)
    if (rowId == -1L) {
        return false // Duplicate prevention - plan already accepted
    }
    insertStudyTasks(tasks)
    return true
}
```

---

## 🔄 5. Architecture

```text
ChatScreen (Renders ChatMessage + StudyPlanPreviewCard)
       ↓
StudyPlanPreviewViewModel
       ↓
  AcceptStudyPlanUseCase
       ↓
  StudyPlanRepositoryImpl
       ↓
  StudyPlanDao.acceptPlan (@Transaction)
       ↓
  Room Database (v6)
       ↓
StateFlow / Room Flow updates Study Planner Dashboard automatically
```

---

## 🧪 6. Testing Instructions

### Automated Unit Tests
```bash
./gradlew testDebugUnitTest
```
- `StudyPlanTest`: Validates mock plan generation, JSON serialization/deserialization, and structured timetable responses.
- `TimerCalculatorTest`: Tests study timer state calculations.
- `AISafetyEngineTest`: Tests crisis safety engine.
- `ScoringAndRecommendationEngineTest`: Tests stress assessment.
- `MoodUseCaseTest` & `AuthViewModelTest`: Tests mood tracking and authentication.

---

## 📋 7. Definition of Done Checklist

- [x] Conversation-driven AI study plan request detection in `MockAIGateway`.
- [x] Structured JSON timetable contract (`GeneratePlanResponse`).
- [x] Interactive `StudyPlanPreviewCard` rendered directly inside `ChatScreen`.
- [x] Student editing actions (removing proposed sessions, editing draft).
- [x] Explicit **Accept Plan** and **Reject Plan** buttons.
- [x] Atomic Room transaction (`StudyPlanDao.acceptPlan`) inserting `StudyPlanEntity` and `StudyTaskEntity` entries.
- [x] Duplicate acceptance prevention and conflict safety.
- [x] Immediate auto-updating in Smart Study Planner dashboard upon acceptance.
- [x] Unit tests passing (29/29 passed).
- [x] Documentation (`docs/AI_ASSISTED_STUDY_PLANNING.md`).
- [x] Debug build successful.
