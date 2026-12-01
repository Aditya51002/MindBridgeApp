# CalmWeek — Architecture & Development Guidelines

This document outlines the architectural standards and layer responsibilities for CalmWeek.

---

## 🏛 Layer Responsibilities

### 1. UI Layer (`feature/<feature_name>/`)
- **Composables:** Responsible purely for rendering state and passing user actions to ViewModel. Must not contain business logic.
- **State Collection:** Collect `StateFlow` safely using `collectAsStateWithLifecycle()`.
- **Navigation:** Centralized in `core/navigation/CalmWeekNavHost.kt`.

### 2. ViewModel Layer (`feature/<feature_name>/<Feature>ViewModel.kt`)
- Receives events from Composable UI.
- Calls Domain Use Cases.
- Maps domain results (`Result<T>`) into immutable UI state (`StateFlow<UiState>`).
- Annotated with `@HiltViewModel`.

### 3. Domain Layer (`domain/`)
- **Model (`domain/model/`):** Pure Kotlin data classes representing core domain entities. Independent of Android framework.
- **Repository Interface (`domain/repository/`):** Abstraction contracts defining data access methods.
- **Use Cases (`domain/usecase/`):** Single-responsibility business logic operations executing coroutine flows.

### 4. Data Layer (`data/`)
- **Local Source (`data/local/`):** Room DAOs, DataStore Preferences.
- **Remote Source (`data/remote/`):** Retrofit API endpoints and DTOs.
- **Repository Implementation (`data/repository/`):** Implements domain repository interfaces, coordinating local and remote data sources.

---

## 🔄 Dependency Injection & Hilt

All application dependencies are wired via Dagger Hilt:
- Core singleton providers reside in `core/di/` (`AppModule`, `DatabaseModule`, `NetworkModule`).
- Repository bindings reside in `domain/di/DomainModule.kt`.

---

## 🚦 How to Add Future Features

When creating a new feature module (e.g. `mood`):

1. **Domain Model:** Add models in `domain/model/`.
2. **Repository Contract:** Add methods to domain repositories or create a new contract in `domain/repository/`.
3. **Use Case:** Add business use cases in `domain/usecase/`.
4. **Data Layer:** Implement repository logic and data sources in `data/`.
5. **DI Binding:** Bind interface to implementation in `domain/di/DomainModule.kt` (or feature module).
6. **UI State & ViewModel:** Create `<Feature>UiState` and `<Feature>ViewModel` exposing `StateFlow`.
7. **Screen & Navigation:** Build `<Feature>Screen.kt` and declare the route in `ScreenRoute.kt` and `CalmWeekNavHost.kt`.
