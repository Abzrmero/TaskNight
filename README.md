# TaskNight

TaskNight is an Android task planner for preparing the next day and reflecting on it in the evening. The source includes onboarding, a dashboard, daily planning, task completion, an evening log, a calendar-based history and settings.

## Technical overview

- Kotlin and Jetpack Compose for the Android interface.
- Hilt dependency injection and separate data, domain and presentation packages.
- Firebase Authentication and Firestore for signed-in profiles, tasks and reflections.
- Android DataStore for preferences and guest tasks. Guest mode does not support saving daily reflections.

This is a learning project with AI-assisted maintenance updates. The original project history is preserved.

## Run locally

1. Install Android Studio with JDK 21, Android SDK API 36 with minor API level 1 (as specified in the app's Gradle configuration) and an emulator or device running Android 8.0 (API 26) or newer.
2. Create your own Firebase test project. Register an Android app with package name `com.example.tasknight`, enable email/password Authentication, and create a Firestore database.
3. Download your own Firebase Android configuration as `app/google-services.json`. The checked-in `app/google-services.example.json` is only a placeholder and will not connect to a working Firebase project. The actual configuration is ignored by Git.
4. Review `firestore.rules` and apply the owner-only rules to the test project before storing any user data. Do not enable public read or write access. These proposed rules have not been verified against the Firebase emulator or deployed.
5. Open the project in Android Studio, sync Gradle, and run the app using a test account or guest mode. Alternatively:

```bash
bash gradlew testDebugUnitTest
bash gradlew assembleDebug
```

Use `gradlew.bat` on Windows.

## Verification and limitations

The repository contains targeted local regression tests for consecutive-day streaks and guest task migration, plus the original example tests. The targeted tests passed on a standalone JVM with Kotlin serialization (9 tests). Gradle configured the project on JDK 21, but `testDebugUnitTest` and `assembleDebug` could not run because the Android SDK was unavailable. An Android emulator and Firebase backend were not accessed, configured or deployed. The included Android CI workflow uses the preinstalled Android 36.1 SDK and JDK 21 on the standard GitHub Ubuntu 24.04 runner, with placeholder configuration only. Its first hosted run remains unverified.

The maintenance pass also prevents old account observers from updating the dashboard, clears stale selected account state, fixes the handling of missing default fields during guest task migration, and avoids reporting success when cloud data or account deletion fails. These Android and Firebase interactions still require device/emulator testing.

Before use with real data, verify sign-up, sign-in, guest mode, guest-to-account migration, account deletion and cross-account Firestore isolation. The existing account/data deletion flows need end-to-end verification; do not treat them as a tested guarantee of erasure. Avoid entering private reflections into a development backend.
