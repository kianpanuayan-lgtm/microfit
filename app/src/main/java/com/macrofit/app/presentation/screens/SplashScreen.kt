package com.macrofit.app.presentation.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.macrofit.app.R
import com.macrofit.app.presentation.theme.MacroFitColors
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onboardingCompleted: Boolean?,
    onNavigateToWelcome: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    var minDurationElapsed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(2200L)
        minDurationElapsed = true
    }

    LaunchedEffect(minDurationElapsed, onboardingCompleted) {
        if (minDurationElapsed && onboardingCompleted != null) {
            if (onboardingCompleted) onNavigateToHome() else onNavigateToWelcome()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_progress")
    val offsetFraction by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar_offset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MacroFitColors.PureBlack)
            .systemBarsPadding()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.macrofit_logo),
                contentDescription = "MacroFit Logo",
                modifier = Modifier.size(88.dp)
            )
            Text(
                text = "MEAL SCANNER",
                style = MaterialTheme.typography.labelSmall,
                color = MacroFitColors.NeonLime
            )
            Text(
                text = "MacroFit",
                style = MaterialTheme.typography.displayLarge,
                color = MacroFitColors.PureWhite
            )
            Text(
                text = "Scan. Track. Get Fit.",
                style = MaterialTheme.typography.bodyLarge,
                color = MacroFitColors.TextOnDarkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .width(74.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(MacroFitColors.DarkSurface)
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = (36f * offsetFraction).dp)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MacroFitColors.NeonLime)
                )
            }
        }
    }
}
