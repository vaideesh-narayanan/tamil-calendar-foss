# தமிழ் நாட்காட்டி 2027 (Tamil Calendar)

A minimalist, ad-free, **100% offline** open-source Tamil Calendar Android app built with **Kotlin** and **Jetpack Compose (Material 3)**. Designed as a clean, privacy-respecting FOSS alternative to commercial calendar apps, with all text in pure Tamil script and every date stored locally inside the app.

## Features

- **100% Offline & Zero Permissions**: No internet access, no API keys, no servers, no ads, and no analytics.
- **Monthly Calendar Grid (`மாதம்`)**: Clean 7-column grid showing Gregorian and Tamil dates, overlapping Tamil month span (`மார்கழி – தை`), Tamil solar year transition badge (**பராபவ வருடம் → பிலவங்க வருடம்** on April 14, 2027), festival/fasting/month-birth indicators, quick `இன்று` jump button, and a selected-day preview card.
- **Detailed Daily View (`தினக் குறிப்பு`)**: Displays the Tamil date, Tamil month, Tamil solar year note, festival highlight banner, **Tithi (திதி)** and **Nakshatram (நட்சத்திரம்)** with exact transition times, traditional **Nalla Neram (நல்ல நேரம்)**, and **Dharmapuri Sunrise & Sunset** timings with previous/next day steppers.
- **Festivals List (`விழாக்கள்`)**: Chronological 2027 festivals and observances grouped by month with instant filter chips (`அனைத்தும்`, `பண்டிகைகள்`, `விரத நாட்கள்`, `மாதப் பிறப்பு`).
- **Instant Offline Search (`தேடல்`)**: Search across all 365 days by festival name, Tamil month, Tithi, Nakshatram, weekday, or date—with one-tap Tamil suggestion chips.
- **Solar Year Info Sheet (`ஆண்டுக் குறிப்பு`)**: Shows the 2027 Parabhava → Plavanga transition, all 12 tappable Tamil month start dates, the Vaikunta Ekadashi 2027 note, and verified data sources.
- **Optional Dark Mode**: Switch between warm cream/maroon/gold light mode and deep walnut/gold dark mode; preference is saved strictly on device via DataStore.
- **Adaptive Layout & Accessibility**: Edge-to-edge layout, `NavigationBar` on phones and `NavigationRail` on tablets/foldables, offline-bundled `Noto Serif Tamil` & `Noto Sans Tamil` fonts, minimum `48.dp` touch targets, and TalkBack content descriptions.

## Data Accuracy & Sources

All 365 days of 2027 are pre-calculated offline using **Thirukanitha Panchangam (Lahiri / Chitra Paksha Ayanamsa)** for **Dharmapuri, Tamil Nadu (`12.1274° N, 78.1580° E`, IST `UTC+5:30`)** and cross-checked against:

- **DrikPanchang**, **AstroTamil**, and **Palani Panchangam** (festivals, Tithi/Nakshatram transition benchmarks)
- **Tamil Nadu Government Holiday List 2027** (*G.O. Ms. No. 613, Public Dept.*)
- **TimeAndDate** (Dharmapuri seasonal sunrise and sunset benchmarks)
- **Standard Tamil Daily Calendar Nalla Neram Chart** (`Astrotamil` / `NallaNeramToday` conventions)

> **Note on 2027 Vaikunta Ekadashi**: No Vaikunta Ekadashi falls within the 2027 Gregorian calendar year; the next Vaikunta Ekadashi falls on **January 8, 2028**.

## Prerequisites

- **JDK 11** or higher
- **Android Studio** (latest stable version supporting Android Gradle Plugin 9.1+) or Android SDK command-line tools (`compileSdk 37`, `minSdk 24`)

No API keys, Firebase accounts, or `.env` configuration are needed.

## How to Build & Run (Beginner Guide)

### Option 1: Using Android Studio
1. Download or clone this repository from GitHub.
2. Open **Android Studio** → **Open** → select the project folder.
3. Wait for Gradle Sync to finish.
4. Choose an Android Emulator or connect a physical Android phone with USB debugging enabled.
5. Click the green **Run** button (`Shift + F10`).

### Option 2: Using the Command Line
```bash
# Run all unit, ViewModel, and Compose UI tests (JVM via Robolectric)
./gradlew :app:testDebugUnitTest

# Build a debug APK
./gradlew :app:assembleDebug

# Run Android Lint checks
./gradlew :app:lintDebug
```

### Release Signing Outside AI Studio
To create a signed release build on your own machine, generate a private keystore (never commit it to Git) and pass it via environment variables:

```bash
export KEYSTORE_PATH="/path/to/your-release-key.jks"
export STORE_PASSWORD="your-store-password"
export KEY_PASSWORD="your-key-password"
./gradlew :app:assembleRelease
```

## Project Structure

- `app/src/main/assets/tamil_calendar_2027.json` — Bundled 100% offline 2027 Thirukanitha dataset
- `app/src/main/java/com/example/data/` — Moshi data models, offline repository, and DataStore theme preferences
- `app/src/main/java/com/example/ui/` — ViewModel, root adaptive scaffold, screens, components, and Material 3 theme
- `app/src/main/res/font/` — Locally bundled `Noto Serif Tamil` and `Noto Sans Tamil` fonts
- `app/src/test/java/com/example/` — Repository, ViewModel, and Robolectric Compose UI test suites

## Privacy

See [PRIVACY.md](PRIVACY.md). This app requests **zero permissions** and collects **zero personal data**.

## License

Licensed under the **GNU General Public License v3.0 (GPLv3)** — see [LICENSE](LICENSE).
Copyright (C) 2027 Tamil Calendar Contributors.
