package com.macrofit.app.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.macrofit.app.R
import com.macrofit.app.components.MacroFitPrimaryButton
import com.macrofit.app.components.PillTag
import com.macrofit.app.components.ViewfinderCornerOverlay
import com.macrofit.app.presentation.theme.MacroFitColors

@Composable
fun WelcomeScreen(onGetStarted: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MacroFitColors.LightBackground)
            .systemBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.macrofit_logo),
                    contentDescription = "MacroFit Logo",
                    modifier = Modifier.size(30.dp)
                )
                Text(
                    text = "MacroFit",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                    color = MacroFitColors.TextPrimary
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(21.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.welcome_meal_hero),
                    contentDescription = "Healthy fitness meal",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                ViewfinderCornerOverlay()
                PillTag(
                    text = "POINT. SCAN. KNOW.",
                    backgroundColor = MacroFitColors.NeonLime,
                    textColor = MacroFitColors.TextPrimary,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 24.dp, bottom = 22.dp)
                )
            }

            Text(
                text = "Know What's on\nYour Plate.",
                style = MaterialTheme.typography.displayMedium,
                color = MacroFitColors.TextPrimary
            )

            Text(
                text = "Take or upload a meal photo to identify your food and track estimated calories, protein, carbs, and fat for your fitness goals.",
                style = MaterialTheme.typography.bodyMedium,
                color = MacroFitColors.TextMuted
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FeatureHighlightRow(Icons.Rounded.AutoAwesome, "AI Food Recognition")
                FeatureHighlightRow(Icons.Rounded.BarChart, "Calorie & Macronutrient Tracking")
                FeatureHighlightRow(Icons.Rounded.History, "Daily Goals & Scan History")
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MacroFitPrimaryButton(
                text = "Get Started",
                onClick = onGetStarted
            )
            Text(
                text = "Scan. Track. Get Fit.",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MacroFitColors.TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FeatureHighlightRow(icon: ImageVector, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MacroFitColors.TextPrimary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
            color = MacroFitColors.TextPrimary
        )
    }
}
