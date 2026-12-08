# Sravan's XUV3XO

An offline Android vehicle-ownership application. The vehicle profile and Phase 2 fuel module are implemented; build and device validation are still required. Maintenance, general expenses, trips, reminders, assistant, documents, local backup and restore are not implemented.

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
5. Open **Fuel and mileage**. Add full tanks at 1,000 km (35 L) and 1,420 km (30 L): mileage should be 14 km/L. If a partial refill is added between them, its litres and cost must be included in the interval.
6. Try an invalid odometer, edit and delete a record, and restart the app. Confirm history and monthly totals persist and recalculate correctly.

## Design and data

Compose screens obtain immutable state from Hilt-injected ViewModels. ViewModels use domain repositories and validators; Room repositories implement persistence. Version 2 of the database adds fuel records using a non-destructive migration from version 1. Dates are stored at UTC midnight as epoch milliseconds, odometer readings as whole kilometres, fuel quantities as millilitres, and money as integer paise. Future schema changes require explicit Room migrations; destructive migration is not enabled.

Fuel entries are ordered by date and odometer, with strictly increasing odometer readings. Same-day entries are ordered by odometer. The dashboard displays the greater of the manually entered profile odometer and the latest fuel reading; changing or deleting a fuel record can therefore change this displayed value. Full-tank measurements include every refill after the starting full tank up to and including the next full tank. Average mileage is the total measured distance divided by total fuel in measured intervals. Fuel cost per kilometre covers only the latest measured interval, not all ownership expenses.

The app requests no network or location permissions. Android automatic backup is disabled: a user-controlled local backup/restore feature is planned but **not yet available**. Uninstalling or clearing app data therefore removes the profile. Keep external records until backup and restore are implemented.
