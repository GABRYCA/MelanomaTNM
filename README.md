# MelanomaTNM - Programmazione di Dispositivi Mobili


![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin)
![Compose](https://img.shields.io/badge/UI-Jetpack_Compose-4285F4?style=flat-square&logo=jetpackcompose)
![Firebase](https://img.shields.io/badge/Backend-Firebase_Firestore-FFCA28?style=flat-square&logo=firebase)

Progetto del corso di Programmazione di Dispositivi Mobili dell'Università degli Studi dell'Insubria F004 Varese 2025/2026.

Traccia MelanomaTNM (Progetto 4) personalizzata.

---

## Gruppo
- **Gabriele Caretti** (Mat. 756564)
- **Riccardo Como** (Mat. 758697)

---

## Struttura
- `/docs` contiene la traccia e le features in più richieste.
- `/prototipo` contiene un progetto [Figma](https://www.figma.com/design/Oh6C6VAxA1zgTa3y9gWweL/Progetto?node-id=0-1&t=gXFQT9GdLFGqEUzq-1) e degli screenshot dell'app.
- `/app` segue la struttura standard, ma necessità di un file `google-services.json` valido per il supporto a Firebase (Firestore). In caso si voglia anche firmare l'app per utilizzare il Workflow di build Github Actions, bisogna creare un `keystore.jks`. Inoltre sarebbe bene settare le variabili d'ambiente in `Settings -> Secrets and variables -> Actions`, cliccare su `New repository secret` e creare:
   - `GOOGLE_SERVICES_JSON_BASE64`: Il file `google-services.json` convertito in BASE64.
   - `KEYSTORE_BASE64`: Il `keystore.jks` convertito in BASE64.
   - `KEYSTORE_PASSWORD`: La password del Keystore creato.
   - `KEY_ALIAS`: L'alias scelta durante la creazione del keystore.
   - `KEY_PASSWORD`: La passowrd della `KEY_ALIAS` impostata.
      - Per convertire su Windows (Con Powershell) un file in BASE64 si può usare: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("nomefile_con_estensione")) | clip`, che sarà automaticamente salvato negli appunti (incollabile `CTRL-V` senza spazi o errori).
- `.github` contiene un workflow automatico di build tramite Github Actions. Per eseguire una build e release settare una versione tramite tag (per esempio: `git tag v1.0.2`) e poi fare il push (`git push origin v1.0.2`).
- Nelle `Releases` di Github ci saranno delle build, altrimenti se svolte localmente con Android Studio saranno in `app/build`.
- `/gradle` contiene `libs.versions.toml` per gestire le dipendenze.
- `app/build.gradle.kts` contiene le impostazioni riguardanti build e SDK Android.
- `app/res/melanoma_rules.json` contiene le regole mappate per le diagnosi dei melanomi.

---

## Specifiche
- **UI**: Jetpack Compose.
- **Database**: Firebase Firestore.
- **Parsing**: [EvalEx](https://github.com/ezylang/EvalEx) per la gestione dinamica delle regole di analisi delle patologie con AJCC.
- **Target SDK**: API 37 (testato Android 16+).
- **Java**: 21+
- **Build**: Gradle.

---

## Sviluppo

1. **Firebase**:
   - Scaricare il `google-services.json` dalla console Firebase.
   - Posizionarla dentro la cartella `/app`.
2. **Colori/Tema/Lingua**: in `/values` e `/values-en`
3. **Font**: Per una corretta visualizzazione del prototipo su Figma, è necessario installare i font **Google Sans** sul proprio sistema.

---

## Prototipi
Visible su **Figma** (sia da link che dalla cartella `prototipo/figma`):  
[Figma (solo lettura)](https://www.figma.com/design/Oh6C6VAxA1zgTa3y9gWweL/Progetto?node-id=0-1&t=gXFQT9GdLFGqEUzq-1)

Altrimenti ci sono degli screenshot in `prototipo/screenshots`.


---

## Documentazione
Guardare `/docs`
