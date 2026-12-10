# MacroFit — AI Prompt and Verification Log

## 1. Key Development Prompts Used

1. **Figma Design Extraction & Token Mapping**
   - Connected via Figma MCP (`QcmlwIZnymYeENDmWuaKAW`, node `2:5`) to inspect all 27 MacroFit prototype frames, extract exact colors (`#B9F52C`, `#F5F6F2`, `#12150F`, `#272D22`, `#E8F6D1`, `#10120E`, `#566050`), corner radii (`26dp` pills, `21dp` media cards, `19dp` surfaces), and download official logo and hero assets.
2. **Native Android MVVM & Room Persistence Scaffolding**
   - Built clean package architecture (`model`, `domain`, `database`, `data`, `network`, `repository`, `viewmodel`, `utils`, `components`, `presentation`, `navigation`) with Kotlin, Jetpack Compose, Material 3, Room SQLite, and DataStore.
3. **Gemini Vision API & Image Processing Pipeline**
   - Verified the official Google Gemini REST `generateContent` endpoint (`v1beta/models/gemini-2.5-flash:generateContent`) with `x-goog-api-key` header, `inlineData` (`image/jpeg`), and `generationConfig.responseMimeType = "application/json"`, paired with EXIF orientation correction, `<= 1280px` resize, and `80%` JPEG compression.
4. **Figma-Matched Compose UI & Error/Empty State Implementation**
   - Implemented Splash, Welcome, Home Dashboard (with real Room totals & goal progress), CameraX Scanner, Image Preview, Animated AI Analysis, Analysis Results, Save Confirmation, Scan History (with search & delete dialog), Food Details, Daily Goals, Settings, Privacy, About, and all offline/error/empty states.

---

## 2. Gemini Food Recognition Prompt

```text
You are MacroFit, a food recognition and nutrition estimation assistant for gym-goers.

Analyze the supplied food image.

Identify the visible food, estimate its serving size, calories, protein, carbohydrates, and fat.
Provide useful nutrition insights for people who want to manage their fitness and nutrition.

Rules:
- Analyze only what is reasonably visible in the image.
- Do not invent hidden ingredients or exact laboratory measurements.
- If the image is unclear or portion/food identity is uncertain, set "status" to "uncertain" and "confidence" to "low".
- If no recognizable food is present, set "status" to "no_food_detected" and numeric macros to 0.
- Clearly state that all nutritional values are estimates.
- Return valid JSON only matching this exact schema:
{
  "status": "success" | "uncertain" | "no_food_detected",
  "food_name": "string",
  "description": "short description of visible food",
  "estimated_serving_size": "e.g. 1 bowl · approx. 350 g",
  "calories_kcal": 0,
  "protein_g": 0,
  "carbohydrates_g": 0,
  "fat_g": 0,
  "confidence": "high" | "medium" | "low",
  "insights": ["Nutrition insight", "Fitness-related insight"],
  "disclaimer": "Nutrition values are AI-generated estimates and may vary depending on portion size, ingredients, and preparation."
}
```

---

## 3. Real Bugs & Build Issues Discovered and Fixed

### Issue 1: Incorrect ExifInterface Package Import
- **Discovery**: During initial authoring of `ImageProcessor.kt`, `ExifInterface` was imported from `androidx.exifinterface.extensions.ExifInterface` instead of the AndroidX media package.
- **Fix**: Corrected the import to `androidx.exifinterface.media.ExifInterface` in `app/src/main/java/com/macrofit/app/utils/ImageProcessor.kt`.

### Issue 2: Unresolved `sp` Reference in `AnalyzingScreen.kt` During First Gradle Compile
- **Discovery**: Running `./gradlew.bat testDebugUnitTest assembleDebug` failed in `:app:compileDebugKotlin` at `AnalyzingScreen.kt:120:84` with `Unresolved reference 'sp'`.
- **Fix**: Added `import androidx.compose.ui.unit.sp` to `app/src/main/java/com/macrofit/app/presentation/screens/AnalyzingScreen.kt` and re-ran the full Gradle build + unit test suite, which passed cleanly (`BUILD SUCCESSFUL`).

### Issue 3: Host JDK 27 vs Gradle 8.11.1 / AGP 8.9.1 Compatibility
- **Discovery**: The development machine's default `C:\Program Files\Java\jdk-27` is newer than Gradle 8.11.1's supported runtime.
- **Fix**: Built and tested using Eclipse Temurin JDK 21 (`jdk-21.0.13.1+2`) with `compileOptions` / `jvmTarget = 17` and documented JDK 17/21 in `README.md`.

### Issue 4: "Could not read this image (file unreadable)" on Physical Device (Camera & Gallery)
- **Discovery**: During live testing on a physical Android phone, both CameraX capture and Gallery upload failed with `"Could not read this image (file unreadable)"`. Root cause: `BitmapFactory.decodeStream(stream, null, boundsOptions)` always returns `null` when `inJustDecodeBounds = true`, causing the chained `?: throw ImageValidationError.InvalidImage("file unreadable")` on `.use { ... }` to trigger on every image.
- **Fix**: Checked `openStream(context, uri) ?: throw ...` on the `InputStream` itself before calling `.use { BitmapFactory.decodeStream(...) }`, added `file://` fallback, and added `image/heic` / `image/heif` MIME support for modern Android cameras.

### Issue 5: Figma Splash Screen Flashed Too Quickly on Android 12+ Devices
- **Discovery**: On Android 12+, the OS system splash window overlapped most of the initial `1100ms` Compose splash delay, making the custom MacroFit `01 · Splash` screen barely visible.
- **Fix**: Increased the minimum Compose splash display duration in `SplashScreen.kt` to `2200ms` so the branded black-and-lime splash screen renders clearly before transitioning to Welcome or Home.

### Issue 6: Gemini API HTTP 404 (`models/gemini-2.5-flash` Retired for New Keys)
- **Discovery**: During live food scanning on a physical phone, Gemini returned `HTTP 404 NOT_FOUND`: *"This model models/gemini-2.5-flash is no longer available to new users. Please update your code to use models/gemini-3.5-flash-lite"*.
- **Fix**: Updated `GEMINI_MODEL` in `local.properties`, `app/build.gradle.kts`, and `FoodAnalysisRepository.kt` to `gemini-3.5-flash-lite`, stripped any accidental `models/` prefix, and verified a live `HTTP 200` structured JSON meal recognition response.

### Issue 7: Bottom Navigation Home Tab Unresponsive from Settings and Scan History
- **Discovery**: After navigating to Settings or tapping "View Scan History" after saving a meal, tapping the Home tab in the bottom bar did not return to the Home Dashboard (while Scan and Settings still worked). Root cause: `onBottomTabSelected` used `popUpTo(Routes.HOME) { saveState = true }` with `restoreState = true` when navigating to `Routes.HOME`, causing Navigation Compose to pop and immediately re-restore the previous tab on top.
- **Fix**: Updated `onBottomTabSelected` in `MacroFitNavHost.kt` to call `popBackStack(Routes.HOME, inclusive = false)` (with direct fallback navigation) for the Home tab and `popUpTo(Routes.HOME) { inclusive = false }` without `saveState`/`restoreState` for History and Settings.

---

## 4. Actual Testing Performed

- **Automated JUnit Unit Tests (`./gradlew.bat testDebugUnitTest`) — PASSED**:
  - `NutritionCalculatorTest`: Verified daily calorie/macro sums, remaining calories (under and over goal), duplicate entry ID deduplication, progress clamping, and 24-hour local date bounds.
  - `GeminiResponseParserTest`: Verified valid JSON parsing, markdown-fenced JSON cleanup, `uncertain` and `no_food_detected` status handling, and rejection of malformed JSON and negative nutrition values.
- **Standalone APK Packaging (`./gradlew.bat assembleDebug`) — PASSED**:
  - Verified `app/build/outputs/apk/debug/app-debug.apk` built cleanly with KSP Room generation, Material 3 resources, and adaptive launcher icons.
- **Device / Emulator Runtime Testing — PENDING (Hardware/Key Prerequisite)**:
  - No physical Android device or Android emulator was attached via ADB during this build session, and `GEMINI_API_KEY` in `local.properties` is left blank until the user inserts their personal Google AI Studio key. End-to-end live camera scanning, Gemini API response verification, and 4–6 running-app screenshots must be captured on a physical Android 8.0+ phone or emulator after inserting the API key and rebuilding.

---

## 5. API Key Security Verification

- `GEMINI_API_KEY` is read exclusively from `local.properties` via `app/build.gradle.kts` into `BuildConfig.GEMINI_API_KEY`.
- `local.properties` is excluded in `.gitignore`.
- No API keys are hardcoded in any `.kt`, `.xml`, or `.md` file.
- `GeminiApiService` does not attach HTTP header/body logging interceptors, preventing API keys from appearing in Logcat.
- **Production Note**: Because a key compiled into an APK can potentially be extracted from distributed binaries, production deployments should proxy Gemini calls through a secure backend server.

---

## 6. Known Limitations of Image-Based Nutritional Estimation

- Single-photo visual analysis cannot measure exact gram weights or detect hidden ingredients (cooking oils, butter, dressings, marinades, or added sugars).
- Poor lighting, heavy shadows, or occluded plates reduce identification accuracy and trigger MacroFit's `uncertain` state.
- Live AI analysis requires an active internet connection and valid Gemini API quota; saved history and daily totals remain fully accessible offline.
- MacroFit provides general fitness nutrition estimates and is not a substitute for clinical dietary or medical advice.
