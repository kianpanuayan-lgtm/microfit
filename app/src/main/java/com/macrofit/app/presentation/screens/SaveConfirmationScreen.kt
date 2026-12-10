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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.macrofit.app.components.MacroFitOutlineButton
import com.macrofit.app.components.MacroFitPrimaryButton
import com.macrofit.app.components.MacroFitTopBar
import com.macrofit.app.components.StatusStateCard
import com.macrofit.app.presentation.theme.MacroFitColors

@Composable
fun SaveConfirmationScreen(
    onViewHistory: () -> Unit,
    onBackToHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MacroFitColors.LightBackground)
            .systemBarsPadding()
    ) {
        MacroFitTopBar(title = "Analysis saved", onBack = onBackToHome, darkSurface = false)

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            StatusStateCard(
                icon = Icons.Rounded.Check,
                title = "Food Saved Successfully",
                message = "Your meal and nutritional estimate have been saved to your local device database and added to today's totals."
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MacroFitPrimaryButton(
                text = "View Scan History",
                onClick = onViewHistory
            )
            MacroFitOutlineButton(
                text = "Back to Dashboard",
                onClick = onBackToHome
            )
        }
    }
}
