package com.macrofit.app.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CenterFocusWeak
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.macrofit.app.model.FoodEntry
import com.macrofit.app.presentation.theme.MacroFitColors
import com.macrofit.app.utils.DateUtils
import java.io.File

@Composable
fun MacroFitPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MacroFitColors.NeonLime,
            contentColor = MacroFitColors.PureBlack,
            disabledContainerColor = MacroFitColors.ProgressTrack,
            disabledContentColor = MacroFitColors.TextMuted
        ),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MacroFitOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    darkSurface: Boolean = false,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(
            1.dp,
            if (darkSurface) MacroFitColors.DarkOutlineBorder else MacroFitColors.LightOutlineBorder
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (darkSurface) MacroFitColors.DarkOutlineFill else MacroFitColors.PureWhite,
            contentColor = if (darkSurface) MacroFitColors.PureWhite else MacroFitColors.PureBlack
        ),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MacroFitTopBar(
    title: String,
    onBack: () -> Unit,
    darkSurface: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = if (darkSurface) MacroFitColors.DarkSurface else MacroFitColors.PureWhite,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = if (darkSurface) MacroFitColors.PureWhite else MacroFitColors.TextPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
            color = if (darkSurface) MacroFitColors.PureWhite else MacroFitColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

enum class BottomNavTab(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Home", Icons.Rounded.Home),
    SCAN("scanner", "Scan", Icons.Rounded.CenterFocusWeak),
    HISTORY("history", "History", Icons.Rounded.History),
    SETTINGS("settings", "Settings", Icons.Rounded.Settings)
}

@Composable
fun MacroFitBottomBar(
    activeTab: BottomNavTab,
    onSelectTab: (BottomNavTab) -> Unit
) {
    Surface(
        color = MacroFitColors.PureWhite,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                        .clickable { onSelectTab(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(54.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) MacroFitColors.NeonLime else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) MacroFitColors.PureBlack else MacroFitColors.NavInactive,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tab.label,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) MacroFitColors.PureBlack else MacroFitColors.NavInactive,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun MacroProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    trackColor: Color = MacroFitColors.ProgressTrack,
    fillColor: Color = MacroFitColors.NeonLime
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(fillColor)
        )
    }
}

@Composable
fun PillTag(
    text: String,
    backgroundColor: Color = MacroFitColors.SoftLimeTint,
    textColor: Color = MacroFitColors.TextPrimary,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun FoodEntryRow(
    entry: FoodEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MacroFitColors.PureWhite,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val imageFile = entry.imagePath.takeIf { it.isNotBlank() }?.let { File(it) }
            if (imageFile != null && imageFile.exists()) {
                AsyncImage(
                    model = imageFile,
                    contentDescription = entry.foodName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 54.dp, height = 49.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(width = 54.dp, height = 49.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MacroFitColors.SoftLimeTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Restaurant,
                        contentDescription = null,
                        tint = MacroFitColors.TextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = entry.foodName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MacroFitColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${DateUtils.formatScanTimestamp(entry.scannedAt)} · ${entry.calories} kcal",
                    style = MaterialTheme.typography.labelMedium,
                    color = MacroFitColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "P ${entry.protein.toInt()}g · C ${entry.carbohydrates.toInt()}g · F ${entry.fat.toInt()}g",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                    color = MacroFitColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "View details",
                tint = MacroFitColors.TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun StatusStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    iconBackground: Color = MacroFitColors.SoftLimeTint,
    iconTint: Color = MacroFitColors.TextPrimary,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(19.dp),
        color = MacroFitColors.PureWhite,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(CircleShape)
                    .background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(40.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 27.sp),
                color = MacroFitColors.TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MacroFitColors.TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ViewfinderCornerOverlay(
    modifier: Modifier = Modifier,
    color: Color = MacroFitColors.NeonLime
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val stroke = 3.dp.toPx()
        val cornerLen = 28.dp.toPx()
        val pad = 16.dp.toPx()
        val w = size.width
        val h = size.height

        // Top-left
        drawLine(color, Offset(pad, pad), Offset(pad + cornerLen, pad), stroke, StrokeCap.Round)
        drawLine(color, Offset(pad, pad), Offset(pad, pad + cornerLen), stroke, StrokeCap.Round)
        // Top-right
        drawLine(color, Offset(w - pad, pad), Offset(w - pad - cornerLen, pad), stroke, StrokeCap.Round)
        drawLine(color, Offset(w - pad, pad), Offset(w - pad, pad + cornerLen), stroke, StrokeCap.Round)
        // Bottom-left
        drawLine(color, Offset(pad, h - pad), Offset(pad + cornerLen, h - pad), stroke, StrokeCap.Round)
        drawLine(color, Offset(pad, h - pad), Offset(pad, h - pad - cornerLen), stroke, StrokeCap.Round)
        // Bottom-right
        drawLine(color, Offset(w - pad, h - pad), Offset(w - pad - cornerLen, h - pad), stroke, StrokeCap.Round)
        drawLine(color, Offset(w - pad, h - pad), Offset(w - pad, h - pad - cornerLen), stroke, StrokeCap.Round)
    }
}
