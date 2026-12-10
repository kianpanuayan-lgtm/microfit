package com.macrofit.app.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.NoFood
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.macrofit.app.components.MacroFitOutlineButton
import com.macrofit.app.components.MacroFitPrimaryButton
import com.macrofit.app.components.MacroFitTopBar
import com.macrofit.app.components.StatusStateCard
import com.macrofit.app.presentation.theme.MacroFitColors
import com.macrofit.app.viewmodel.ScanErrorKind
import com.macrofit.app.viewmodel.ScanUiState

@Composable
fun StatusErrorScreen(
    errorState: ScanUiState.Error,
    onRetry: () -> Unit,
    onViewUncertainEstimate: () -> Unit,
    onChooseAnotherPhoto: () -> Unit,
    onBackToHome: () -> Unit
) {
    val icon = when (errorState.kind) {
        ScanErrorKind.OFFLINE -> Icons.Rounded.WifiOff
        ScanErrorKind.UNSUPPORTED_IMAGE -> Icons.Rounded.BrokenImage
        ScanErrorKind.NO_FOOD_DETECTED -> Icons.Rounded.NoFood
        ScanErrorKind.UNCERTAIN -> Icons.Rounded.HelpOutline
        ScanErrorKind.DATABASE_ERROR -> Icons.Rounded.Storage
        ScanErrorKind.API_FAILURE -> Icons.Rounded.ErrorOutline
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MacroFitColors.LightBackground)
            .systemBarsPadding()
    ) {
        MacroFitTopBar(title = "Scan status", onBack = onBackToHome, darkSurface = false)

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            StatusStateCard(
                icon = icon,
                title = errorState.title,
                message = errorState.message
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (errorState.kind) {
                ScanErrorKind.UNCERTAIN -> {
                    if (errorState.partialResult != null) {
                        MacroFitPrimaryButton(
                            text = "View Rough Estimate",
                            onClick = onViewUncertainEstimate
                        )
                    }
                    MacroFitOutlineButton(
                        text = "Retake Clearer Photo",
                        onClick = onChooseAnotherPhoto
                    )
                }
                ScanErrorKind.NO_FOOD_DETECTED,
                ScanErrorKind.UNSUPPORTED_IMAGE -> {
                    MacroFitPrimaryButton(
                        text = "Scan Another Photo",
                        onClick = onChooseAnotherPhoto
                    )
                    MacroFitOutlineButton(
                        text = "Back to Home",
                        onClick = onBackToHome
                    )
                }
                else -> {
                    MacroFitPrimaryButton(
                        text = "Try Again",
                        onClick = onRetry
                    )
                    MacroFitOutlineButton(
                        text = "Back to Home",
                        onClick = onBackToHome
                    )
                }
            }
        }
    }
}
