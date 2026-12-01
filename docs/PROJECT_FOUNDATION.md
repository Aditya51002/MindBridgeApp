# CalmWeek — Phase 0: Project Foundation Document

## 1. Project Overview & Identity
- **Application Name:** CalmWeek
- **Description:** A student wellness and exam-stress management application.
- **Package Name:** `com.example.mindbridgeapp`
- **Application Class:** `CalmWeekApplication` (`@HiltAndroidApp`)

---

## 2. Technology Stack & Dependencies

| Category | Technology / Library | Version | Purpose |
| :--- | :--- | :--- | :--- |
| **Language & Platform** | Kotlin | `2.2.10` | Core Programming Language |
| **Build System** | AGP / Gradle | `9.3.3` | Build System & Catalog |
| **UI Framework** | Jetpack Compose | BOM `2026.02.01` | Declarative UI Toolkit |
| **Design System** | Material 3 | `1.3.1` | UI Design Components |
| **Navigation** | Navigation Compose | `2.8.8` | App Screen Routing |
| **Dependency Injection** | Dagger Hilt + KSP | `2.60.1` / `2.1.20-1.0.31` | Inversion of Control & DI |
| **Concurrency & Flow** | Coroutines & Flow | `1.10.1` | Asynchronous operations & UI State |
| **Networking** | Retrofit + OkHttp + Serialization | `2.11.0` / `4.12.0` / `1.8.0` | Backend API communication foundation |
| **Local Persistence** | Room + DataStore | `2.6.1` / `1.1.2` | Local DB & preferences storage |
| **Image Loading** | Coil for Compose | `2.7.0` | Image rendering |
| **Testing** | JUnit + Coroutines Test | `4.13.2` / `1.10.1` | Unit testing |

---

## 3. Package Structure

```text
com.example.mindbridgeapp
├── CalmWeekApplication.kt
├── MainActivity.kt
├── core
│   ├── common
│   │   ├── DispatcherProvider.kt
│   │   └── Result.kt
│   ├── designsystem
│   │   ├── components
│   │   │   └── CalmWeekTopAppBar.kt
│   │   └── theme
│   │       ├── Color.kt
│   │       ├── Theme.kt
│   │       └── Type.kt
│   ├── di
│   │   ├── AppModule.kt
│   │   ├── DatabaseModule.kt
│   │   └── NetworkModule.kt
│   └── navigation
│       ├── CalmWeekNavHost.kt
│       └── ScreenRoute.kt
├── data
│   └── repository
│       └── WellnessRepositoryImpl.kt
├── domain
│   ├── di
│   │   └── DomainModule.kt
│   ├── model
│   │   └── StudentWellnessStatus.kt
│   ├── repository
│   │   └── WellnessRepository.kt
│   └── usecase
│       └── GetWellnessStatusUseCase.kt
└── feature
    ├── assessment
    ├── auth
    ├── chatbot
    ├── home
    │   ├── HomeScreen.kt
    │   ├── HomeUiState.kt
    │   └── HomeViewModel.kt
    ├── insights
    ├── mood
    ├── onboarding
    ├── planner
    ├── profile
    └── relaxation
```

---

## 4. Architecture Decisions

1. **Clean Architecture with Feature Packaging:** Source code is segmented into `core`, `data`, `domain`, and `feature` layers.
2. **MVVM & Unidirectional Data Flow (UDF):** ViewModels process domain use cases and emit immutable `StateFlow` states.
3. **Repository Pattern:** Domain defines repository interfaces; `data` layer provides implementations injected via Hilt.
4. **Dispatcher Abstraction:** `DispatcherProvider` enables seamless unit testing of coroutine dispatchers.

---

## 5. Centralized Navigation Setup

Navigation is managed via `CalmWeekNavHost` and `ScreenRoute`.

### Prepared Routes
- `Splash` (`splash`)
- `Onboarding` (`onboarding`)
- `Login` (`login`)
- `Register` (`register`)
- `Home` (`home`)
- `Insights` (`insights`)
- `AISupport` (`ai_support`)
- `Profile` (`profile`)

---

## 6. Build Instructions & Verification Results

### Build Verification
- **Debug Build:** `./gradlew assembleDebug` (Status: SUCCESS)
- **Unit Tests:** `./gradlew testDebugUnitTest` (Status: SUCCESS, 2 tests passed)

---

## 7. Known Limitations & Next Recommended Phase

### Limitations in Phase 0
- No backend endpoint integrations have been executed yet (Networking stack configured only).
- No Room entities or DB tables created yet (Database stack configured only).
- Non-home feature screens exist as route definitions ready for Phase 1+.

### Next Implementation Phase: Phase 1 (Onboarding, Authentication & Core Design System)
- Implement full Material 3 custom typography and design system components.
- Build Onboarding flow and student authentication screens (Login / Register / Profile).
