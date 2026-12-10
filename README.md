<div align="center">

<img src="app/src/main/res/drawable-nodpi/macrofit_logo.png" alt="MacroFit Logo" width="88" />

# MacroFit

**AI-Powered Food Recognition and Macronutrient Tracking Application for Gym-Goers**

*Scan. Track. Get Fit.*

[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.10-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Android](https://img.shields.io/badge/Min%20SDK-26%20(Android%208.0+)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/)
[![Gemini API](https://img.shields.io/badge/Google%20Gemini-3.5%20Flash%20Lite-1A73E8?style=flat-square&logo=google&logoColor=white)](https://ai.google.dev/)
[![Room](https://img.shields.io/badge/Persistence-Room%20SQLite%20%2B%20DataStore-12150F?style=flat-square)](https://developer.android.com/training/data-storage/room)

[Overview](#overview) · [Features](#features) · [Architecture](#architecture) · [Tech Stack](#tech-stack) · [Getting Started](#getting-started) · [Testing](#testing) · [Security & Privacy](#security--privacy)

</div>

---

## Overview

Many gym-goers, fitness enthusiasts, and beginners struggle to manually estimate calories, protein, carbohydrates, and fats in their daily meals. **MacroFit** solves this by combining native Android camera/gallery workflows with **Google Gemini Vision** to turn a meal photo into structured nutritional estimates and persistent daily macro progress.

Designed directly from the [MacroFit Figma Prototype](https://www.figma.com/design/QcmlwIZnymYeENDmWuaKAW/Untitled?node-id=2-5&p=f&t=1wplxK8WvqoJDfs3-0), MacroFit uses a clean light-mode Material 3 interface accented with neon lime (`#B9F52C`) and dedicated dark camera/scanning views (`#12150F`).

---

## Features

- **CameraX Live Food Scanner & Photo Picker**
  - Real-time CameraX preview with viewfinder corner guides, torch/flash toggle, front/back camera switching, and Android Photo Picker gallery upload.
  - Graceful runtime permission handling with fallback to gallery upload and system settings.
- **Google Gemini Vision Analysis**
  - Client-side image pipeline validates MIME types (JPG/PNG/WebP), corrects EXIF orientation, resizes longest edge to `<= 1280px`, and compresses to `80%` JPEG before Base64 `inlineData` upload.
  - Requests structured JSON (`responseMimeType: "application/json"`) from `gemini-3.5-flash-lite` and validates every field with `GeminiResponseParser`.
  - Handles `success`, `uncertain`, and `no_food_detected` responses, plus offline, timeout, rate-limit, and API error states with retry support and duplicate-request prevention.
- **Daily Calorie & Macronutrient Tracking**
  - Real-time dashboard totals computed from Room SQLite for the device's local date: consumed calories, remaining calories, and progress bars for calories, protein, carbohydrates, and fat.
  - Editable personal daily nutrition goals persisted in Room.
- **Offline-First Scan History**
  - Persistent local meal history with compressed thumbnails stored in internal app storage (`filesDir/meal_images`) instead of SQLite blobs.
  - Instant search by food name or description, full detail view with saved AI insights, and delete confirmation that immediately recalculates dashboard totals.

---

## Architecture

MacroFit follows **MVVM** with unidirectional state flow (`StateFlow` + `Flow`) and clean package boundaries under `com.macrofit.app`:

```text
app/src/main/java/com/macrofit/app/
├── MainActivity.kt              # Edge-to-edge Compose entry point
├── model/                       # Domain & UI models (FoodEntry, NutritionGoal, FoodAnalysisResult)
├── domain/                      # Pure business logic (NutritionCalculator)
├── database/                    # Room entities, DAOs, type converters, MacroFitDatabase
├── data/                        # DataStore preferences (onboarding state)
├── network/                     # Retrofit/OkHttp GeminiApiService, DTOs, GeminiResponseParser, ConnectivityChecker
├── repository/                  # FoodRepository, NutritionGoalRepository, FoodAnalysisRepository
├── viewmodel/                   # MacroFitViewModel (reactive flows, request guard, cancellation)
├── utils/                       # ImageProcessor (EXIF, resize, JPEG, Base64), DateUtils
├── components/                  # Reusable Material 3 / Figma-matched Compose UI primitives
├── presentation/
│   ├── theme/                   # Color tokens, typography, light-only MacroFitTheme
│   └── screens/                 # Splash, Welcome, Home, Scanner, Preview, Analyzing, Results,
│                                # SaveConfirmation, History, FoodDetail, DailyGoals, Settings, StatusError
└── navigation/                  # Navigation Compose graph (MacroFitNavHost & Routes)
```

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin 2.1.10 |
| **UI Framework** | Jetpack Compose + Material 3 (Compose BOM `2025.02.00`) |
| **Navigation** | Navigation Compose (`2.8.8`) |
| **Architecture** | MVVM + Kotlin Coroutines & Flow |
| **AI Vision** | Google Gemini REST API (`gemini-3.5-flash-lite:generateContent`) |
| **Networking** | Retrofit `2.11.0`, OkHttp `4.12.0`, Gson |
| **Camera & Media** | CameraX `1.4.1`, Android Photo Picker, Coil `2.7.0`, AndroidX ExifInterface |
| **Persistence** | Room SQLite `2.6.1` (KSP) + DataStore Preferences `1.1.3` |
| **Build & SDK** | Gradle `8.11.1`, AGP `8.9.1`, Compile/Target SDK `35`, Min SDK `26` |

---

## Getting Started

### Prerequisites

- **Android Studio** (Ladybug or newer) or **JDK 17 / JDK 21** + Android SDK 35
- An Android **8.0 (API 26)+** device or emulator
- A **Google Gemini API Key** from [Google AI Studio](https://aistudio.google.com/apikey)

### 1. Clone the Repository

```bash
git clone https://github.com/kianpanuayan-lgtm/microfit.git
cd microfit
```

### 2. Configure `local.properties`

Create a `local.properties` file in the project root (`local.properties` is ignored by `.gitignore` and must never be committed):

```properties
sdk.dir=/path/to/your/Android/Sdk
GEMINI_API_KEY=your_gemini_api_key_here
GEMINI_MODEL=gemini-3.5-flash-lite
```

### 3. Build & Run

```bash
# Run local unit tests
./gradlew testDebugUnitTest

# Build standalone debug APK
./gradlew assembleDebug
```

The generated APK is output to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

To install directly onto a connected Android device via ADB:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Testing

Unit tests cover the core calculation and AI validation layers without requiring external network calls:

- `NutritionCalculatorTest` — Verifies daily calorie/macro aggregation, remaining calorie calculation (under and over target), duplicate ID deduplication, progress clamping, and local date range bounds.
- `GeminiResponseParserTest` — Verifies structured JSON parsing, markdown code-fence stripping, `uncertain` and `no_food_detected` status routing, and rejection of malformed JSON or negative/invalid macro numbers.

Run the suite with:

```bash
./gradlew testDebugUnitTest
```

---

## Security & Privacy

- **API Key Hygiene**: `GEMINI_API_KEY` is injected exclusively from `local.properties` at build time into `BuildConfig.GEMINI_API_KEY`, sent via the `x-goog-api-key` HTTP header, and never hardcoded in source files or written to logs.
- **Production Architecture Note**: Because any credential compiled into a client-side APK can potentially be extracted from distributed binaries, production deployments should route Gemini Vision requests through a secure backend proxy that holds the API key server-side.
- **Image & Data Transparency**: Meal images are transmitted over HTTPS to Google Gemini only when the user explicitly taps **Analyze Food**. Saved scan history, meal thumbnails, and daily nutrition goals remain stored locally on the device and work offline.

---

## Documentation

- [AI Prompt & Verification Log](AI_LOG.md)
- [Live Demonstration & Oral Defense Plan](DEMO_AND_DEFENSE_PLAN.md)
- [Original Figma Prototype](https://www.figma.com/design/QcmlwIZnymYeENDmWuaKAW/Untitled?node-id=2-5&p=f&t=1wplxK8WvqoJDfs3-0)

---

## AI Nutrition Disclaimer

All calorie, protein, carbohydrate, and fat figures returned by Gemini are visual estimates and may vary depending on exact portion weights, hidden ingredients (such as cooking oils, sauces, or dressings), and preparation methods. MacroFit is intended for general fitness awareness and is not medical or clinical dietary advice.
