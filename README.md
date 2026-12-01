# CalmWeek — Student Wellness & Exam-Stress Management

**CalmWeek** is an Android application designed for student mental wellness, mindfulness, and exam-stress management.

---

## 🌟 Project Overview

CalmWeek provides students with a holistic toolkit to navigate exam stress, balance academic workloads, monitor emotional well-being, and practice mindfulness. The project follows modern Android development standards, Clean Architecture, and Material 3 design principles.

---

## 🛠 Technology Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose with Material 3 (`material3`)
- **Navigation:** Navigation Compose (`androidx.navigation:navigation-compose`)
- **Architecture:** MVVM + Repository Pattern + Unidirectional Data Flow (UDF)
- **Dependency Injection:** Dagger Hilt (`hilt-android`, KSP processing)
- **Asynchronous & Reactive State:** Kotlin Coroutines & `StateFlow`
- **Networking Foundation:** Retrofit + OkHttp + Kotlinx Serialization
- **Local Persistence Foundation:** Room Database + DataStore Preferences
- **Image Loading:** Coil for Compose
- **Testing:** JUnit, Kotlin Coroutines Test, Compose UI Testing

---

## 🏗 Architecture Overview

CalmWeek is organized following **Clean Architecture** principles separated into four clear layers:

```
app/src/main/java/com/example/mindbridgeapp/
├── core/               # Common utilities, design system theme, navigation, DI modules
│   ├── common/         # Result wrapper, DispatcherProvider abstractions
│   ├── designsystem/   # Material 3 colors, typography, themes, top bars
│   ├── di/             # Hilt modules (AppModule, DatabaseModule, NetworkModule)
│   └── navigation/     # ScreenRoute sealed hierarchy, CalmWeekNavHost
├── data/               # Data layer implementation
│   ├── local/          # DataStore & Room data sources
│   ├── remote/         # Retrofit services & API DTOs
│   └── repository/     # Repository implementation classes
├── domain/             # Domain layer (Business rules & entities)
│   ├── model/          # Pure Kotlin domain data models
│   ├── repository/     # Repository interfaces
│   └── usecase/        # Independent business use cases
└── feature/            # UI Features & ViewModels
    ├── onboarding/
    ├── auth/
    ├── home/           # Foundation Home screen & ViewModel
    ├── mood/
    ├── assessment/
    ├── planner/
    ├── chatbot/
    ├── relaxation/
    ├── insights/
    └── profile/
```

---

## 📋 Architectural Rules & Conventions

1. **Clean UI Layer:** Composables must remain purely declarative and contain no direct business logic.
2. **Immutable UI State:** ViewModels expose immutable `StateFlow` UI states collected safely with `collectAsStateWithLifecycle()`.
3. **Repository Abstraction:** Data layer repositories implement domain interfaces to encapsulate data sources.
4. **Android-Independent Domain:** Domain entities and use cases contain no dependencies on Android framework classes.
5. **Dependency Injection:** Every major dependency is provided via Dagger Hilt modules.

---

## ⚙️ Prerequisites & Build Instructions

### Prerequisites
- **Android Studio:** Ladybug (2024.2.1) or newer
- **JDK:** Java 11 or higher
- **Android SDK:** Compile SDK 37, Min SDK 24

### Build & Run
```bash
# Build Debug APK
./gradlew assembleDebug

# Run Unit Tests
./gradlew testDebugUnitTest
```

---

## 🤝 Team Collaboration Conventions

- Follow Kotlin official code style.
- Maintain edge-to-edge support for all Compose screens.
- Do not commit secrets, API keys, or local configuration (`local.properties`).
