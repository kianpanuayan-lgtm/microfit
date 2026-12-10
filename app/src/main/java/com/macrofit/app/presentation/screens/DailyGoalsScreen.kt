package com.macrofit.app.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.macrofit.app.components.MacroFitPrimaryButton
import com.macrofit.app.components.MacroFitTopBar
import com.macrofit.app.components.MacroProgressBar
import com.macrofit.app.model.DailyNutritionSummary
import com.macrofit.app.model.NutritionGoal
import com.macrofit.app.presentation.theme.MacroFitColors

@Composable
fun DailyGoalsScreen(
    currentGoal: NutritionGoal,
    summary: DailyNutritionSummary,
    onBack: () -> Unit,
    onSaveGoal: (calories: Int, protein: Int, carbs: Int, fat: Int, onError: (String) -> Unit) -> Unit
) {
    var calorieText by remember(currentGoal) { mutableStateOf(currentGoal.dailyCalorieGoal.toString()) }
    var proteinText by remember(currentGoal) { mutableStateOf(currentGoal.dailyProteinGoal.toString()) }
    var carbsText by remember(currentGoal) { mutableStateOf(currentGoal.dailyCarbohydrateGoal.toString()) }
    var fatText by remember(currentGoal) { mutableStateOf(currentGoal.dailyFatGoal.toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MacroFitColors.LightBackground)
            .systemBarsPadding()
    ) {
        MacroFitTopBar(title = "Daily nutrition goals", onBack = onBack, darkSurface = false)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Set your personal daily targets. Progress on your dashboard updates immediately from your saved meals.",
                style = MaterialTheme.typography.bodyMedium,
                color = MacroFitColors.TextMuted
            )

            // Current Today's Progress card
            Surface(
                shape = RoundedCornerShape(19.dp),
                color = MacroFitColors.PureWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Today's progress",
                        style = MaterialTheme.typography.titleMedium,
                        color = MacroFitColors.TextPrimary
                    )
                    GoalProgressRow("Calories", "${summary.totalCalories} / ${currentGoal.dailyCalorieGoal} kcal", summary.calorieProgress)
                    GoalProgressRow("Protein", "${summary.totalProtein.toInt()} / ${currentGoal.dailyProteinGoal} g", summary.proteinProgress)
                    GoalProgressRow("Carbohydrates", "${summary.totalCarbohydrates.toInt()} / ${currentGoal.dailyCarbohydrateGoal} g", summary.carbohydrateProgress)
                    GoalProgressRow("Fat", "${summary.totalFat.toInt()} / ${currentGoal.dailyFatGoal} g", summary.fatProgress)
                }
            }

            // Editable goal fields
            Surface(
                shape = RoundedCornerShape(19.dp),
                color = MacroFitColors.PureWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Personal targets",
                        style = MaterialTheme.typography.titleMedium,
                        color = MacroFitColors.TextPrimary
                    )
                    GoalInputField("Daily Calorie Goal (kcal)", calorieText) {
                        calorieText = it.filter(Char::isDigit)
                        errorMessage = null
                    }
                    GoalInputField("Daily Protein Goal (g)", proteinText) {
                        proteinText = it.filter(Char::isDigit)
                        errorMessage = null
                    }
                    GoalInputField("Daily Carbohydrate Goal (g)", carbsText) {
                        carbsText = it.filter(Char::isDigit)
                        errorMessage = null
                    }
                    GoalInputField("Daily Fat Goal (g)", fatText) {
                        fatText = it.filter(Char::isDigit)
                        errorMessage = null
                    }
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MacroFitColors.DangerRed
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MacroFitColors.SoftLimeTint,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Note: MacroFit uses your own entered targets and does not prescribe medical nutrition requirements. Consult a registered dietitian for personalized clinical advice.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MacroFitColors.TextPrimary,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            MacroFitPrimaryButton(
                text = "Save Daily Goals",
                onClick = {
                    val cal = calorieText.toIntOrNull()
                    val pro = proteinText.toIntOrNull()
                    val carb = carbsText.toIntOrNull()
                    val fat = fatText.toIntOrNull()
                    if (cal == null || pro == null || carb == null || fat == null) {
                        errorMessage = "Please enter valid whole numbers for all four targets."
                        return@MacroFitPrimaryButton
                    }
                    onSaveGoal(cal, pro, carb, fat) { err -> errorMessage = err }
                }
            )
        }
    }
}

@Composable
private fun GoalProgressRow(label: String, value: String, progress: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MacroFitColors.TextMuted)
            Text(value, style = MaterialTheme.typography.bodySmall, color = MacroFitColors.TextPrimary)
        }
        MacroProgressBar(progress = progress)
    }
}

@Composable
private fun GoalInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MacroFitColors.TextPrimary,
            unfocusedBorderColor = MacroFitColors.LightOutlineBorder,
            focusedLabelColor = MacroFitColors.TextPrimary
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
