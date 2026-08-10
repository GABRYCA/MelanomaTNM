# MelanomaTNM - Programmazione di Dispositivi Mobili


![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin)
![Compose](https://img.shields.io/badge/UI-Jetpack_Compose-4285F4?style=flat-square&logo=jetpackcompose)
![Firebase](https://img.shields.io/badge/Backend-Firebase_Firestore-FFCA28?style=flat-square&logo=firebase)

Progetto del corso di Programmazione di Dispositivi Mobili dell'Università degli Studi dell'Insubria F004 Varese 2025/2026.

Traccia MelanomaTNM (Progetto 4) personalizzata.

Migrato da Kotlin Android Nativo (con Jetpack Compose) a Kotlin Multiplatform (Per adattamento a possibile
progetto di **tesi** e rilascio effettivo)

Backend: Firebase - Firestore

---

## Gruppo
- **Gabriele Caretti** (Mat. 756564)
- **Riccardo Como** (Mat. 758697)

---

### Installazione:
- Per Android: Inserire il proprio `google-services.json` in `androidApp/src`.
- Per iOS: Da definire, in teoria basta mettere in `iosApp/iosApp` il file `GoogleService-info.plist` ma rimane da testare.
- Il nome del package è: `it.uninsubria.melanomatnm`, che può estendersi in it.uninsubria.melanomatnm.shared nel codice shared (commonMain).
- Cliccare "`sync`" nell'IDE quando richiesto, con `Gradle`.

### Releases
- `.github` contiene un workflow automatico di build tramite Github Actions. Per eseguire una build e release settare una versione tramite tag (per esempio: `git tag v1.0.2`) e poi fare il push (`git push origin v1.0.2`).

## Sviluppo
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
