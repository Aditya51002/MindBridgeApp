# Personal Learning Profile

## Architecture

The learning profile is separate from the existing 10-question exam stress assessment. The Node.js backend owns the versioned `learning-profile-v1` question definition, validates all answer identifiers and selected choices, and deterministically maps self-reported answers to preferences. Android calls the authenticated Node API; it does not connect to MongoDB or the Python service.

The backend stores one `LearningProfile` per authenticated user, including current answers, completion status, current preferences, and the original first-completion baseline. `LearningProfileSnapshot` stores versioned history. The profile's unique user index and snapshot's unique `{ userId, profileVersion }` index enforce user and version boundaries. Repeating an unchanged completed submission does not create another snapshot.

## Android

The optional guided flow is available from **Profile & Settings → Learning Profile**. It has a separate intro, one question per step, section and overall progress, single/multiple choice, an optional Q5 “Something else” field, review, summary, edit, skip, and delete confirmation. The app does not force the assessment during authentication or block app access. Partial answers are debounced to the backend and flushed before leaving the assessment; opening the feature again restores saved answers.

The assessment uses existing Material 3 theme, typography, shared buttons/cards, and authenticated Retrofit configuration. No mock or local-profile fallback is used if the API is unavailable.

## API

All endpoints require the user's bearer token:

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/v1/learning-assessment` | Get current version, categories, questions, choices, and selection metadata |
| GET | `/api/v1/learning-assessment/status` | Get status and completion percentage |
| PUT | `/api/v1/learning-assessment/draft` | Merge validated partial answers |
| POST | `/api/v1/learning-assessment/skip` | Save an optional skip |
| POST | `/api/v1/learning-assessment/submit` | Validate complete answers and generate preferences |
| GET | `/api/v1/learning-profile` | Get answers, baseline, current preferences, and status |
| PATCH | `/api/v1/learning-profile` | Save corrected answers as a new version |
| GET | `/api/v1/learning-profile/history` | Get the authenticated user's snapshots |
| DELETE | `/api/v1/learning-profile` | Delete the authenticated user's profile and snapshots |

Answer shape: `{ "answers": { "q1": { "selected": "25-45" }, "q2": { "selected": ["phone", "noise"] }, "q5": { "selected": "other", "otherText": "..." } } }`. Status values include `NOT_STARTED`, `IN_PROGRESS`, `COMPLETED`, `SKIPPED`, and `NEEDS_UPDATING`.

## Profile generation and AI use

Profile mapping is deterministic; no LLM creates or diagnoses traits. Preferences are self-reported, editable, and remain distinct from observed study activity. The first completed profile is preserved as the baseline; subsequent retakes or edits update current preferences and create a snapshot.

The structured Gemini study-plan path receives only a validated, bounded completed profile and is instructed to respect current availability and explain relevant personalization in the summary. Wellness AI receives profile preferences only when the authenticated user explicitly enables assessment context; the existing Python Wellness and Study Planner prompts remain separate. Raw journal entries are not included through this integration.

## Privacy and known constraints

Every profile query, edit, history read, and deletion is scoped to the authenticated user ID. No parent/guardian profile-sharing route was added, and parent access is not enabled by this feature. Account age, guardian-consent, and jurisdiction-specific retention workflows are not present in the inspected app/backend, so this implementation does not claim to satisfy those requirements; resolve them before deployment to child users. Delete currently removes the user's profile and snapshots immediately; confirm this aligns with the product's retention policy.

The flow requires a backend connection; it does not queue profile changes offline. Skipping remains optional and does not trigger a recurring onboarding prompt. Profile settings remains the place to resume or update it.

## Verification

- Backend: `cd MindBridgeAppBackend && npm test -- --runInBand`
- Android unit tests: `cd MindBridgeApp && ./gradlew :app:testDebugUnitTest`
- Compose rendering tests require a connected Android device/emulator: `./gradlew :app:connectedDebugAndroidTest`
- Python pipeline test: `cd MindBridgeAppBackend/MindBridgeAI && python -m unittest tests/test_conversation_pipelines.py`

The Python test could not be run in the current environment because the Python AI dependencies (including `tiktoken`) are not installed. No dependency installation or service deployment was performed.
