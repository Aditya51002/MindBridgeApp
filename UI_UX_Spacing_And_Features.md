# MindBridge App - UI/UX Spacing and Features Documentation

This document outlines the core design system, spacing tokens, and an in-depth breakdown of the UI features, button interactions, and the User Experience (UX) flows across all feature modules in the MindBridge App.

## 1. Design System & UI Spacing

The app uses a bespoke, unified design system (`CalmWeek`) built on Jetpack Compose Material 3.

### Spacing Tokens (`CalmWeekSpacing`)
Spacing across the application is strictly governed by the `CalmWeekSpacing` tokens to ensure consistency. Do not use hardcoded `dp` values outside of these established tokens:
- **extraSmall (4.dp):** Used for minimal spacing, such as separating tight icon-and-text pairs or minor list items.
- **small (8.dp):** Standard spacing between closely related elements (e.g., text fields and their immediate helper text).
- **mediumSmall (12.dp):** Intermediate padding, often used inside smaller cards or input field paddings.
- **medium (16.dp):** The standard screen edge padding and default gap between moderately related vertical elements.
- **mediumLarge (20.dp):** Enhanced spacing for breathing room inside larger cards or bottom sheets.
- **large (24.dp):** Prominent structural spacing, such as the outer padding of scrollable screen containers (e.g., used in `LoginScreen`).
- **extraLarge (32.dp):** Used to separate major distinct UI blocks (e.g., spacing above the main CTA button).
- **section (40.dp):** Separates entirely different conceptual sections on a single scrolling page.
- **majorSection (48.dp):** The largest gap, used for top-level heroic spacing (e.g., between a hero image and the start of the content).

### Core Components
- **Buttons:**
  - `CalmWeekPrimaryButton`: Used for the primary Call-To-Action (CTA) on a screen.
  - `CalmWeekSecondaryButton` & `CalmWeekOutlinedButton`: Used for secondary, less prominent actions.
  - `CalmWeekIconButton`: Used for icon-only actions (e.g., in TopAppBars).
- **Inputs:** `CalmWeekTextField`, `CalmWeekPasswordField`, `CalmWeekSearchField`, `CalmWeekMultilineTextField`.
- **Feedback:** `CalmWeekLoadingIndicator`, `CalmWeekErrorState`, `SyncStatusBadge`.

---

## 2. Feature Modules Breakdown

### A. Auth Module (`feature/auth`)
Handles user identity, onboarding, and secure credential storage.
- **UI Features & Buttons:**
  - **"Sign In" Button:** Validates the email/password fields. On success, either prompts the user to save credentials locally or immediately routes to Home.
  - **"Forgot Password?" Text Button:** Navigates the user to the password recovery flow.
  - **"Register" / "Next" Buttons:** Submits new user data to `RegisterUseCase`, driving the user through registration and onboarding.
  - **"Save credentials" (Dialog):** Allows persisting the user's login locally for offline access or biometric prompt next time.
- **UX Experience & Flows:**
  - **Validation & Error Handling:** Real-time feedback is provided for invalid inputs (e.g., password complexity, malformed emails) to prevent frustrating form submissions. Server errors are surfaced smoothly using `CalmWeekErrorState` components.
  - **Loading States:** `CalmWeekPrimaryButton` supports an intrinsic loading state (`isLoading`), ensuring users know their authentication request is in progress and preventing double-clicks.
  - **Offline Resilience:** If credentials are saved, users can seamlessly bypass the login screen when offline, ensuring immediate access to local data.

### B. Home Module (`feature/home`)
The central dashboard giving an overview of the user's daily status.
- **UI Features & Buttons:**
  - **Notifications / Profile Icons:** Opens respective settings and alerts from the Top App Bar.
  - **Sync Status Badge:** Displays current offline/online sync state (hidden if fully online).
  - **Start Study Session:** Triggered from today's planner tasks. Routes the user to the active focus timer.
  - **Mood Check-in Button:** Opens the `MoodCheckInSheet` directly from the dashboard.
- **UX Experience & Flows:**
  - **Glanceability:** The dashboard is designed to provide maximum information (today's tasks, latest assessment, mood trends) without requiring scrolling, allowing the user to orient themselves instantly.
  - **State Transparency:** The `SyncStatusBadge` gives the user peace of mind by transparently showing if their data is syncing or if they are in offline mode, managing expectations regarding data persistence.
  - **Quick Actions:** High-frequency actions (like mood tracking) are surfaced top-level to drastically reduce friction.

### C. Mood Module (`feature/mood`)
Allows users to track their daily emotional well-being.
- **UI Features & Buttons:**
  - **Mood Option Selectors (Icons/Tiles):** Sets the core emotion (e.g., Happy, Stressed, Neutral).
  - **Intensity Slider / Selector:** Fine-tunes the weight of the mood.
  - **"Save Check-in" Button:** Submits the mood, intensity, and optional text notes to the local database, syncing it to the cloud when available.
- **UX Experience & Flows:**
  - **Frictionless Entry:** Uses a Bottom Sheet (`MoodCheckInSheet`) rather than a full-screen navigation route. This keeps the user in their current context (e.g., Home) and makes check-ins feel lightweight and non-disruptive.
  - **Visual Resonance:** Mood selections trigger color and iconographic changes that visually reflect the chosen state, providing an empathetic UI response.
  - **Immediate Feedback:** Upon saving, a `CalmWeekSuccessMessage` or immediate chart update reassures the user that their entry was recorded.

### D. Assessment Module (`feature/assessment`)
Conducts psychological/wellness questionnaires.
- **UI Features & Buttons:**
  - **"Start / Submit Assessment" Buttons:** Drive the beginning and end of the questionnaire.
  - **Option Buttons:** Selects an answer for the current question.
  - **"Next" / "Previous" Buttons:** Navigates between questions.
- **UX Experience & Flows:**
  - **Guided Progress:** A clear progress indicator prevents survey fatigue by letting the user know exactly how many questions remain.
  - **Forgiving Navigation:** Users can freely go back and change previous answers without losing state, ensuring accuracy and reducing anxiety about making mistakes.
  - **Empathetic Results:** Final scores and recommendations are presented constructively, avoiding alarming language and focusing on actionable wellness steps rather than diagnoses.

### E. Chatbot Module (`feature/chatbot`)
An AI-powered assistant for students to discuss study plans or manage stress.
- **UI Features & Buttons:**
  - **Send Button:** Dispatches the user's text to the AI gateway.
  - **Settings / History Icon Buttons:** Adjust AI personality/context or resume past chats.
- **UX Experience & Flows:**
  - **Conversational Continuity:** Retains context from previous messages to make interactions feel natural and continuous rather than transactional.
  - **Latency Management:** Uses typing indicators (loading states) to communicate that the AI is processing, masking network or inference latency.
  - **Context Switching:** Users can easily tune the AI’s focus via the Settings Sheet (e.g., switching from "Study Planner" to "Stress Relief") without needing to restart the app or jump screens.

### F. Planner & Journal Modules (`feature/planner` & `feature/journal`)
- **UI Features & Buttons:**
  - **Task Checkboxes/Buttons:** Toggles task status (e.g., To Do, In Progress, Done).
  - **"Add Task" / "New Entry" Buttons:** Open inputs for new tasks or journal entries.
- **UX Experience & Flows:**
  - **Optimistic UI:** When checking off a task, the UI updates immediately, providing instant gratification and a sense of accomplishment. Background sync handles the database update silently.
  - **Cathartic Output:** The Journal provides an uninterrupted, distraction-free text area suitable for long-form reflection, making the journaling process feel therapeutic.

---
*Note: This documentation reflects UI/UX Phase One. As new Compose elements are added or spacing parameters tweaked, please update the `CalmWeekSpacing` and this reference document accordingly.*
