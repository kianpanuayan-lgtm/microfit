# MacroFit — Live Demonstration & Oral Defense Plan (5–7 Minutes)

## 5–7 Minute Demonstration Script

### 1. Introduction & Problem Statement (1 minute)
- Introduce **MacroFit**: *"AI-Powered Food Recognition and Macronutrient Tracking Application for Gym-Goers"* (*"Scan. Track. Get Fit."*).
- Explain the problem: many gym-goers and beginners struggle to estimate calories, protein, carbs, and fats in everyday meals.
- Highlight the native Android stack: **Kotlin**, **Jetpack Compose**, **Material 3**, **CameraX**, **Room SQLite**, **DataStore**, and **Google Gemini Vision API** (Min SDK 26 / Android 8.0+).

### 2. Home Dashboard & Daily Goals (1 minute)
- Launch MacroFit from the custom adaptive launcher icon -> **Splash** -> **Welcome** -> **Home Dashboard**.
- Walk through the **Today's nutrition** card: consumed calories, daily calorie goal, remaining calories, and progress bars for **Protein**, **Carbs**, and **Fat**.
- Tap **Edit Goals**, update a target (e.g., 2,200 kcal / 160g protein), save, and show that the dashboard progress recalculates immediately and persists in Room.

### 3. Live Food Scanning & Gemini Vision Analysis (2 minutes)
- Tap **Scan Food Now** -> demonstrate real **CameraX** preview with viewfinder guides, flash toggle, and camera switch (or **Upload from Gallery** using Android Photo Picker).
- Capture/select a meal photo -> review **Image Preview** -> tap **Analyze Food**.
- Point out the animated **Analyzing Your Food...** screen while the app corrects EXIF orientation, resizes to `<= 1280px`, compresses to `80%` JPEG, and calls Gemini (`gemini-3.5-flash-lite`) with `responseMimeType: "application/json"`.
- Present the **Analysis Results** screen: identified meal, confidence badge, estimated serving size, calories, protein/carbs/fat, AI fitness insights, and the estimates disclaimer.

### 4. Saving, History, Search, Delete & Persistence (1 minute)
- Tap **Save Food** -> show **Food Saved Successfully** (only shown after Room confirms insertion).
- Open **Scan History** -> demonstrate live search, open **Food Details**, and show **Delete** with confirmation dialog.
- Return to **Home Dashboard** to show that daily totals updated immediately and explain that data persists across app restarts and works offline.

### 5. Technical Architecture, Security & Limitations (1–2 minutes)
- Briefly explain MVVM + clean packages (`model`, `domain`, `database`, `network`, `repository`, `viewmodel`, `presentation`).
- Explain API key hygiene (`local.properties` -> `BuildConfig`, `.gitignore`, no logging, and why production apps use a backend proxy).
- Mention visual nutrition estimation limitations honestly (hidden oils/sauces, portion depth ambiguity).

---

## Oral Defense Q&A Preparation

1. **Why Kotlin and Jetpack Compose?**
   - Kotlin provides null safety, concise data classes, and Coroutines/Flow for non-blocking network and database work. Jetpack Compose offers declarative Material 3 UI with reactive `StateFlow` updates and zero XML boilerplate.
2. **How does CameraX work in MacroFit?**
   - `ProcessCameraProvider` binds `Preview` and `ImageCapture` to Compose's `LifecycleOwner` inside an `AndroidView(PreviewView)`. It supports torch/flash control, front/back lens switching, and writes captured JPEGs via `FileProvider`.
3. **How does the Gemini API analyze images?**
   - `ImageProcessor` validates the MIME type, fixes EXIF orientation, scales the longest edge to `<= 1280px`, compresses to `80%` JPEG, and Base64-encodes it into `inlineData`. Retrofit sends a `POST` to `v1beta/models/gemini-3.5-flash-lite:generateContent` with `responseMimeType: "application/json"`.
4. **How is structured JSON parsed safely?**
   - `GeminiResponseParser` strips any accidental markdown fences, parses via Gson, validates status (`success`, `uncertain`, `no_food_detected`), rejects missing `food_name` or negative/unreasonable macro values, and surfaces friendly error states instead of crashing.
5. **How does Room store scan history and calculate daily totals?**
   - `FoodEntryEntity` stores metadata and a local file path to the compressed JPEG in `filesDir/meal_images` (avoiding SQLite blob bloat). `FoodEntryDao.observeByDateRange` queries today's local start/end timestamps, and `NutritionCalculator` deduplicates by ID and sums calories/macros reactively via `Flow`.
6. **How are API keys protected?**
   - `GEMINI_API_KEY` lives only in `local.properties` (excluded via `.gitignore`), injected at compile time into `BuildConfig`, sent in the `x-goog-api-key` header, and never logged. Because client-side APKs can still be decompiled, production deployments should place the Gemini key behind a backend server.
7. **What are the known limitations?**
   - Single-photo visual estimation cannot measure hidden cooking oils, dressings, or exact gram weights; accuracy depends on lighting and clear framing; live analysis requires internet connectivity and a configured Gemini API key.
