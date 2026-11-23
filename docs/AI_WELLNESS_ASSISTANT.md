# CalmWeek — Phase 6: AI Wellness Assistant Documentation

This document details the architecture, safety protocols, Retrofit API contracts, Room database schema, and UI components for **CalmWeek Phase 6: AI Wellness Assistant**.

---

## 🤖 1. Feature Overview & Responsible AI Safety Protocol

### Purpose
CalmWeek AI is a supportive student wellness companion designed to help students reflect on emotions, navigate exam pressure, organize study routines, and discover relaxation techniques.

> [!IMPORTANT]
> **Safety & Non-Clinical Boundary:** CalmWeek AI is not a medical, psychiatric, or therapy application. It does not diagnose conditions, prescribe medication, or claim to provide clinical treatment.

### Crisis Safety Layer (`AISafetyEngine`)
- **Intent Monitoring:** Scans incoming messages for crisis or self-harm keywords (`suicide`, `end my life`, `hurt myself`, etc.).
- **Immediate Action:** When triggered, the assistant immediately provides crisis helpline resources (Call/Text **988**, Crisis Text Line **741741**, Emergency **911/112**) and encourages reaching out to a trusted counselor or loved one.

---

## 💬 2. Chat Interface & Features

1. **Header & Actions:**
   - Identity: **CalmWeek AI** ("Your supportive wellness companion").
   - Actions: **New Chat** (+), **Chat History** drawer, **Context Settings** dialog.
2. **Welcome Screen & Suggested Prompts:**
   - Displayed when starting a new chat: *"What's on your mind today?"*
   - 5 Quick Suggested Prompt Chips:
     - *"I'm feeling stressed about exams."*
     - *"Help me organize my study routine."*
     - *"I need a quick relaxation exercise."*
     - *"I'm struggling to stay motivated."*
     - *"Help me reflect on how my week is going."*
3. **Conversational Messages:**
   - User messages styled in primary container alignment (right).
   - Assistant responses styled in surface-variant alignment (left) with timestamps.
   - Animated typing / loading bubble (`CalmWeek AI is thinking...`).
4. **Message Composer:**
   - Multiline input field with send action and empty-state validation.

---

## 🔒 3. Personalized Context Consent Settings

Students can optionally grant consent (`ChatContextPreferences`) for the assistant to reference minimal, privacy-conscious wellness summaries:
- **Daily Mood Status:** References today's check-in mood label & intensity rating.
- **Stress Assessment Level:** References the latest self-reported stress score category.
- **Study Schedule Progress:** References completed vs total task counts for today.

*Journal entries or private notes are never transmitted.*

---

## 🌐 4. API Contract & Offline Fallback Gateway

### REST API Endpoints (`AIApiService`)
- `POST /api/v1/ai/conversations` — Create new conversation.
- `GET /api/v1/ai/conversations` — List user's conversations.
- `GET /api/v1/ai/conversations/{id}/messages` — Fetch message history.
- `POST /api/v1/ai/conversations/{id}/messages` — Send message with optional context payload.
- `DELETE /api/v1/ai/conversations/{id}` — Delete conversation.

### Offline Gateway (`MockAIGateway`)
- If offline or server is unreachable, `ChatRepositoryImpl` seamlessly uses `MockAIGateway` + `AISafetyEngine` to deliver immediate, empathetic, non-clinical responses.

---

## 🗄️ 5. Room Database Schema & Migration v3 -> v4

### Table: `chat_conversations`
- `id` (TEXT, Primary Key)
- `userId` (TEXT)
- `title` (TEXT)
- `createdAt` (INTEGER)
- `updatedAt` (INTEGER)

### Table: `chat_messages`
- `id` (TEXT, Primary Key)
- `conversationId` (TEXT, Foreign Key -> `chat_conversations.id`, CASCADE delete)
- `userId` (TEXT)
- `role` (TEXT: `user`, `assistant`, `system`)
- `content` (TEXT)
- `createdAt` (INTEGER)
- `isError` (INTEGER)

### Migration
- Implemented `MIGRATION_3_4` creating `chat_conversations` and `chat_messages` tables and indices without data loss.

---

## 🔄 6. Architecture

```text
Compose UI (ChatScreen / HistorySheet / ContextSettingsSheet)
       ↓
   ChatViewModel
       ↓
Use Cases (SendMessageUseCase, GetChatMessagesUseCase, CreateConversationUseCase)
       ↓
AISafetyEngine & ChatContextBuilder
       ↓
  ChatRepositoryImpl
       ↓
┌───────────────────────┬────────────────────────┐
│  AIApiService (REST)  │  MockAIGateway         │
└───────────────────────┴────────────────────────┘
       ↓
  ChatDao & Room Database (v4)
```

---

## 🧪 7. Testing Instructions

### Automated Unit Tests
```bash
./gradlew testDebugUnitTest
```
- `AISafetyEngineTest`: Validates crisis keyword detection, non-clinical helpline responses, and student study guidance.
- `TimerCalculatorTest`: Tests study timer state calculations.
- `ScoringAndRecommendationEngineTest`: Tests stress assessment scoring.
- `MoodUseCaseTest`: Tests mood tracking.
- `AuthValidationTest` & `AuthViewModelTest`: Tests authentication and session management.

---

## 📋 8. Definition of Done Checklist

- [x] AI Assistant welcome screen with 5 suggested prompts.
- [x] Conversational chat UI with message composer and multiline support.
- [x] Typing & loading indicators.
- [x] Conversation creation, history sheet, and conversation deletion.
- [x] Retrofit API service (`AIApiService`) and DTOs.
- [x] `AISafetyEngine` for crisis detection and non-clinical boundaries.
- [x] Optional personalized context consent settings.
- [x] Offline fallback AI gateway (`MockAIGateway`).
- [x] Room migration v3 -> v4 (`chat_conversations`, `chat_messages`).
- [x] Unit tests passing (27/27 passed).
- [x] Documentation (`docs/AI_WELLNESS_ASSISTANT.md`).
- [x] Debug build successful.
