package com.macrofit.app.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.macrofit.app.R
import com.macrofit.app.components.BottomNavTab
import com.macrofit.app.components.FoodEntryRow
import com.macrofit.app.components.MacroFitBottomBar
import com.macrofit.app.components.MacroFitOutlineButton
import com.macrofit.app.components.MacroFitPrimaryButton
import com.macrofit.app.components.MacroProgressBar
import com.macrofit.app.components.PillTag
import com.macrofit.app.model.DailyNutritionSummary
import com.macrofit.app.model.FoodEntry
import com.macrofit.app.model.NutritionGoal
import com.macrofit.app.presentation.theme.MacroFitColors
import kotlin.math.abs

@Composable
fun HomeScreen(
    summary: DailyNutritionSummary,
    goal: NutritionGoal,
    recentEntries: List<FoodEntry>,
    onScanFoodClick: () -> Unit,
    onUploadGalleryClick: () -> Unit,
    onEditGoalsClick: () -> Unit,
    onSeeAllHistoryClick: () -> Unit,
    onEntryClick: (Long) -> Unit,
    onSelectTab: (BottomNavTab) -> Unit
) {
    Scaffold(
        containerColor = MacroFitColors.LightBackground,
        bottomBar = {
            MacroFitBottomBar(
                activeTab = BottomNavTab.HOME,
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
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            // Greeting header (matches Figma 03 · Home)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.macrofit_logo),
                            contentDescription = "MacroFit",
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "MACROFIT",
                            style = MaterialTheme.typography.labelSmall,
                            color = MacroFitColors.TextMuted
                        )
                    }
                    Text(
                        text = "Hello, Food Explorer!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MacroFitColors.TextPrimary
                    )
                    Text(
                        text = "Let's understand your food today.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MacroFitColors.TextMuted
                    )
                }

                Surface(
                    onClick = { onSelectTab(BottomNavTab.SETTINGS) },
                    shape = CircleShape,
                    color = MacroFitColors.PureWhite,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Settings",
                            tint = MacroFitColors.TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Dark Analyze Your Food feature card (matches Figma 03 · Home)
            Surface(
                shape = RoundedCornerShape(19.dp),
                color = MacroFitColors.DarkCanvas,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "MEAL SCANNER",
                                style = MaterialTheme.typography.labelSmall,
                                color = MacroFitColors.NeonLime
                            )
                            Text(
                                text = "Analyze Your Food",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MacroFitColors.PureWhite
                            )
                            Text(
                                text = "Snap a photo for an AI estimate.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MacroFitColors.TextOnDarkMuted
                            )
                        }
                        Image(
                            painter = painterResource(id = R.drawable.welcome_meal_hero),
                            contentDescription = "Sample meal",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(13.dp))
                        )
                    }

                    MacroFitPrimaryButton(
                        text = "Scan Food Now",
                        onClick = onScanFoodClick
                    )
                    MacroFitOutlineButton(
                        text = "Upload from Gallery",
                        onClick = onUploadGalleryClick,
                        darkSurface = true
                    )
                }
            }

            // Today's Nutrition card (real Room SQLite totals + Goal progress)
            Surface(
                shape = RoundedCornerShape(19.dp),
                color = MacroFitColors.PureWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Today's nutrition",
                            style = MaterialTheme.typography.titleMedium,
                            color = MacroFitColors.TextPrimary
                        )
                        PillTag(
                            text = "EDIT GOALS",
                            backgroundColor = MacroFitColors.SoftLimeTint,
                            textColor = MacroFitColors.TextPrimary,
                            modifier = Modifier.clickable { onEditGoalsClick() }
                        )
                    }

                    // Calorie summary row: Consumed / Goal / Remaining
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "${summary.totalCalories}",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = MacroFitColors.TextPrimary
                            )
                            Text(
                                text = "of ${goal.dailyCalorieGoal} kcal goal",
                                style = MaterialTheme.typography.labelMedium,
                                color = MacroFitColors.TextMuted
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            val remainingLabel = if (summary.remainingCalories >= 0) {
                                "${summary.remainingCalories} kcal left"
                            } else {
                                "${abs(summary.remainingCalories)} kcal over"
                            }
                            Text(
                                text = remainingLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (summary.remainingCalories >= 0) {
                                    MacroFitColors.TextPrimary
                                } else {
                                    MacroFitColors.DangerRed
                                }
                            )
                            Text(
                                text = "${summary.mealCount} meal${if (summary.mealCount == 1) "" else "s"} logged today",
                                style = MaterialTheme.typography.labelMedium,
                                color = MacroFitColors.TextMuted
                            )
                        }
                    }

                    MacroProgressBar(
                        progress = summary.calorieProgress,
                        fillColor = if (summary.remainingCalories < 0) {
                            MacroFitColors.DangerRed
                        } else {
                            MacroFitColors.NeonLime
                        }
                    )

                    // Macro tracking cards: Protein, Carbs, Fat
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MacroMetricTile(
                            label = "Protein",
                            valueText = "${summary.totalProtein.toInt()} g",
                            targetText = "/ ${goal.dailyProteinGoal}g",
                            progress = summary.proteinProgress,
                            modifier = Modifier.weight(1f)
                        )
                        MacroMetricTile(
                            label = "Carbs",
                            valueText = "${summary.totalCarbohydrates.toInt()} g",
                            targetText = "/ ${goal.dailyCarbohydrateGoal}g",
                            progress = summary.carbohydrateProgress,
                            modifier = Modifier.weight(1f)
                        )
                        MacroMetricTile(
                            label = "Fat",
                            valueText = "${summary.totalFat.toInt()} g",
                            targetText = "/ ${goal.dailyFatGoal}g",
                            progress = summary.fatProgress,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Recent scans section (Figma 03 · Home / I · Home empty)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Recent scans",
                    style = MaterialTheme.typography.titleLarge,
                    color = MacroFitColors.TextPrimary
                )
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { onSeeAllHistoryClick() }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "See all",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MacroFitColors.TextMuted
                    )
                }
            }

            if (recentEntries.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MacroFitColors.PureWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MacroFitColors.SoftLimeTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Restaurant,
                                contentDescription = null,
                                tint = MacroFitColors.TextPrimary
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "No scans saved yet",
                                style = MaterialTheme.typography.titleSmall,
                                color = MacroFitColors.TextPrimary
                            )
                            Text(
                                text = "Scan your first meal or upload a photo to start tracking today's macros.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MacroFitColors.TextMuted
                            )
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recentEntries.take(5).forEach { entry ->
                        FoodEntryRow(
                            entry = entry,
                            onClick = { onEntryClick(entry.id) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun MacroMetricTile(
    label: String,
    valueText: String,
    targetText: String,
    progress: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MacroFitColors.LightBackground)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MacroFitColors.TextMuted
        )
        Text(
            text = valueText,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = MacroFitColors.TextPrimary
        )
        Text(
            text = targetText,
            fontSize = 10.sp,
            color = MacroFitColors.TextMuted
        )
        MacroProgressBar(progress = progress)
    }
}
