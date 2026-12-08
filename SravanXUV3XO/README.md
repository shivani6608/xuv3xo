# Sravan's XUV3XO

An offline Android vehicle-ownership application. **Phase 1 is in progress:** a vehicle profile, onboarding and dashboard foundation. Fuel, maintenance, expenses, trips, reminders, assistant, documents, local backup and restore are not implemented.

## Requirements and build

- Android Studio with JDK 17
- Android SDK Platform 35 and Android SDK Build Tools
- Android 8.0 (API 26) or newer for running the app
- Network access on the build machine to download Gradle and build dependencies; the app itself has no internet permission.

Open this directory in Android Studio and let it install/sync the required SDK components and dependencies. Alternatively, with a JDK 17 and Android SDK configured, run `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`. Connect an Android device or start an emulator, then run `.\gradlew.bat :app:connectedDebugAndroidTest` for the Room persistence test.

## Manual check

1. Launch the app and confirm setup does not pre-fill registration, purchase date or odometer.
2. Try an empty or negative odometer and an invalid date; verify a helpful error. Save with a valid odometer and optional details.
3. Relaunch the app and verify the profile persists. Edit it from the dashboard, save and relaunch again.
4. Confirm the dashboard shows the saved odometer and no invented mileage or expenses.

## Design and data

Compose screens obtain immutable state from a Hilt-injected ViewModel. The ViewModel uses a domain repository and input validator; a Room repository implements persistence. The single vehicle profile is stored in a version 1 Room database. Purchase dates are stored at UTC midnight as epoch milliseconds, and odometer readings as whole kilometres. Future schema changes require explicit Room migrations; destructive migration is not enabled.

The app requests no network or location permissions. Android automatic backup is disabled: a user-controlled local backup/restore feature is planned but **not yet available**. Uninstalling or clearing app data therefore removes the profile. Keep external records until backup and restore are implemented.
