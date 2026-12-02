# CalmWeek (MindBridge) — Backend API Specification & Contract

> **Last Updated:** 2026-12-02
> **Maintenance Rule:** Update this document whenever a new feature, DTO, or endpoint is added so Android and Backend stay aligned.

This document is the single source of truth for REST API endpoints, request/response JSON contracts, validation rules, and current implementation status between the **MindBridge Android app** and the **CalmWeek Node.js/Express backend**.

---

## Status Legend

| Status | Meaning |
| --- | --- |
| **IMPLEMENTED (Backend)** | Route and controller exist in `backend/src/`. |
| **ANDROID CONTRACT** | Defined in Android Retrofit (`AIApiService.kt`, `AuthApiService.kt`, `SyncApiService.kt`) + DTOs and wired directly to the backend. |
| **LOCAL ONLY / PLANNED** | Currently implemented only locally (Room / DataStore); backend contract defined for future sync. |

---

## Endpoint Inventory

| Area | Method & Path | Status | Source of Truth |
| --- | --- | --- | --- |
| Auth | `POST /api/v1/auth/register` | ANDROID CONTRACT | `AuthApiService.kt` |
| Auth | `POST /api/v1/auth/login` | ANDROID CONTRACT | `AuthApiService.kt` |
| Auth | `POST /api/v1/auth/reset-password` | ANDROID CONTRACT | `AuthApiService.kt` |
| Auth | `GET /api/v1/auth/me` | PLANNED (External Backend) | External Backend |
| Sync | `POST /api/v1/sync/push` | ANDROID CONTRACT | `SyncApiService.kt` |
| Sync | `GET /api/v1/sync/pull?since=` | ANDROID CONTRACT | `SyncApiService.kt` |
| AI Chat | `POST /api/v1/ai/conversations` | ANDROID CONTRACT | `AIApiService.kt` |
| AI Chat | `GET /api/v1/ai/conversations` | ANDROID CONTRACT | `AIApiService.kt` |
| AI Chat | `GET /api/v1/ai/conversations/{conversationId}/messages` | ANDROID CONTRACT | `AIApiService.kt` |
| AI Chat | `POST /api/v1/ai/conversations/{conversationId}/messages` | ANDROID CONTRACT | `AIApiService.kt` |
| AI Chat | `DELETE /api/v1/ai/conversations/{conversationId}` | ANDROID CONTRACT | `AIApiService.kt` |
| Study Planner AI | `POST /api/v1/ai/study-plans/generate` | ANDROID CONTRACT | `AIApiService.kt` |
| Support Resources | `POST /api/v1/support-resources/nearby` | **IMPLEMENTED (Backend)** | `backend/src/supportResources/SupportResourceController.js` |
| Exam Stress Check-in | `GET / POST /api/v1/mood/check-ins` | LOCAL ONLY / PLANNED | `MoodCheckInSheet.kt`, `MoodEntity.kt` |
| Stress Assessment | `GET / POST /api/v1/assessments` | LOCAL ONLY / PLANNED | `AssessmentViewModel.kt`, `AssessmentEntity.kt` |
| Learning Assessment | `GET /api/v1/learning-assessment`, `GET /status`, `PUT /draft`, `POST /skip`, `POST /submit` | **IMPLEMENTED (Backend + Android)** | `feature/learningprofile/` |
| Learning Profile | `GET / PATCH / DELETE /api/v1/learning-profile`, `GET /history` | **IMPLEMENTED (Backend + Android)** | `feature/learningprofile/` |
| Exam Stress Journal | `GET / POST / PATCH / DELETE /api/v1/journal/entries` | UI ONLY / PLANNED | `ExamJournalScreen.kt` (`ExamJournalEntryUi`) |
| Study Planner Sync | `GET / POST / PATCH / DELETE /api/v1/planner/*` | LOCAL ONLY / PLANNED | `PlannerDao.kt`, `StudyPlanDao.kt` |

---

## General Conventions

### Base URL
- **Production / Staging Backend (`NetworkModule.kt`):** `https://mindbridgeappbackend.onrender.com/`
- **Local Backend (`backend/src/server.js`):** `http://localhost:3000/` (or configured `PORT`)

### Headers
Authenticated endpoints expect a JWT bearer token in the `Authorization` header:

```http
Content-Type: application/json
Authorization: Bearer <JWT_ACCESS_TOKEN>
```

### Date and Time Formats
- Timestamps: ISO-8601 UTC string (e.g. `2026-12-01T12:34:56Z`)
- Local Dates: `YYYY-MM-DD` (e.g. `2026-12-01`)
- Local Times: `HH:mm` in 24-hour format (e.g. `09:30`, `14:15`)

---

## 1. Authentication Endpoints (`LOCAL ONLY / PLANNED`)

> Currently handled locally in `AuthLocalDataSource.kt` (DataStore). No backend routes or Android Retrofit client exist yet.

### 1.1 User Registration
- **Endpoint:** `POST /api/v1/auth/register`
- **Authentication:** None

**Request**
```json
{
  "fullName": "Alex Smith",
  "email": "alex.smith@university.edu",
  "password": "SecurePassword123!"
}
```

**Response (`201 Created`)**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": "usr_987654321",
    "fullName": "Alex Smith",
    "email": "alex.smith@university.edu",
    "createdAt": "2026-12-01T12:00:00Z"
  }
}
```

### 1.2 User Login
- **Endpoint:** `POST /api/v1/auth/login`
- **Authentication:** None

**Request**
```json
{
  "email": "alex.smith@university.edu",
  "password": "SecurePassword123!"
}
```

**Response (`200 OK`)**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": "usr_987654321",
    "fullName": "Alex Smith",
    "email": "alex.smith@university.edu",
    "createdAt": "2026-12-01T12:00:00Z"
  }
}
```

### 1.3 Request Password Reset
- **Endpoint:** `POST /api/v1/auth/reset-password`
- **Authentication:** None

**Request**
```json
{
  "email": "alex.smith@university.edu"
}
```

**Response (`200 OK`)**
```json
{
  "message": "Password reset instructions sent to your email.",
  "success": true
}
```

---

## 2. AI Wellness Assistant Endpoints (`ANDROID CONTRACT`)

> Defined in `feature/chatbot/data/remote/AIApiService.kt` and `ChatDtos.kt`; implemented by the Node backend. Authenticated requests use the Node API, which routes by the persisted conversation type.

### 2.1 Create Conversation
- **Endpoint:** `POST /api/v1/ai/conversations`
- **Authentication:** Bearer Token

**Request (`CreateConversationRequest`)**
```json
{
  "title": "Exam Stress Support",
  "type": "WELLNESS"
}
```
`title` is nullable and optional. `type` is `WELLNESS` or `STUDY_PLANNER` and defaults to `WELLNESS`. The conversation type is stored server-side and cannot be changed through message requests.

**Response (`201 Created` / `ConversationDto`)**
```json
{
  "id": "conv_123456789",
  "userId": "usr_987654321",
  "title": "Exam Stress Support",
  "createdAt": "2026-12-01T12:30:00Z",
  "updatedAt": "2026-12-01T12:30:00Z"
}
```

### 2.2 List Conversations
- **Endpoint:** `GET /api/v1/ai/conversations`
- **Authentication:** Bearer Token
- Optional query parameter: `type=WELLNESS` or `type=STUDY_PLANNER`.

**Response (`200 OK` / `List<ConversationDto>`)**
```json
[
  {
    "id": "conv_123456789",
    "userId": "usr_987654321",
    "title": "Exam Stress Support",
    "type": "WELLNESS",
    "createdAt": "2026-12-01T12:30:00Z",
    "updatedAt": "2026-12-01T12:35:00Z"
  }
]
```

### 2.3 Get Messages for Conversation
- **Endpoint:** `GET /api/v1/ai/conversations/{conversationId}/messages`
- **Authentication:** Bearer Token

**Response (`200 OK` / `List<ChatMessageDto>`)**
```json
[
  {
    "id": "msg_001",
    "conversationId": "conv_123456789",
    "userId": "usr_987654321",
    "role": "user",
    "content": "I am feeling overwhelmed with exam preparation.",
    "createdAt": "2026-12-01T12:31:00Z"
  },
  {
    "id": "msg_002",
    "conversationId": "conv_123456789",
    "userId": "usr_987654321",
    "role": "assistant",
    "content": "I understand exam pressure can feel heavy. Let's break things down into smaller, manageable steps together.",
    "createdAt": "2026-12-01T12:31:05Z"
  }
]
```

### 2.4 Send Message
- **Endpoint:** `POST /api/v1/ai/conversations/{conversationId}/messages`
- **Authentication:** Bearer Token

**Request (`SendMessageRequest`)**
```json
{
  "content": "Create a study plan for my upcoming exams.",
  "context": {
    "includeMoodSummary": true,
    "includeAssessmentSummary": true,
    "includeStudySummary": true
  }
}
```
`context` (`ContextPayloadDto?`) is optional. The backend derives the conversation type from the persisted conversation and selects its dedicated Wellness or Study Planner prompt/retrieval behavior. Do not send a conversation type with a message.

**Response (`200 OK` / `SendMessageResponse`)**
```json
{
  "conversationId": "conv_123456789",
  "message": {
    "id": "msg_003",
    "conversationId": "conv_123456789",
    "userId": "usr_987654321",
    "role": "assistant",
    "content": "I see you have 3 study tasks planned for today. Taking a short 10-minute break between sessions can help reduce tension.",
    "createdAt": "2026-12-01T12:32:00Z"
  }
}
```
*Note for Study Plan in Chat:* Currently, `ChatScreen.kt` also detects assistant `content` that is a JSON string matching `GeneratedStudyPlan` (see Section 3.1) and renders `StudyPlanPreviewCard`.

### 2.5 Delete Conversation
- **Endpoint:** `DELETE /api/v1/ai/conversations/{conversationId}`
- **Authentication:** Bearer Token

**Response (`200 OK` / `Unit`)**
Empty body or `{ "success": true }`.

---

## 3. AI-Assisted Study Planning Endpoints (`ANDROID CONTRACT`)

> Defined in `feature/chatbot/data/remote/AIApiService.kt` and `StudyPlanDtos.kt`; implemented by the Node backend.

### 3.1 Generate Structured Study Plan
- **Endpoint:** `POST /api/v1/ai/study-plans/generate`
- **Authentication:** Bearer Token

**Request (`GeneratePlanRequest`)**
```json
{
  "studentRequirements": "I have Java on Dec 5 and DBMS on Dec 7. I can study 5 hours daily.",
  "existingSubjects": [
    { "id": "subj_001", "name": "Java Programming" },
    { "id": "subj_002", "name": "Database Management Systems" }
  ],
  "availabilityContext": "5 hours daily",
  "includeJournalContext": false
}
```
`includeJournalContext` is optional and defaults to false. Plan generation uses bounded authenticated-user task, session, mood, assessment, plan, and subject history, and approved educational retrieval when the Python service is enabled. Journal excerpts are omitted unless explicitly opted in. `STUDY_PLAN_HISTORY_DAYS` controls the lookback (default 30 days, range 7–90).

**Response (`200 OK` / `GeneratePlanResponse`)**
```json
{
  "planId": "65a000000000000000000001",
  "title": "Personalized Exam Preparation Plan",
  "summary": "A proposed timetable tailored to your upcoming examinations and available study hours.",
  "status": "DRAFT",
  "sessions": [
    {
      "temporaryId": "sess_001",
      "subjectId": "subj_002",
      "title": "DBMS Concept Revision",
      "description": "Revise normalization and transactions",
      "date": "2026-12-02",
      "startTime": "09:00",
      "endTime": "10:30",
      "durationMinutes": 90,
      "sessionType": "FOCUS",
      "priority": "HIGH"
    },
    {
      "temporaryId": "sess_002",
      "subjectId": "subj_001",
      "title": "Java Practice Questions",
      "description": "Practice Stream API and Multithreading",
      "date": "2026-12-02",
      "startTime": "10:45",
      "endTime": "11:45",
      "durationMinutes": 60,
      "sessionType": "FOCUS",
      "priority": "MEDIUM"
    }
  ]
}
```

**Field Constraints:**
- `status`: `"DRAFT"` | `"ACCEPTED"` | `"ACTIVE"` | `"COMPLETED"` | `"ARCHIVED"` | `"REJECTED"`
- `date`: `YYYY-MM-DD`
- `startTime`, `endTime`: `HH:mm`
- `sessionType`: `"FOCUS"` | `"SHORT_BREAK"` | `"LONG_BREAK"`
- `priority`: `"LOW"` | `"MEDIUM"` | `"HIGH"`

The generated plan is persisted as `DRAFT`; `planId` is its MongoDB identifier. Accept or reject it with `PATCH /api/v1/planner/study-plans/{planId}`. Acceptance sends the edited session list and updates the same record; rejection retains the record with `REJECTED` status. A draft can move to `ACCEPTED` or `REJECTED`; accepted plans can move to `ACTIVE`, `COMPLETED`, or `ARCHIVED`; rejected/completed plans can be archived. Invalid transitions return `409`.

Generation returns `503` when the Gemini provider is unavailable, rate-limited, or misconfigured; `504` when it times out; and `502` when the provider returns an invalid or unusable plan. Error responses include a safe `message` for display.

---

## 4. Nearby Support Resources (`IMPLEMENTED (Backend)`)

> Implemented in `backend/src/app.js` and `backend/src/supportResources/SupportResourceController.js`.

### 4.1 Discover Nearby Support Resources
- **Endpoint:** `POST /api/v1/support-resources/nearby`
- **Authentication:** None (backend uses server-side `GOOGLE_PLACES_API_KEY`)

**Request**
```json
{
  "latitude": 37.7749,
  "longitude": -122.4194,
  "radiusMeters": 5000,
  "categories": ["counselling", "mental_health", "student_support"]
}
```

**Validation Rules (`validateNearbyRequest`):**
- `latitude`: finite number, `-90` to `90`
- `longitude`: finite number, `-180` to `180`
- `radiusMeters`: integer, `1000` to `20000`
- `categories`: non-empty array; allowed values: `"counselling"`, `"mental_health"`, `"student_support"`

**Response (`200 OK`)**
```json
{
  "success": true,
  "message": "Nearby resources retrieved successfully",
  "data": {
    "resources": []
  }
}
```

**Error Responses:**
- `400 Bad Request`: `{ "success": false, "message": "<validation error>" }`
- `502 Bad Gateway` / `503 Service Unavailable`: `{ "success": false, "message": "The support-resource provider is unavailable. Please try again later." }`

---

## 5. Study Planner & Exam Stress Endpoints

> Planner CRUD endpoints are implemented by the backend and require a Bearer token. Mood check-ins, assessments, and journal entries remain local-only/planned:
>
> ### 5.1 Study Planner Sync
> - `GET / POST / DELETE /api/v1/planner/subjects`
> - `GET / POST / PATCH / DELETE /api/v1/planner/study-plans` (status changes via PATCH; accepted plans update in place)
> - `GET / POST / PATCH / DELETE /api/v1/planner/tasks`
> - `GET / POST / PATCH /api/v1/planner/sessions`
>
> ### 5.2 Daily Exam Stress Check-in (`MoodEntity`)
> - `GET / POST /api/v1/mood/check-ins`
> - Fields: `id`, `localDate` (`YYYY-MM-DD`), `mood` (`VERY_HAPPY` | `HAPPY` | `NEUTRAL` | `LOW` | `VERY_LOW`), `intensity` (`1..5` exam stress), `note` (optional reflection + exam worry/confidence/concentration summary).
>
> ### 5.3 Exam Stress Assessment (`AssessmentEntity`)
> - `GET / POST /api/v1/assessments`
> - Fields: `id`, `totalScore`, `resultCategory`, `assessmentVersion`, `completedAt`, `answers[]` (`questionId`, `selectedScore`).
>
> ### 5.4 Exam Stress Journal (`ExamJournalEntryUi` — Currently UI-Only)
> - `GET / POST / PATCH / DELETE /api/v1/journal/entries`
> - Fields: `id`, `date` (`YYYY-MM-DD`), `prompt`, `content`, `mood` (optional `MoodType`).
>
> *Note: Calm Corner (`CalmCornerScreen.kt`: Guided Breathing, 5-4-3-2-1 Grounding, Progressive Muscle Relaxation, Thought Reframing) runs purely client-side and requires no backend API.*

---

## 6. Standard Error Response Specification

For new endpoints, return appropriate HTTP status codes and adhere to:

```json
{
  "status": 400,
  "code": "BAD_REQUEST",
  "message": "Detailed description of the validation or business logic error.",
  "timestamp": "2026-12-01T12:00:00Z"
}
```

### Standard Status Codes
- `400 Bad Request`: Validation failure or missing required fields.
- `401 Unauthorized`: Missing or expired Bearer token.
- `403 Forbidden`: User does not own the requested resource.
- `404 Not Found`: Resource does not exist.
- `429 Too Many Requests`: Exceeded rate limit.
- `500 Internal Server Error` / `502` / `503`: Server or upstream provider error.

---

## 7. Changelog

- **2026-12-02:** Updated AI conversation typing and persisted study-plan generation/acceptance contracts to match the backend.
- **2026-12-01 (2):** Updated Base URL to `https://mindbridgeappbackend.onrender.com/`; added Exam Stress Check-in, Stress Assessment, and Exam Stress Journal (`ExamJournalEntryUi`) contracts and noted client-only Calm Corner.
- **2026-12-01:** Unified `API_CONTRACT.md` with implementation status tags (`IMPLEMENTED (Backend)`, `ANDROID CONTRACT`, `LOCAL ONLY / PLANNED`), added `POST /api/v1/support-resources/nearby` from `backend/src/supportResources/`, verified AI/Study Plan DTOs against `AIApiService.kt`, `ChatDtos.kt`, and `StudyPlanDtos.kt`, and added planned planner sync section.

## 8. Personal Learning Profile

The learning profile uses a separate 20-question, non-clinical assessment (`learning-profile-v1`); it does not replace the existing stress assessment. Requests require the authenticated user's bearer token. See the backend contract for persistence, indexes, validation, and profile-generation rules.

| Method and path | Request / behavior |
|---|---|
| `GET /api/v1/learning-assessment` | Returns versioned questions with category, selection type, choice values/labels, and optional "other" metadata |
| `GET /api/v1/learning-assessment/status` | Returns status and completion percentage |
| `PUT /api/v1/learning-assessment/draft` | `{ "answers": { "q1": { "selected": "25-45" } } }`; merges validated partial answers |
| `POST /api/v1/learning-assessment/skip` | Records an optional skip; does not block app access |
| `POST /api/v1/learning-assessment/submit` | Requires a complete valid `{ "answers": ... }` set |
| `GET /api/v1/learning-profile` | Returns saved answers, immutable first-completion baseline, current preferences, and version |
| `PATCH /api/v1/learning-profile` | Accepts a complete corrected answer set and creates a versioned snapshot |
| `GET /api/v1/learning-profile/history` | Lists this user's historical snapshots |
| `DELETE /api/v1/learning-profile` | Deletes this user's profile and snapshots |

Statuses are `NOT_STARTED`, `IN_PROGRESS`, `COMPLETED`, `SKIPPED`, and `NEEDS_UPDATING`. The backend validates answer IDs and choice values and derives preferences deterministically. Completed profile context is supplied to the existing structured Gemini study-plan path. Wellness chat receives the preference summary only when assessment context is explicitly enabled; no raw journal text or clinical inference is included.
