package com.macrofit.app.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.macrofit.app.BuildConfig
import com.macrofit.app.R
import com.macrofit.app.components.BottomNavTab
import com.macrofit.app.components.MacroFitBottomBar
import com.macrofit.app.components.MacroFitTopBar
import com.macrofit.app.model.NutritionGoal
import com.macrofit.app.presentation.theme.MacroFitColors

@Composable
fun SettingsScreen(
    goal: NutritionGoal,
    onOpenDailyGoals: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAbout: () -> Unit,
    onSelectTab: (BottomNavTab) -> Unit
) {
    Scaffold(
        containerColor = MacroFitColors.LightBackground,
        bottomBar = {
            MacroFitBottomBar(
                activeTab = BottomNavTab.SETTINGS,
                onSelectTab = onSelectTab
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "PREFERENCES",
                style = MaterialTheme.typography.labelSmall,
                color = MacroFitColors.TextMuted
            )
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineLarge,
                color = MacroFitColors.TextPrimary
            )

            // Dark MacroFit brand card (exact Figma 10 · Settings)
            Surface(
                shape = RoundedCornerShape(19.dp),
                color = MacroFitColors.DarkCanvas,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.macrofit_logo),
                        contentDescription = "MacroFit Logo",
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "MacroFit",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MacroFitColors.PureWhite
                    )
                    Text(
                        text = "Scan. Track. Get Fit. · Version ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MacroFitColors.TextOnDarkMuted
                    )
                }
            }

            SettingsRowTile(
                icon = Icons.Rounded.TrackChanges,
                title = "Daily nutrition goals",
                subtitle = "${goal.dailyCalorieGoal} kcal · P ${goal.dailyProteinGoal}g · C ${goal.dailyCarbohydrateGoal}g · F ${goal.dailyFatGoal}g",
                onClick = onOpenDailyGoals
            )
            SettingsRowTile(
                icon = Icons.Rounded.Lock,
                title = "Privacy information",
                subtitle = "How food photos and local scans are handled",
                onClick = onOpenPrivacy
            )
            SettingsRowTile(
                icon = Icons.Rounded.WarningAmber,
                title = "AI nutrition disclaimer",
                subtitle = "What visual estimates can and cannot tell you",
                onClick = onOpenAbout
            )
            SettingsRowTile(
                icon = Icons.Rounded.Info,
                title = "About MacroFit",
                subtitle = "Project information · Version ${BuildConfig.VERSION_NAME}",
                onClick = onOpenAbout
            )
        }
    }
}

@Composable
private fun SettingsRowTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MacroFitColors.PureWhite,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MacroFitColors.SoftLimeTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MacroFitColors.TextPrimary,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MacroFitColors.TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MacroFitColors.TextMuted
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MacroFitColors.TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MacroFitColors.LightBackground)
            .systemBarsPadding()
    ) {
        MacroFitTopBar(title = "Privacy information", onBack = onBack, darkSurface = false)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.macrofit_logo),
                contentDescription = "MacroFit Logo",
                modifier = Modifier.size(54.dp)
            )
            Text(
                text = "Your food photos",
                style = MaterialTheme.typography.headlineMedium,
                color = MacroFitColors.TextPrimary
            )
            Text(
                text = "When you tap Analyze Food, your resized meal photo is transmitted securely over HTTPS to Google Gemini API so the AI can identify visible food items and estimate calories and macronutrients.",
                style = MaterialTheme.typography.bodyMedium,
                color = MacroFitColors.TextMuted
            )

            InfoCard(
                title = "Saved scans stay on this device",
                body = "Your saved meal entries, photos, and daily nutrition goals are stored locally on your device using Room SQLite and Android internal storage. You can view your history offline and delete any scan at any time."
            )
            InfoCard(
                title = "Camera & gallery permissions",
                body = "Camera access is requested only when you open the live scanner. You can always use Android Photo Picker to select a meal photo from your gallery without granting camera permission."
            )
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MacroFitColors.LightBackground)
            .systemBarsPadding()
    ) {
        MacroFitTopBar(title = "About MacroFit", onBack = onBack, darkSurface = false)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.macrofit_logo),
                contentDescription = "MacroFit Logo",
                modifier = Modifier.size(54.dp)
            )
            Text(
                text = "MacroFit",
                style = MaterialTheme.typography.headlineMedium,
                color = MacroFitColors.TextPrimary
            )
            Text(
                text = "AI-Powered Food Recognition and Macronutrient Tracking Application for Gym-Goers · Version ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodyMedium,
                color = MacroFitColors.TextMuted
            )

            InfoCard(
                title = "AI Nutrition Disclaimer",
                body = "All calorie, protein, carbohydrate, and fat numbers returned by Gemini are visual estimates only. Hidden ingredients (such as cooking oils, sauces, or exact gram weights) cannot be measured precisely from a photograph. MacroFit is for general fitness awareness and is not medical advice."
            )
            InfoCard(
                title = "Built with Native Android",
                body = "Kotlin, Jetpack Compose, Material 3, CameraX, Room SQLite, DataStore, and Google Gemini Vision API."
            )
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(19.dp),
        color = MacroFitColors.PureWhite,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                color = MacroFitColors.TextPrimary
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MacroFitColors.TextMuted
            )
        }
    }
}
