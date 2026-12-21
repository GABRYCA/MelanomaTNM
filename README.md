# MelanomaTNM - Mobile Development

**English**, [Italiano](README.it.md)

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin)
![Compose](https://img.shields.io/badge/UI-Jetpack_Compose-4285F4?style=flat-square&logo=jetpackcompose)
![Firebase](https://img.shields.io/badge/Backend-Firebase_Firestore-FFCA28?style=flat-square&logo=firebase)

Course project for Mobile Development at Università degli Studi dell'Insubria, F004, Varese, Italy, 2025/2026.

Customized MelanomaTNM project brief (Project 4).

Migrated from native Kotlin Android (with Jetpack Compose) to Kotlin Multiplatform (adapted for a potential **thesis** project and actual release).

Backend: Firebase - Firestore

## Preview

<p align="center">
    <img src="prototipo/screenshots/homepage.png" width="230" alt="Homepage" />
    <img src="prototipo/screenshots/homepage_2.png" width="230" alt="Homepage_2" />
    <img src="prototipo/screenshots/patients.png" width="230" alt="Patients" />
    <img src="prototipo/screenshots/patients_diagnosis.png" width="230" alt="Patients_Diagnosis" />
</p>

## Team
- **Gabriele Caretti** (Student ID: 756564)
- **Riccardo Como** (Student ID: 758697)

---

### Installation:
- For Android: Place your `google-services.json` file in `androidApp/src`.
- For iOS: TBD; in theory, placing `GoogleService-info.plist` in `iosApp/iosApp` should be enough, though it still needs to be tested.
- The package name is: `it.uninsubria.melanomatnm`, which can extend to `it.uninsubria.melanomatnm.shared` in shared code (`commonMain`).
- Click "`sync`" in the IDE when prompted by `Gradle`.

### Releases
- `.github` contains an automated build workflow powered by GitHub Actions. To trigger a build and release, set a version using a tag (for example: `git tag v1.0.2`) and push it (`git push origin v1.0.2`).

## Development
---

* [/iosApp](./iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This also includes SwiftUI code.

* [/shared](./shared/src) is for code shared across Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./shared/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./shared/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./shared/src/jvmMain/kotlin)
    folder is the appropriate location.

### Running the apps

Use the run configurations provided by the run widget in the IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :androidApp:assembleDebug`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…
