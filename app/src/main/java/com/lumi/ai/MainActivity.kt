package com.lumi.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lumi.ai.ui.ChatViewModel
import com.lumi.ai.ui.screens.ChatScreen
import com.lumi.ai.ui.theme.LumiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            val viewModel: ChatViewModel = viewModel()
            val state by viewModel.uiState.collectAsState()

            SideEffect {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !state.darkMode
                controller.isAppearanceLightNavigationBars = !state.darkMode
            }

            LumiTheme(
                palette = state.palette,
                darkTheme = state.darkMode
            ) {
                ChatScreen(viewModel = viewModel)
            }
        }
    }
}
