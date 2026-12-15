# Clearline

**Clearline** is a 100% offline-first, open-source Android application built with Kotlin, Jetpack Compose, and Material 3 that helps people quit smoking, vaping, and heated tobacco—with zero analytics, zero telemetry, zero ads, and zero external servers.

- **Package Name:** `me.preonic.clearline`
- **Author:** [Primeeex](https://github.com/Primeeex)
- **Repository:** [github.com/Primeeex/Clearline](https://github.com/Primeeex/Clearline)
- **License:** MIT License

---

## Privacy Stance

All health milestones, craving journals, financial goals, personal letters, motivation photos, and taper records stay **strictly on your device** in encrypted/private app storage (`Room` + `DataStore`). Clearline requests **no `INTERNET` permission** at runtime.

---

## Key Features

1. **Multi-Step Onboarding & Quit Modes**
   - Supports Cigarettes, Vaping/E-cigarettes (puffs/pods), Heated Tobacco, or Custom products.
   - **Cold Turkey** (past quit date, quit now, or future scheduled quit date with countdown) or **Gradual Taper Mode** (linear or step-down daily reduction curve).
   - Personal "Why I Quit" motivations, letter to your future self, and local motivation photo persisted in app-internal storage.
2. **Real-Time Home Dashboard**
   - Second-by-second smoke-free clock (or pre-quit countdown), Money Saved, Units Avoided, Life Regained (transparent 11 min/cigarette formula), Time Reclaimed, and Tar & Nicotine Avoided.
   - Next Health Milestone progress ring, Daily Pledge with streak & evening check-in, Gradual Taper cooldown/allowance card, and persistent floating SOS button.
3. **14 Evidence-Based Health Recovery Milestones**
   - WHO / CDC / American Cancer Society benchmarks from 20 minutes to 15 years, live percentage completion, unlock dates, expandable physiology notes, medical disclaimer, and high-res shareable milestone cards.
4. **Full-Screen SOS Craving Emergency Toolkit**
   - **Urge Surfing 5-Minute Wave Timer** with "I beat the craving!" logging.
   - **Guided Breathing Studio** (4-7-8 Relaxing, 4-4-4-4 Box, 5.5s Resonant) rendered on Compose `Canvas` with haptic phase pulses.
   - **3 Offline Hand-Busy Mini-Games:** Zen Bubble Pop (Canvas physics), Pattern Memory Grid, and 60-second Quick Tap Reflex.
   - **Personal "Why" Deck**, **5-4-3-2-1 Grounding Exercise**, and **Emergency Accountability Buddy** (quick call / pre-filled SMS intent).
5. **Craving & Trigger Journal + Compassionate Slip Handler**
   - Intensity (1–10), trigger chips, mood scale, coping tool, notes, and outcome (`Resisted` / `Slipped`).
   - Distinguishes a **Single Slip** (keeps cumulative progress) from a **Full Reset** (archives attempt to Quit History Log).
   - Native Compose `Canvas` analytics: 7-day/30-day/All-time frequency & intensity chart, 24-hour craving risk heatmap, and top triggers bar chart with counter-strategies.
6. **Financial Projections, Investment Simulator & Reward Wishlist**
   - Daily through 10-year projections, interactive 5%–10% annual return compound investment simulator, and custom claimable rewards.
7. **36 Achievements & Shareable Milestone Cards**
   - 6 badge categories with progress bars, unlock timestamps, and `Bitmap` + `FileProvider` sharing.
8. **32 Offline CBT Lessons & 21 Daily Micro-Challenges**
   - Searchable, bookmarkable, read-state tracked behavioral psychology lessons and daily actionable challenges.
9. **Jetpack Glance Home Widgets & WorkManager Notifications**
   - `ClearlineCompactWidget` and `ClearlineDashboardWidget` (with direct SOS deep link).
   - Milestone alerts, customizable morning/evening pledge reminders, and smart peak craving hour nudges respecting Quiet Hours.
10. **Biometric Lock, Themes & Data Portability**
    - Light, Dark, Pure AMOLED Black, and Material You Dynamic Color.
    - Optional Biometric / PIN app lock.
    - Full JSON backup/restore via SAF, plus CSV and Markdown report exports.

---

## Project Directory Tree

```text
Clearline/
├── .github/workflows/release.yml       # Automated test, SemVer tag & APK GitHub Release CI/CD
├── gradle/libs.versions.toml           # Centralized Gradle Version Catalog
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── LICENSE
├── README.md
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── res/
        │   │   ├── drawable/           # Adaptive icon layers & notification vector
        │   │   ├── mipmap-anydpi-v26/  # Adaptive launcher icons
        │   │   ├── values/             # strings.xml, themes.xml
        │   │   └── xml/                # file_paths.xml, Glance widget providers
        │   └── java/me/preonic/clearline/
        │       ├── ClearlineApplication.kt
        │       ├── MainActivity.kt
        │       ├── domain/
        │       │   ├── model/Models.kt
        │       │   ├── calculator/QuitStatsCalculator.kt
        │       │   ├── calculator/MilestoneCalculator.kt
        │       │   ├── calculator/AchievementEngine.kt
        │       │   └── data/CbtLibraryData.kt
        │       ├── data/
        │       │   ├── local/db/Entities.kt
        │       │   ├── local/db/Daos.kt
        │       │   ├── local/db/ClearlineDatabase.kt
        │       │   ├── prefs/UserPreferencesRepository.kt
        │       │   ├── backup/BackupSerializer.kt
        │       │   └── repository/ClearlineRepository.kt
        │       ├── notifications/
        │       │   ├── NotificationHelper.kt
        │       │   └── ClearlineWorkers.kt
        │       ├── widget/ClearlineWidgets.kt
        │       ├── share/MilestoneCardRenderer.kt
        │       ├── security/BiometricLockHelper.kt
        │       └── ui/
        │           ├── theme/Theme.kt
        │           ├── viewmodel/ClearlineViewModel.kt
        │           ├── navigation/ClearlineNavGraph.kt
        │           └── screens/
        │               ├── OnboardingScreen.kt
        │               ├── HomeScreen.kt
        │               ├── HealthTimelineScreen.kt
        │               ├── SosToolkitScreen.kt
        │               ├── JournalScreen.kt
        │               ├── GoalsScreen.kt
        │               ├── LearnScreen.kt
        │               └── SettingsScreen.kt
        └── test/java/me/preonic/clearline/
            ├── QuitStatsCalculatorTest.kt
            ├── MilestoneCalculatorTest.kt
            └── BackupSerializerTest.kt
```

---

## Building & Testing Locally

Open the repository in **Android Studio Hedgehog / Ladybug+** (JDK 17, Android SDK 35) or run via Gradle:

```bash
# Build debug APK
./gradlew assembleDebug

# Run all JVM unit tests
./gradlew testDebugUnitTest

# Build release APK
./gradlew assembleRelease
```

---

## Automated GitHub Tagging & APK Releases

Every push to `main` (or manual trigger via **Actions -> Auto Tag & Release Clearline APK**) runs `.github/workflows/release.yml`, which automatically:

1. Runs `./gradlew testDebugUnitTest` to ensure all calculations, milestones, and serialization tests pass.
2. Reads the latest Git tag (or `versionName` in `app/build.gradle.kts`) and automatically increments the patch version (e.g., `v1.0.0` -> `v1.0.1`), or uses a custom tag if triggered manually.
3. Builds both `clearline-vX.Y.Z-release.apk` (signed automatically when `SIGNING_KEYSTORE_BASE64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD` secrets are configured, or debug-signed fallback so an installable APK is **always** produced) and `clearline-vX.Y.Z-debug.apk` alongside `SHA256SUMS.txt`.
4. Pushes the new annotated Git tag `vX.Y.Z` to `github.com/Primeeex/Clearline` and creates a GitHub Release with direct APK download links and auto-generated changelog notes.

### Optional Signing Secrets (for Production Release APK Signing)
In your GitHub repository **Settings -> Secrets and variables -> Actions**, you may optionally configure:
- `SIGNING_KEYSTORE_BASE64` (base64-encoded `.jks` keystore)
- `SIGNING_STORE_PASSWORD`
- `SIGNING_KEY_ALIAS`
- `SIGNING_KEY_PASSWORD`

If those secrets are not set, the workflow still builds an immediately installable `clearline-vX.Y.Z-universal.apk` signed with an ephemeral release key and publishes it to GitHub Releases so an APK download is always available.

---

## Medical Disclaimer

Health recovery timelines and life-regained calculations in Clearline are educational estimates derived from published WHO, CDC, and American Cancer Society population statistics. They are not medical advice, diagnosis, or treatment. Consult a qualified healthcare provider for personalized medical guidance.
