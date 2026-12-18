# ArEnglish — Offline-First English Learning Android App

**Developer:** ARDY LASRO GANDA SIHOMBING  
**Version:** 1.0.0  
**Target Completion Roadmap:** Zero to Fluency by 2027  
**Architecture:** MVVM + Clean Architecture (Kotlin + Jetpack Compose + Hilt + Room + WorkManager + Media3)  
**Philosophy:** Privacy-First & Offline-First (No login, no ads, no tracking, <25 MB APK)

## Key Features
- **Daily Goal Scheduler (30–40 Words/Day):** 10 Nouns, 10 Verbs, 10 Adjectives, 10 Adverbs (optional).
- **SM-2 Spaced Repetition System:** Adaptive review intervals based on Easy / Medium / Hard recall.
- **Untimed Interactive Quizzes & Swipeable Flashcards:** Multiple Choice, Fill-in-the-Blank, Matching Pairs, and 3D flip flashcards.
- **Bilingual Dictionary (EN <-> ID) & Offline Voice Lab:** Fast local Room FTS/LIKE search, Android native `TextToSpeech`, and `AudioRecord` waveform visualization.
- **Story Reader & Optional Audio Packs:** Beginner-to-Advanced stories with offline Media3 ExoPlayer support.
- **Progress & Gamification:** Yearly Heatmap Calendar, Mastery Statistics, Streak Counter, and Achievement Badges.
- **Modular Content Manager:** Download Vocabulary Packs, Story Text Packs, and Audio Packs via WorkManager + view storage usage & delete unused packs.
- **5 Built-in Themes + Accessibility:** Light, Dark, Sepia, Ocean, Forest, Custom Accent Color Picker, Font Scaling, and High Contrast mode.

## Build & CI Instructions
- **Android Studio:** Open this folder in Android Studio Ladybug+ (JDK 17, Compile SDK 35).
- **CLI Build:**
  ```bash
  gradle testDebugUnitTest
  gradle assembleDebug
  ```
- **GitHub Actions CI:** `.github/workflows/android-build.yml` runs automatically on `ubuntu-latest`, executes unit tests, builds Debug & Release APKs, verifies the `< 25 MB` APK size constraint, and uploads the APK artifact.
