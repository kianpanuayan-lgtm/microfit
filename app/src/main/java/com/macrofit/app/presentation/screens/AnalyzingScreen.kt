package com.macrofit.app.presentation.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.macrofit.app.components.MacroFitTopBar
import com.macrofit.app.components.PillTag
import com.macrofit.app.components.ViewfinderCornerOverlay
import com.macrofit.app.presentation.theme.MacroFitColors

@Composable
fun AnalyzingScreen(
    imageUri: Uri?,
    onCancel: () -> Unit
) {
    BackHandler(onBack = onCancel)

    val infiniteTransition = rememberInfiniteTransition(label = "analyzing_anim")
    val sweepFraction by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line"
    )
    val progressFraction by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "progress_bar"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MacroFitColors.DarkCanvas)
            .systemBarsPadding()
    ) {
        MacroFitTopBar(title = "AI analysis", onBack = onCancel, darkSurface = true)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(245.dp)
                    .clip(RoundedCornerShape(21.dp))
                    .background(MacroFitColors.DarkSurface)
            ) {
                val boxHeight = maxHeight
                if (imageUri != null) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = "Food being analyzed",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                ViewfinderCornerOverlay()
                // Animated neon-lime scan sweep bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .offset(y = boxHeight * sweepFraction)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MacroFitColors.NeonLime)
                )
            }

            PillTag(
                text = "GEMINI IMAGE ANALYSIS",
                backgroundColor = MacroFitColors.DarkSurface,
                textColor = MacroFitColors.NeonLime
            )

            Text(
                text = "Analyzing Your Food...",
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp),
                color = MacroFitColors.PureWhite,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Gemini is identifying your food and estimating its calories and macronutrients.",
                style = MaterialTheme.typography.bodyMedium,
                color = MacroFitColors.TextOnDarkMuted,
                textAlign = TextAlign.Center
            )

            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .width(180.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(MacroFitColors.DarkSurface)
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = (113f * progressFraction).dp)
                        .width(67.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MacroFitColors.NeonLime)
                )
            }
        }
    }
}
