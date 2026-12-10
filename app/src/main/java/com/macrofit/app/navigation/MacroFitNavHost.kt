package com.macrofit.app.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.macrofit.app.components.BottomNavTab
import com.macrofit.app.presentation.screens.AboutScreen
import com.macrofit.app.presentation.screens.AnalysisResultsScreen
import com.macrofit.app.presentation.screens.AnalyzingScreen
import com.macrofit.app.presentation.screens.DailyGoalsScreen
import com.macrofit.app.presentation.screens.FoodDetailScreen
import com.macrofit.app.presentation.screens.HomeScreen
import com.macrofit.app.presentation.screens.ImagePreviewScreen
import com.macrofit.app.presentation.screens.PrivacyScreen
import com.macrofit.app.presentation.screens.SaveConfirmationScreen
import com.macrofit.app.presentation.screens.ScanHistoryScreen
import com.macrofit.app.presentation.screens.ScannerScreen
import com.macrofit.app.presentation.screens.SettingsScreen
import com.macrofit.app.presentation.screens.SplashScreen
import com.macrofit.app.presentation.screens.StatusErrorScreen
import com.macrofit.app.presentation.screens.WelcomeScreen
import com.macrofit.app.viewmodel.MacroFitViewModel
import com.macrofit.app.viewmodel.ScanErrorKind
import com.macrofit.app.viewmodel.ScanUiState

object Routes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val HOME = "home"
    const val SCANNER = "scanner"
    const val IMAGE_PREVIEW = "image_preview"
    const val ANALYZING = "analyzing"
    const val RESULTS = "results"
    const val SAVE_CONFIRMATION = "save_confirmation"
    const val STATUS_ERROR = "status_error"
    const val HISTORY = "history"
    const val FOOD_DETAIL = "food_detail/{entryId}"
    const val DAILY_GOALS = "daily_goals"
    const val SETTINGS = "settings"
    const val PRIVACY = "privacy"
    const val ABOUT = "about"

    fun foodDetail(id: Long) = "food_detail/$id"
}

@Composable
fun MacroFitNavHost(
    viewModel: MacroFitViewModel = viewModel()
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val onboardingCompleted by viewModel.onboardingCompleted.collectAsState()
    val nutritionGoal by viewModel.nutritionGoal.collectAsState()
    val allEntries by viewModel.allEntries.collectAsState()
    val dailySummary by viewModel.dailySummary.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filteredHistory by viewModel.filteredHistory.collectAsState()
    val scanState by viewModel.scanState.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onImageSelected(uri)
            navController.navigate(Routes.IMAGE_PREVIEW) {
                launchSingleTop = true
            }
        }
    }

    val onBottomTabSelected: (BottomNavTab) -> Unit = { tab ->
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        if (currentRoute != tab.route) {
            when (tab) {
                BottomNavTab.SCAN -> {
                    navController.navigate(Routes.SCANNER) { launchSingleTop = true }
                }
                BottomNavTab.HOME -> {
                    val popped = navController.popBackStack(Routes.HOME, inclusive = false)
                    if (!popped) {
                        navController.navigate(Routes.HOME) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
                BottomNavTab.HISTORY,
                BottomNavTab.SETTINGS -> {
                    navController.navigate(tab.route) {
                        popUpTo(Routes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    onboardingCompleted = onboardingCompleted,
                    onNavigateToWelcome = {
                        navController.navigate(Routes.WELCOME) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    },
                    onNavigateToHome = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.WELCOME) {
                WelcomeScreen(
                    onGetStarted = {
                        viewModel.completeOnboarding()
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.WELCOME) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.HOME) {
                HomeScreen(
                    summary = dailySummary,
                    goal = nutritionGoal,
                    recentEntries = allEntries,
                    onScanFoodClick = { navController.navigate(Routes.SCANNER) },
                    onUploadGalleryClick = {
                        galleryPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onEditGoalsClick = { navController.navigate(Routes.DAILY_GOALS) },
                    onSeeAllHistoryClick = { onBottomTabSelected(BottomNavTab.HISTORY) },
                    onEntryClick = { id -> navController.navigate(Routes.foodDetail(id)) },
                    onSelectTab = onBottomTabSelected
                )
            }

            composable(Routes.SCANNER) {
                ScannerScreen(
                    onBack = { navController.popBackStack() },
                    onImageCaptured = { uri ->
                        viewModel.onImageSelected(uri)
                        navController.navigate(Routes.IMAGE_PREVIEW)
                    }
                )
            }

            composable(Routes.IMAGE_PREVIEW) {
                val previewUri = when (val s = scanState) {
                    is ScanUiState.Preview -> s.imageUri
                    is ScanUiState.Error -> s.imageUri
                    is ScanUiState.Result -> s.imageUri
                    is ScanUiState.Analyzing -> s.imageUri
                    ScanUiState.Idle -> null
                }
                ImagePreviewScreen(
                    imageUri = previewUri,
                    onBack = { navController.popBackStack() },
                    onRetakePhoto = {
                        navController.navigate(Routes.SCANNER) {
                            popUpTo(Routes.IMAGE_PREVIEW) { inclusive = true }
                        }
                    },
                    onChooseAnotherImage = {
                        galleryPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onAnalyzeFood = {
                        viewModel.analyzeSelectedImage { targetRoute ->
                            navController.navigate(targetRoute) {
                                if (targetRoute != Routes.ANALYZING) {
                                    popUpTo(Routes.ANALYZING) { inclusive = true }
                                }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }

            composable(Routes.ANALYZING) {
                val uri = (scanState as? ScanUiState.Analyzing)?.imageUri
                AnalyzingScreen(
                    imageUri = uri,
                    onCancel = {
                        viewModel.cancelAnalysis()
                        navController.popBackStack()
                    }
                )
            }

            composable(Routes.RESULTS) {
                val resultState = scanState as? ScanUiState.Result
                if (resultState != null) {
                    AnalysisResultsScreen(
                        imageUri = resultState.imageUri,
                        result = resultState.analysis,
                        isSaving = isSaving,
                        onBack = { navController.popBackStack() },
                        onSaveFood = {
                            viewModel.saveCurrentAnalysis(
                                onSaved = {
                                    navController.navigate(Routes.SAVE_CONFIRMATION) {
                                        popUpTo(Routes.RESULTS) { inclusive = true }
                                    }
                                },
                                onError = { /* snackbar shown by ViewModel */ }
                            )
                        },
                        onScanAnother = {
                            viewModel.resetScanState()
                            navController.navigate(Routes.SCANNER) {
                                popUpTo(Routes.HOME) { inclusive = false }
                            }
                        },
                        onBackToHome = {
                            viewModel.resetScanState()
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.HOME) { inclusive = true }
                            }
                        }
                    )
                } else {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                }
            }

            composable(Routes.SAVE_CONFIRMATION) {
                SaveConfirmationScreen(
                    onViewHistory = {
                        viewModel.resetScanState()
                        navController.navigate(Routes.HISTORY) {
                            popUpTo(Routes.HOME) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    onBackToHome = {
                        viewModel.resetScanState()
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.STATUS_ERROR) {
                val errState = scanState as? ScanUiState.Error ?: ScanUiState.Error(
                    imageUri = null,
                    kind = ScanErrorKind.API_FAILURE,
                    title = "Analysis unavailable",
                    message = "Please select a meal photo and try again."
                )
                StatusErrorScreen(
                    errorState = errState,
                    onRetry = {
                        viewModel.analyzeSelectedImage { targetRoute ->
                            navController.navigate(targetRoute) {
                                if (targetRoute != Routes.ANALYZING) {
                                    popUpTo(Routes.ANALYZING) { inclusive = true }
                                }
                                launchSingleTop = true
                            }
                        }
                    },
                    onViewUncertainEstimate = {
                        viewModel.viewUncertainEstimate {
                            navController.navigate(Routes.RESULTS) {
                                popUpTo(Routes.STATUS_ERROR) { inclusive = true }
                            }
                        }
                    },
                    onChooseAnotherPhoto = {
                        navController.navigate(Routes.SCANNER) {
                            popUpTo(Routes.HOME) { inclusive = false }
                        }
                    },
                    onBackToHome = {
                        viewModel.resetScanState()
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.HISTORY) {
                ScanHistoryScreen(
                    entries = filteredHistory,
                    searchQuery = searchQuery,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onEntryClick = { id -> navController.navigate(Routes.foodDetail(id)) },
                    onDeleteEntry = { id -> viewModel.deleteFoodEntry(id) },
                    onScanFoodClick = { navController.navigate(Routes.SCANNER) },
                    onSelectTab = onBottomTabSelected
                )
            }

            composable(
                route = Routes.FOOD_DETAIL,
                arguments = listOf(navArgument("entryId") { type = NavType.LongType })
            ) { backStackEntry ->
                val entryId = backStackEntry.arguments?.getLong("entryId") ?: -1L
                val entry by viewModel.observeEntryById(entryId).collectAsState(initial = null)
                FoodDetailScreen(
                    entry = entry,
                    onBack = { navController.popBackStack() },
                    onDelete = { id ->
                        viewModel.deleteFoodEntry(id) {
                            navController.popBackStack()
                        }
                    }
                )
            }

            composable(Routes.DAILY_GOALS) {
                DailyGoalsScreen(
                    currentGoal = nutritionGoal,
                    summary = dailySummary,
                    onBack = { navController.popBackStack() },
                    onSaveGoal = { cal, pro, carb, fat, onError ->
                        viewModel.saveNutritionGoal(
                            calories = cal,
                            protein = pro,
                            carbs = carb,
                            fat = fat,
                            onSaved = { navController.popBackStack() },
                            onError = onError
                        )
                    }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    goal = nutritionGoal,
                    onOpenDailyGoals = { navController.navigate(Routes.DAILY_GOALS) },
                    onOpenPrivacy = { navController.navigate(Routes.PRIVACY) },
                    onOpenAbout = { navController.navigate(Routes.ABOUT) },
                    onSelectTab = onBottomTabSelected
                )
            }

            composable(Routes.PRIVACY) {
                PrivacyScreen(onBack = { navController.popBackStack() })
            }

            composable(Routes.ABOUT) {
                AboutScreen(onBack = { navController.popBackStack() })
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 76.dp, start = 16.dp, end = 16.dp)
        )
    }
}
