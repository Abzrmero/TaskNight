# TaskNight

TaskNight is an Android task planner for preparing the next day and reflecting on it in the evening. The source includes onboarding, a dashboard, daily planning, task completion, an evening log, a calendar-based history and settings.

## Technical overview

- Kotlin and Jetpack Compose for the Android interface.
- Hilt dependency injection and separate data, domain and presentation packages.
- Firebase Authentication and Firestore for signed-in profiles, tasks and reflections.
- Android DataStore for preferences and guest tasks. Guest mode does not support saving daily reflections.

The original repository contains a single commit attributed to Abdi. That history has been preserved; it does not independently establish the complete authorship or team roles. This version includes AI-assisted documentation and small maintenance adjustments.

## Run locally

1. Install Android Studio with JDK 21, Android SDK API 36 with minor API level 1 (as specified in the app's Gradle configuration) and an emulator or device running Android 8.0 (API 26) or newer.
2. Create your own Firebase test project. Register an Android app with package name `com.example.tasknight`, enable email/password Authentication, and create a Firestore database.
3. Download your own Firebase Android configuration as `app/google-services.json`. The checked-in `app/google-services.example.json` is only a placeholder and will not connect to a working Firebase project. The actual configuration is ignored by Git.
4. Review `firestore.rules` and apply the owner-only rules to the test project before storing any user data. Do not enable public read or write access. These proposed rules have not been verified against the Firebase emulator or deployed.
5. Open the project in Android Studio, sync Gradle, and run the app using a test account or guest mode. Alternatively:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

Use `gradlew.bat` on Windows.

## Verification and limitations

The repository currently contains a sample local unit test and a sample instrumented test, not a comprehensive test suite. The maintenance environment could not build the project because Java and Android SDK tooling were unavailable. No Firebase backend was accessed, configured or deployed.

Before use with real data, verify sign-up, sign-in, guest mode, guest-to-account migration, account deletion and cross-account Firestore isolation. The existing account/data deletion flows need end-to-end verification; do not treat them as a tested guarantee of erasure. Avoid entering private reflections into a development backend.
