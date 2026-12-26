# TaskNight

TaskNight is an Android task planner for preparing the next day and reflecting on it in the evening. The source includes onboarding, a dashboard, daily planning, task completion, an evening log, a calendar-based history and settings.

## Technical overview

- Kotlin and Jetpack Compose for the Android interface.
- Hilt dependency injection and separate data, domain and presentation packages.
- Firebase Authentication and Firestore for signed-in profiles, tasks and reflections.
- Android DataStore for preferences and guest tasks. Guest mode supports task planning and completion; calendar history, full analytics and daily reflections require a registered account.

This is a learning project with AI-assisted maintenance updates. The original project history is preserved.

## Run locally

1. Install Android Studio with JDK 21, Android SDK API 36 with minor API level 1 (as specified in the app's Gradle configuration) and an emulator or device running Android 8.0 (API 26) or newer.
2. Create your own Firebase test project. Register an Android app with package name `com.example.tasknight`, enable email/password Authentication, and create a Firestore database.
3. For account features, download your own Firebase Android configuration as `app/google-services.json`. For an offline guest-only build, copy `app/google-services.example.json` to that location instead. The example is a placeholder and does not connect to a configured Firebase project. The actual configuration is ignored by Git.
4. If using a Firebase test project, review `firestore.rules` and apply the owner-only rules before storing any user data. Do not enable public read or write access. These proposed rules have not been verified against the Firebase emulator or deployed.
5. Open the project in Android Studio, sync Gradle, and run the app using a test account or guest mode. Alternatively:

```bash
bash gradlew testDebugUnitTest
bash gradlew assembleDebug
```

Use `gradlew.bat` on Windows.

## Verification

The Android project was built on Ubuntu using JDK 21, Android SDK 36.1 and build tools 36.0.0. Both `testDebugUnitTest` and `assembleDebug` completed successfully. All **12 unit tests passed**, covering consecutive-day streaks, guest task migration (including omitted serialization defaults), authentication state consumption and the original example test. The [Android CI workflow](https://github.com/Abzrmero/TaskNight/actions/workflows/android-ci.yml) runs the same unit tests and debug build against placeholder Firebase configuration.

A separate offline Android 8.0+ emulator (API 28, x86_64) exercised the actual app with synthetic data:

| Workflow | Observed result |
| --- | --- |
| First launch and completed onboarding | New app data shows onboarding; after onboarding and sign-out, relaunch opens authentication directly |
| Guest login and planner | Entered guest mode, saved a task and its reason for tomorrow; dashboard showed one planned task |
| Guest Save & Exit and return | Returned to authentication, then restored the saved task on guest re-entry |
| Upgrade form | Opened the actual form without showing a false success; blank name, email and password were rejected; Back returned to the unchanged guest dashboard |
| Next-day log | Advanced only the emulator clock one day and relaunched; the saved task appeared under today's focus with the correct reason |
| Task completion | Toggled completion; log and dashboard both showed 1/1 and 100%, with a one-day streak |
| History, reflection and settings | Account-only history and daily reflection remained gated; settings showed one day logged and one task done, and the light/dark toggle changed the interface |
| Guest Clear & Exit | Returned to authentication and a subsequent guest entry showed a clean dashboard |

The audit fixed stale authentication success events that previously caused false upgrade confirmation and returned signed-out users to the dashboard, repeated onboarding after sign-out, and guest form cancellation. The maintenance pass also prevents old account observers from updating the dashboard, clears stale selected account state, fixes missing default fields during guest task migration, and avoids reporting successful deletion when cloud data or account deletion fails.

## Limitations

This is a learning project, not a production service. The guest UI and local storage workflow were exercised on an offline emulator with placeholder configuration. Actual email sign-up/sign-in, guest task migration to a real account, signed-in history and reflections, account deletion, and cross-account Firestore isolation have **not** been tested against a configured Firebase backend or Firebase emulator. The owner-only rules are proposed, not deployed or verified. The calendar rollover was tested after a relaunch, not while the app stayed continuously open across midnight. Before using real data, test all of these paths with a separately configured test backend. Do not treat account deletion as a verified guarantee of erasure.
