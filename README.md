# 🃏 FlashCards Android

![Status: Active / Beta](https://img.shields.io/badge/Status-Active%20Beta-10b981?style=flat)
![Platform: Android](https://img.shields.io/badge/Platform-Android-3ddc84?style=flat)
![Language: Kotlin](https://img.shields.io/badge/Language-Kotlin%20%2F%20Compose-7f52ff?style=flat)

Native **Android** flashcards & active-recall study app built with **Kotlin** and **Jetpack Compose**, featuring offline/local hybrid evaluation and optional AI-powered grading/generation backends.

---

## ✨ Features

- **Spaced-Repetition Study & Deck Management**: Create, organize, import, and review study decks with Jetpack Compose Material 3 UI.
- **Flexible AI Answer Evaluation (`AIConfig.kt`)**:
  - **Demo / Offline Mock** & **Local Hybrid Evaluator** (works with zero internet or API keys)
  - Optional **Google Gemini**, **OpenAI-compatible Cloud**, or **Local Ollama** endpoints (`EncryptedSharedPreferences` for keys).

---

## 🚀 Build Instructions

1. Open `FlashCards` in **Android Studio**.
2. Build or install debug APK:
   ```powershell
   .\gradlew assembleDebug
   ```
   *(Prebuilt APKs and `local.properties` are excluded from git.)*
