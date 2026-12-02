<p align="center">
  <img src="shared/src/commonMain/composeResources/drawable/spendwise_logo.png" alt="SpendWise logo" width="112" />
</p>

<h1 align="center">SpendWise</h1>

<p align="center">A simple, offline-first expense tracker for Android and iOS.</p>

SpendWise is built with Kotlin Multiplatform and Compose Multiplatform. The Android and iOS apps share the expense tracking interface and core logic, with small platform-specific storage and date-formatting implementations.

## App preview

<p align="center">
  <img src="docs/screenshots/spendwise-home-ios.png" alt="SpendWise home screen on iOS showing the monthly budget and empty expenses state" width="360" />
</p>

*SpendWise running on the iPhone simulator.*

## Features

- Set a monthly budget and track spending against it.
- Browse the current month and previous months.
- Add expenses with an amount, category, date, and optional note.
- Review expenses by category and date.
- Swipe an expense left to move it to **Recently deleted**. Restore it for up to 30 days or delete it permanently.
- Swipe an expense right to archive it. Archived expenses remain included in monthly totals and can be restored.
- Open Overview, Archive, and Recently deleted from the side navigation drawer.
- Use the app without an account or network connection.

## Project structure

| Path | Responsibility |
| --- | --- |
| `shared/src/commonMain` | Shared Compose UI, expense models, repository, policy, and resources |
| `shared/src/androidMain` | Android storage and platform date formatting |
| `shared/src/iosMain` | iOS storage and platform date formatting |
| `androidApp` | Android application entry point, manifest, and launcher assets |
| `iosApp` | Xcode project and SwiftUI entry point hosting the shared screen |
| `gradle/libs.versions.toml` | Central plugin and dependency versions |

## Local data and privacy

Expenses, budgets, archive entries, and recently deleted entries are stored locally on the device. Android uses private `SharedPreferences`; iOS uses `NSUserDefaults`. SpendWise does not require an account and does not send this data to a server.

## Technology

- Kotlin and Kotlin Multiplatform
- Compose Multiplatform and Material 3
- Android application module and an Xcode iOS application target
- Gradle version catalog for dependency and plugin versions

## Run the app

### Android

Open the repository root in Android Studio, wait for Gradle sync, select an emulator or connected device, and run the `androidApp` configuration. To build a debug APK from the command line:

```bash
./gradlew :androidApp:assembleDebug
```

### iOS

Open `iosApp/iosApp.xcodeproj` in Xcode, select the `iosApp` scheme and an iOS simulator or device, then run. Xcode is required for the iOS app.

## Version configuration

Plugin and library versions are maintained in `gradle/libs.versions.toml`. The Gradle wrapper version is maintained in `gradle/wrapper/gradle-wrapper.properties`.
