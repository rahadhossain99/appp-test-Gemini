package com.lumi.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lumi.ai.ui.ChatViewModel
import com.lumi.ai.ui.screens.ChatScreen
import com.lumi.ai.ui.theme.LumiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val chatViewModel: ChatViewModel = viewModel()
            val state by chatViewModel.uiState.collectAsState()

            LumiTheme(
                palette = state.settings.palette,
                darkTheme = state.settings.darkMode
            ) {
                ChatScreen(viewModel = chatViewModel)
            }
        }
    }
}
