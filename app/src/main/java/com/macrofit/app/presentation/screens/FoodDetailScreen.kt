package com.macrofit.app.presentation.screens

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
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.macrofit.app.components.MacroFitTopBar
import com.macrofit.app.components.MacroProgressBar
import com.macrofit.app.components.PillTag
import com.macrofit.app.components.StatusStateCard
import com.macrofit.app.model.FoodEntry
import com.macrofit.app.presentation.theme.MacroFitColors
import com.macrofit.app.utils.DateUtils
import java.io.File
import kotlin.math.max

@Composable
fun FoodDetailScreen(
    entry: FoodEntry?,
    onBack: () -> Unit,
    onDelete: (Long) -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (entry != null && showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = MacroFitColors.PureWhite,
            title = { Text("Delete saved scan?", color = MacroFitColors.TextPrimary) },
            text = {
                Text(
                    "Remove \"${entry.foodName}\" from your history and update daily totals?",
                    color = MacroFitColors.TextMuted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDelete(entry.id)
                }) {
                    Text("Delete", color = MacroFitColors.DangerRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = MacroFitColors.TextPrimary)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MacroFitColors.LightBackground)
            .systemBarsPadding()
    ) {
        MacroFitTopBar(title = "Food details", onBack = onBack, darkSurface = false)

        if (entry == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                StatusStateCard(
                    icon = Icons.Rounded.Restaurant,
                    title = "Entry not found",
                    message = "This meal scan may have been deleted."
                )
            }
            return
        }

        val maxMacro = max(1.0, maxOf(entry.protein, entry.carbohydrates, entry.fat))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(21.dp))
                    .background(MacroFitColors.SoftLimeTint),
                contentAlignment = Alignment.Center
            ) {
                val file = entry.imagePath.takeIf { it.isNotBlank() }?.let { File(it) }
                if (file != null && file.exists()) {
                    AsyncImage(
                        model = file,
                        contentDescription = entry.foodName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Restaurant,
                        contentDescription = null,
                        tint = MacroFitColors.TextPrimary,
                        modifier = Modifier.size(48.dp)
                    )
                }
                PillTag(
                    text = "${entry.confidence.uppercase()} CONFIDENCE",
                    backgroundColor = MacroFitColors.NeonLime,
                    textColor = MacroFitColors.TextPrimary,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(11.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = entry.foodName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MacroFitColors.TextPrimary
                )
                Text(
                    text = "Scanned ${DateUtils.formatFullDateTime(entry.scannedAt)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MacroFitColors.TextMuted
                )
                if (entry.description.isNotBlank()) {
                    Text(
                        text = entry.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MacroFitColors.TextMuted
                    )
                }
                PillTag(
                    text = "EST. SERVING  /  ${entry.estimatedServingSize.uppercase()}",
                    backgroundColor = MacroFitColors.SoftLimeTint,
                    textColor = MacroFitColors.TextPrimary
                )
            }

            Surface(
                shape = RoundedCornerShape(19.dp),
                color = MacroFitColors.DarkCanvas,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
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
                            text = "${entry.calories}",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = MacroFitColors.NeonLime
                        )
                        Text(
                            text = "kcal",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MacroFitColors.TextOnDarkMuted,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DetailMacroBox("Protein", entry.protein, (entry.protein / maxMacro).toFloat(), Modifier.weight(1f))
                DetailMacroBox("Carbs", entry.carbohydrates, (entry.carbohydrates / maxMacro).toFloat(), Modifier.weight(1f))
                DetailMacroBox("Fat", entry.fat, (entry.fat / maxMacro).toFloat(), Modifier.weight(1f))
            }

            if (entry.insights.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(19.dp),
                    color = MacroFitColors.SoftLimeTint,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Saved nutrition insights",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = MacroFitColors.TextPrimary
                        )
                        entry.insights.forEach { tip ->
                            Text(
                                text = "• $tip",
                                style = MaterialTheme.typography.bodySmall,
                                color = MacroFitColors.TextPrimary
                            )
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Button(
                onClick = { showDeleteDialog = true },
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MacroFitColors.DangerTint,
                    contentColor = MacroFitColors.DangerRed
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Delete Food Entry", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun DetailMacroBox(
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
            Text(label, style = MaterialTheme.typography.labelMedium, color = MacroFitColors.TextMuted)
            Text(
                text = "${grams.toInt()} g",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MacroFitColors.TextPrimary
            )
            MacroProgressBar(progress = ratio)
        }
    }
}
