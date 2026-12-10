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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import com.macrofit.app.components.BottomNavTab
import com.macrofit.app.components.FoodEntryRow
import com.macrofit.app.components.MacroFitBottomBar
import com.macrofit.app.components.MacroFitPrimaryButton
import com.macrofit.app.components.StatusStateCard
import com.macrofit.app.model.FoodEntry
import com.macrofit.app.presentation.theme.MacroFitColors

@Composable
fun ScanHistoryScreen(
    entries: List<FoodEntry>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onEntryClick: (Long) -> Unit,
    onDeleteEntry: (Long) -> Unit,
    onScanFoodClick: () -> Unit,
    onSelectTab: (BottomNavTab) -> Unit
) {
    var pendingDeleteEntry by remember { mutableStateOf<FoodEntry?>(null) }

    pendingDeleteEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDeleteEntry = null },
            containerColor = MacroFitColors.PureWhite,
            title = {
                Text(
                    text = "Delete saved scan?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MacroFitColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = "Remove \"${entry.foodName}\" (${entry.calories} kcal) from your scan history and recalculate today's totals?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MacroFitColors.TextMuted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteEntry(entry.id)
                        pendingDeleteEntry = null
                    }
                ) {
                    Text("Delete", color = MacroFitColors.DangerRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteEntry = null }) {
                    Text("Cancel", color = MacroFitColors.TextPrimary)
                }
            }
        )
    }

    Scaffold(
        containerColor = MacroFitColors.LightBackground,
        bottomBar = {
            MacroFitBottomBar(
                activeTab = BottomNavTab.HISTORY,
                onSelectTab = onSelectTab
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "SAVED MEALS",
                style = MaterialTheme.typography.labelSmall,
                color = MacroFitColors.TextMuted
            )
            Text(
                text = "Scan History",
                style = MaterialTheme.typography.headlineLarge,
                color = MacroFitColors.TextPrimary
            )
            Text(
                text = "Find and review your saved nutrition estimates.",
                style = MaterialTheme.typography.bodyMedium,
                color = MacroFitColors.TextMuted
            )

            // Search bar (matches Figma 08 · Scan history / 08B · Search results)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "Search meals",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MacroFitColors.TextMuted
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = MacroFitColors.TextMuted
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = MacroFitColors.TextMuted
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MacroFitColors.PureWhite,
                    unfocusedContainerColor = MacroFitColors.PureWhite,
                    focusedBorderColor = MacroFitColors.TextPrimary,
                    unfocusedBorderColor = MacroFitColors.LightOutlineBorder,
                    focusedTextColor = MacroFitColors.TextPrimary,
                    unfocusedTextColor = MacroFitColors.TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            )

            Text(
                text = "${entries.size} SAVED MEAL${if (entries.size == 1) "" else "S"}",
                style = MaterialTheme.typography.labelSmall,
                color = MacroFitColors.TextMuted
            )

            if (entries.isEmpty()) {
                // Matches Figma F · Empty history
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        StatusStateCard(
                            icon = Icons.Rounded.History,
                            title = if (searchQuery.isBlank()) "No saved scans yet" else "No matching meals",
                            message = if (searchQuery.isBlank()) {
                                "Your saved food scans will appear here so you can review calories and macros anytime — even offline."
                            } else {
                                "No saved meals matched \"$searchQuery\". Try another keyword."
                            }
                        )
                        if (searchQuery.isBlank()) {
                            MacroFitPrimaryButton(
                                text = "Scan Your First Meal",
                                onClick = onScanFoodClick
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(entries, key = { it.id }) { entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FoodEntryRow(
                                entry = entry,
                                onClick = { onEntryClick(entry.id) },
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                onClick = { pendingDeleteEntry = entry },
                                shape = CircleShape,
                                color = MacroFitColors.PureWhite,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete ${entry.foodName}",
                                        tint = MacroFitColors.DangerRed,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
