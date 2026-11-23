# CalmWeek — Phase 2: Authentication & Navigation Documentation

This document details the architecture, session persistence, navigation graph, and security rules for **CalmWeek Phase 2: Authentication & Navigation**.

---

## 🔐 1. Authentication Architecture & Clean Layers

The authentication system is built on Clean Architecture (MVVM + Repository + Unidirectional Data Flow):

```text
feature/auth/
├── domain/
│   ├── model/
│   │   ├── User.kt                 # Pure domain user model
│   │   ├── AuthSession.kt          # Active session state
│   │   └── AuthResult.kt           # Success, Error, Loading state wrapper
│   ├── repository/
│   │   └── AuthRepository.kt       # Domain repository contract
│   └── usecase/
│       ├── ObserveAuthSessionUseCase.kt
│       ├── SetOnboardingCompletedUseCase.kt
│       ├── LoginUseCase.kt         # Email & password validation
│       ├── RegisterUseCase.kt      # Form & password matching validation
│       ├── RequestPasswordResetUseCase.kt
│       └── LogoutUseCase.kt
├── data/
│   ├── datasource/
│   │   └── AuthLocalDataSource.kt # DataStore preference storage
│   └── repository/
│       └── AuthRepositoryImpl.kt   # Local development auth repository
└── presentation/
    ├── splash/
    │   ├── SplashViewModel.kt
    │   └── SplashScreen.kt         # Branding & session-aware route selection
    ├── onboarding/
    │   └── OnboardingScreen.kt     # 3-page HorizontalPager
    ├── login/
    │   └── LoginScreen.kt          # Sign in UI & validation feedback
    ├── register/
    │   └── RegisterScreen.kt       # Registration & terms acceptance
    ├── forgotpassword/
    │   └── ForgotPasswordScreen.kt # Demo password reset
    └── AuthViewModel.kt            # Shared auth ViewModel
```

---

## 🧭 2. Navigation Graph & Protection Rules

Navigation is managed centrally via `CalmWeekNavHost` and `ScreenRoute`.

### Route Mapping & Session Navigation Rules
1. **Splash Screen (`ScreenRoute.Splash`)**:
   - Evaluates session state:
     - If onboarding NOT completed -> `ScreenRoute.Onboarding`
     - Else if NOT logged in -> `ScreenRoute.Login`
     - Else -> `ScreenRoute.Home`
   - Pops `Splash` from the back stack (`popUpTo(ScreenRoute.Splash.route) { inclusive = true }`).
2. **Onboarding (`ScreenRoute.Onboarding`)**:
   - 3-page pager ("Understand how you feel", "Make room for balance", "Small steps matter").
   - Tapping "Skip" or "Get Started" persists `onboarding_completed = true` in DataStore and navigates to `Login`.
3. **Login (`ScreenRoute.Login`)**:
   - Validates email and password fields.
   - On success -> Navigates to `Home` with `popUpTo(ScreenRoute.Login.route) { inclusive = true }`.
4. **Registration (`ScreenRoute.Register`)**:
   - Validates full name, email format, minimum 8-character password, password confirmation matching, and terms acceptance.
   - On success -> Navigates to `Home` with `popUpTo(ScreenRoute.Login.route) { inclusive = true }`.
5. **Forgot Password (`ScreenRoute.ForgotPassword`)**:
   - Validates email format and displays demo password reset instructions.
6. **Home (`ScreenRoute.Home`)**:
   - Protected destination showing personalized greeting (`"Welcome back, [Name]!"`).
   - Tapping **Log Out** clears session in DataStore and pops the entire back stack (`popUpTo(0) { inclusive = true }`), redirecting to `Login`.

---

## 💾 3. DataStore Session Persistence

Session data is stored in DataStore Preferences (`calmweek_preferences`):
- `onboarding_completed` (Boolean): Persistent flag preventing repeated onboarding.
- `session_user_id` (String)
- `session_user_name` (String)
- `session_user_email` (String)
- `session_auth_token` (String): Session token used for session restoration.
- `registered_users_db` (String): JSON list of local development accounts allowing newly registered users to log in across app restarts.

---

## ⚠️ 4. Local Development vs. Future Backend Auth

> [!NOTE]
> The current `AuthRepositoryImpl` is a **local development implementation** designed for frontend verification and offline demo usage. Password hashes are generated locally for demo validation.

### Point of Substitution for Future Retrofit Backend:
When connecting to a live backend, swap the Hilt binding in `DomainModule.kt`:

```kotlin
@Binds
@Singleton
abstract fun bindAuthRepository(
    impl: AuthRemoteRepositoryImpl // Replaces AuthRepositoryImpl
): AuthRepository
```

The domain models, use cases, ViewModels, and UI composables will remain 100% unchanged.

---

## 🧪 5. Testing Instructions

### Automated Unit Tests
```bash
./gradlew testDebugUnitTest
```
- `AuthValidationTest`: Tests validation rules (empty email, invalid email format, short password, mismatched passwords, unaccepted terms, valid demo login).
- `AuthViewModelTest`: Tests ViewModels handling login success/failure, registration, password reset, and logout callbacks.

### Manual Verification
1. Launch the app on a device or emulator.
2. Complete the 3-page Onboarding.
3. On the Login screen, click **Register**.
4. Enter Full Name, Email, Password (min 8 chars), Confirm Password, accept Terms, and click **Register Account**.
5. Observe transition to Home displaying `"Welcome back, [Your Name]!"`.
6. Click **Log Out** and press the system back button — verify that the app exits or remains on Login without reopening Home.
7. Re-enter the registered credentials on Login to test session restoration.
