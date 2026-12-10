package com.macrofit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.macrofit.app.navigation.MacroFitNavHost
import com.macrofit.app.presentation.theme.MacroFitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MacroFitTheme {
                MacroFitNavHost()
            }
        }
    }
}
