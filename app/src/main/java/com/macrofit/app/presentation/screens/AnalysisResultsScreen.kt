package com.macrofit.app.presentation.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.macrofit.app.components.MacroFitOutlineButton
import com.macrofit.app.components.MacroFitPrimaryButton
import com.macrofit.app.components.MacroFitTopBar
import com.macrofit.app.components.MacroProgressBar
import com.macrofit.app.components.PillTag
import com.macrofit.app.model.FoodAnalysisResult
import com.macrofit.app.presentation.theme.MacroFitColors
import kotlin.math.max

@Composable
fun AnalysisResultsScreen(
    imageUri: Uri?,
    result: FoodAnalysisResult,
    isSaving: Boolean,
    onBack: () -> Unit,
    onSaveFood: () -> Unit,
    onScanAnother: () -> Unit,
    onBackToHome: () -> Unit
) {
    val maxMacro = max(1.0, maxOf(result.proteinG, result.carbohydratesG, result.fatG))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MacroFitColors.LightBackground)
            .systemBarsPadding()
    ) {
        MacroFitTopBar(title = "Analysis results", onBack = onBack, darkSurface = false)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Meal photo with confidence tag (matches Figma 07 · Analysis results)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(21.dp))
                    .background(MacroFitColors.DarkSurface)
            ) {
                if (imageUri != null) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = result.foodName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                PillTag(
                    text = "${result.confidence.label.uppercase()} CONFIDENCE",
                    backgroundColor = MacroFitColors.NeonLime,
                    textColor = MacroFitColors.TextPrimary,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(11.dp)
                )
            }

            // Food identification
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = result.foodName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MacroFitColors.TextPrimary
                )
                Text(
                    text = result.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MacroFitColors.TextMuted
                )
                PillTag(
                    text = "EST. SERVING  /  ${result.estimatedServingSize.uppercase()}",
                    backgroundColor = MacroFitColors.SoftLimeTint,
                    textColor = MacroFitColors.TextPrimary
                )
            }

            // Dark Estimated Calories card (exact Figma 07)
            Surface(
                shape = RoundedCornerShape(19.dp),
                color = MacroFitColors.DarkCanvas,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ESTIMATED ENERGY",
                            style = MaterialTheme.typography.labelSmall,
                            color = MacroFitColors.TextOnDarkMuted
                        )
                        Icon(
                            imageVector = Icons.Rounded.BarChart,
                            contentDescription = null,
                            tint = MacroFitColors.NeonLime,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${result.caloriesKcal}",
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            color = MacroFitColors.NeonLime
                        )
                        Text(
                            text = "kcal",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MacroFitColors.TextOnDarkMuted,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }
            }

            // 3 Macronutrient cards (Protein, Carbohydrates, Fat)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResultMacroCard(
                    label = "Protein",
                    grams = result.proteinG,
                    ratio = (result.proteinG / maxMacro).toFloat(),
                    modifier = Modifier.weight(1f)
                )
                ResultMacroCard(
                    label = "Carbs",
                    grams = result.carbohydratesG,
                    ratio = (result.carbohydratesG / maxMacro).toFloat(),
                    modifier = Modifier.weight(1f)
                )
                ResultMacroCard(
                    label = "Fat",
                    grams = result.fatG,
                    ratio = (result.fatG / maxMacro).toFloat(),
                    modifier = Modifier.weight(1f)
                )
            }

            // AI-generated insights (Soft Lime card)
            Surface(
                shape = RoundedCornerShape(19.dp),
                color = MacroFitColors.SoftLimeTint,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "AI-generated insights",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = MacroFitColors.TextPrimary
                    )
                    result.insights.forEach { insight ->
                        Text(
                            text = "• $insight",
                            style = MaterialTheme.typography.bodySmall,
                            color = MacroFitColors.TextPrimary
                        )
                    }
                }
            }

            // Nutrition disclaimer (White card)
            Surface(
                shape = RoundedCornerShape(19.dp),
                color = MacroFitColors.PureWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "About these estimates",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MacroFitColors.TextPrimary
                    )
                    Text(
                        text = result.disclaimer,
                        style = MaterialTheme.typography.labelMedium,
                        color = MacroFitColors.TextMuted
                    )
                }
            }
        }

        // Bottom actions (exact Figma 07)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MacroFitPrimaryButton(
                text = if (isSaving) "Saving..." else "Save Food",
                onClick = onSaveFood,
                enabled = !isSaving
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MacroFitOutlineButton(
                    text = "Scan Another",
                    onClick = onScanAnother,
                    modifier = Modifier.weight(1f)
                )
                MacroFitOutlineButton(
                    text = "Back to Home",
                    onClick = onBackToHome,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ResultMacroCard(
    label: String,
    grams: Double,
    ratio: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(19.dp),
        color = MacroFitColors.PureWhite,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                color = MacroFitColors.TextMuted
            )
            Text(
                text = "${grams.toInt()} g",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = MacroFitColors.TextPrimary
            )
            MacroProgressBar(progress = ratio)
        }
    }
}
