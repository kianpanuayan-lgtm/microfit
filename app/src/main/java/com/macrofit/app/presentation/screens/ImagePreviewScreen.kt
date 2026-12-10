package com.macrofit.app.presentation.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.macrofit.app.components.MacroFitOutlineButton
import com.macrofit.app.components.MacroFitPrimaryButton
import com.macrofit.app.components.MacroFitTopBar
import com.macrofit.app.components.PillTag
import com.macrofit.app.presentation.theme.MacroFitColors

@Composable
fun ImagePreviewScreen(
    imageUri: Uri?,
    onBack: () -> Unit,
    onRetakePhoto: () -> Unit,
    onChooseAnotherImage: () -> Unit,
    onAnalyzeFood: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MacroFitColors.DarkCanvas)
            .systemBarsPadding()
    ) {
        MacroFitTopBar(title = "Image preview", onBack = onBack, darkSurface = true)

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(21.dp))
                    .background(MacroFitColors.DarkSurface)
            ) {
                if (imageUri != null) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = "Selected meal photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                PillTag(
                    text = "SELECTED PHOTO",
                    backgroundColor = MacroFitColors.NeonLime,
                    textColor = MacroFitColors.TextPrimary,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(13.dp)
                )
            }

            Text(
                text = "Make sure the food is clearly visible.",
                style = MaterialTheme.typography.titleMedium,
                color = MacroFitColors.PureWhite
            )
            Text(
                text = "A clear, well-lit image helps Gemini recognize your meal and estimate nutrition more accurately.",
                style = MaterialTheme.typography.bodyMedium,
                color = MacroFitColors.TextOnDarkMuted
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MacroFitOutlineButton(
                    text = "Retake Photo",
                    onClick = onRetakePhoto,
                    darkSurface = true,
                    modifier = Modifier.weight(1f)
                )
                MacroFitOutlineButton(
                    text = "Choose Another",
                    onClick = onChooseAnotherImage,
                    darkSurface = true,
                    modifier = Modifier.weight(1f)
                )
            }
            MacroFitPrimaryButton(
                text = "Analyze Food",
                onClick = onAnalyzeFood,
                enabled = imageUri != null
            )
        }
    }
}
