package com.macrofit.app.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.macrofit.app.data.UserPreferencesDataStore
import com.macrofit.app.database.MacroFitDatabase
import com.macrofit.app.domain.NutritionCalculator
import com.macrofit.app.model.AnalysisStatus
import com.macrofit.app.model.DailyNutritionSummary
import com.macrofit.app.model.FoodAnalysisResult
import com.macrofit.app.model.FoodEntry
import com.macrofit.app.model.NutritionGoal
import com.macrofit.app.network.ConnectivityChecker
import com.macrofit.app.network.GeminiApiService
import com.macrofit.app.repository.AnalysisFailure
import com.macrofit.app.repository.FoodAnalysisRepository
import com.macrofit.app.repository.FoodRepository
import com.macrofit.app.repository.NutritionGoalRepository
import com.macrofit.app.utils.ImageProcessor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ScanErrorKind {
    OFFLINE,
    UNSUPPORTED_IMAGE,
    NO_FOOD_DETECTED,
    UNCERTAIN,
    API_FAILURE,
    DATABASE_ERROR
}

sealed interface ScanUiState {
    data object Idle : ScanUiState
    data class Preview(val imageUri: Uri) : ScanUiState
    data class Analyzing(val imageUri: Uri) : ScanUiState
    data class Result(val imageUri: Uri, val analysis: FoodAnalysisResult) : ScanUiState
    data class Error(
        val imageUri: Uri?,
        val kind: ScanErrorKind,
        val title: String,
        val message: String,
        val partialResult: FoodAnalysisResult? = null
    ) : ScanUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class MacroFitViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MacroFitDatabase.getInstance(application)
    private val foodRepository = FoodRepository(database.foodEntryDao())
    private val goalRepository = NutritionGoalRepository(database.nutritionGoalDao())
    private val preferences = UserPreferencesDataStore(application)
    private val analysisRepository = FoodAnalysisRepository(
        context = application,
        apiService = GeminiApiService.create(),
        connectivityChecker = ConnectivityChecker(application)
    )

    val onboardingCompleted: StateFlow<Boolean?> = preferences.hasCompletedOnboarding
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val nutritionGoal: StateFlow<NutritionGoal> = goalRepository.observeGoal()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NutritionGoal())

    val allEntries: StateFlow<List<FoodEntry>> = foodRepository.observeAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val todayEntries: StateFlow<List<FoodEntry>> = foodRepository.observeTodayEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val dailySummary: StateFlow<DailyNutritionSummary> = combine(todayEntries, nutritionGoal) { entries, goal ->
        NutritionCalculator.calculateDailySummary(entries, goal)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        NutritionCalculator.calculateDailySummary(emptyList(), NutritionGoal())
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredHistory: StateFlow<List<FoodEntry>> = _searchQuery
        .flatMapLatest { query -> foodRepository.searchEntries(query) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _scanState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val scanState: StateFlow<ScanUiState> = _scanState.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var activeAnalysisJob: Job? = null

    fun completeOnboarding() {
        viewModelScope.launch {
            preferences.setOnboardingCompleted(true)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun observeEntryById(id: Long): Flow<FoodEntry?> = foodRepository.observeEntryById(id)

    fun onImageSelected(uri: Uri) {
        cancelAnalysis()
        _scanState.value = ScanUiState.Preview(uri)
    }

    fun resetScanState() {
        cancelAnalysis()
        _scanState.value = ScanUiState.Idle
    }

    fun cancelAnalysis() {
        activeAnalysisJob?.cancel()
        activeAnalysisJob = null
    }

    fun analyzeSelectedImage(onRouteChange: (String) -> Unit) {
        val currentUri = when (val state = _scanState.value) {
            is ScanUiState.Preview -> state.imageUri
            is ScanUiState.Error -> state.imageUri
            is ScanUiState.Result -> state.imageUri
            else -> null
        } ?: return

        // Prevent duplicate simultaneous Gemini requests.
        if (activeAnalysisJob?.isActive == true) return

        _scanState.value = ScanUiState.Analyzing(currentUri)
        onRouteChange("analyzing")

        activeAnalysisJob = viewModelScope.launch {
            try {
                val result = analysisRepository.analyzeFoodImage(currentUri)
                result.fold(
                    onSuccess = { parsed ->
                        when (parsed.status) {
                            AnalysisStatus.NO_FOOD_DETECTED -> {
                                _scanState.value = ScanUiState.Error(
                                    imageUri = currentUri,
                                    kind = ScanErrorKind.NO_FOOD_DETECTED,
                                    title = "No food detected",
                                    message = parsed.description.ifBlank {
                                        "We couldn't identify any food in this photo. Try a clearer shot with your meal centered."
                                    }
                                )
                                onRouteChange("status_error")
                            }
                            AnalysisStatus.UNCERTAIN -> {
                                _scanState.value = ScanUiState.Error(
                                    imageUri = currentUri,
                                    kind = ScanErrorKind.UNCERTAIN,
                                    title = "Uncertain identification",
                                    message = "Gemini had low confidence identifying this meal (${parsed.foodName}). You can still review the rough estimate or retake a clearer photo.",
                                    partialResult = parsed
                                )
                                onRouteChange("status_error")
                            }
                            AnalysisStatus.SUCCESS -> {
                                _scanState.value = ScanUiState.Result(currentUri, parsed)
                                onRouteChange("results")
                            }
                        }
                    },
                    onFailure = { failure ->
                        val (kind, title) = when (failure) {
                            is AnalysisFailure.Offline ->
                                ScanErrorKind.OFFLINE to "No internet connection"
                            is AnalysisFailure.UnsupportedImage ->
                                ScanErrorKind.UNSUPPORTED_IMAGE to "Unsupported image"
                            is AnalysisFailure.MissingApiKey ->
                                ScanErrorKind.API_FAILURE to "Gemini API key required"
                            is AnalysisFailure.Timeout ->
                                ScanErrorKind.API_FAILURE to "Request timed out"
                            is AnalysisFailure.RateLimited ->
                                ScanErrorKind.API_FAILURE to "Rate limit reached"
                            else ->
                                ScanErrorKind.API_FAILURE to "Analysis failed"
                        }
                        _scanState.value = ScanUiState.Error(
                            imageUri = currentUri,
                            kind = kind,
                            title = title,
                            message = failure.message ?: "Unable to analyze this image right now."
                        )
                        onRouteChange("status_error")
                    }
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun viewUncertainEstimate(onNavigateToResults: () -> Unit) {
        val err = _scanState.value as? ScanUiState.Error ?: return
        val uri = err.imageUri ?: return
        val partial = err.partialResult ?: return
        _scanState.value = ScanUiState.Result(uri, partial)
        onNavigateToResults()
    }

    fun saveCurrentAnalysis(
        onSaved: () -> Unit,
        onError: (String) -> Unit
    ) {
        val current = _scanState.value as? ScanUiState.Result ?: return
        if (_isSaving.value) return

        viewModelScope.launch {
            _isSaving.value = true
            try {
                val savedPath = ImageProcessor.savePersistentMealImage(
                    getApplication(),
                    current.imageUri
                ).getOrElse { "" }

                val entry = FoodEntry(
                    foodName = current.analysis.foodName,
                    description = current.analysis.description,
                    imagePath = savedPath,
                    estimatedServingSize = current.analysis.estimatedServingSize,
                    calories = current.analysis.caloriesKcal,
                    protein = current.analysis.proteinG,
                    carbohydrates = current.analysis.carbohydratesG,
                    fat = current.analysis.fatG,
                    confidence = current.analysis.confidence.label,
                    insights = current.analysis.insights,
                    scannedAt = System.currentTimeMillis()
                )

                foodRepository.insertEntry(entry).fold(
                    onSuccess = {
                        onSaved()
                    },
                    onFailure = { err ->
                        val msg = err.message ?: "Failed to save food entry to database."
                        _snackbarMessage.value = msg
                        onError(msg)
                    }
                )
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deleteFoodEntry(id: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            foodRepository.deleteEntry(id).fold(
                onSuccess = {
                    _snackbarMessage.value = "Scan deleted"
                    onDeleted()
                },
                onFailure = { err ->
                    _snackbarMessage.value = err.message ?: "Failed to delete entry."
                }
            )
        }
    }

    fun saveNutritionGoal(
        calories: Int,
        protein: Int,
        carbs: Int,
        fat: Int,
        onSaved: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            goalRepository.saveGoal(
                NutritionGoal(
                    id = 1,
                    dailyCalorieGoal = calories,
                    dailyProteinGoal = protein,
                    dailyCarbohydrateGoal = carbs,
                    dailyFatGoal = fat,
                    updatedAt = System.currentTimeMillis()
                )
            ).fold(
                onSuccess = {
                    _snackbarMessage.value = "Daily goals updated"
                    onSaved()
                },
                onFailure = { err ->
                    onError(err.message ?: "Invalid nutrition goals.")
                }
            )
        }
    }
}
