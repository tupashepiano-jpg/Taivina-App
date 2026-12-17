package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.LandingScreen
import com.example.ui.LandingViewModel
import com.example.ui.LinkSetupScreen
import com.example.ui.theme.TaivinaMikekaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TaivinaMikekaTheme {
                TaivinaMikekaApp()
            }
        }
    }
}

@Composable
fun TaivinaMikekaApp(
    viewModel: LandingViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.feedbackMessage) {
        val message = uiState.feedbackMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.onDismissFeedback()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState.isSetupVisible,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            label = "screen_switch",
        ) { isSetup ->
            if (isSetup) {
                LinkSetupScreen(
                    uiState = uiState,
                    onBack = viewModel::onCloseSetup,
                    onDraftLinkChanged = viewModel::onDraftLinkChanged,
                    onDraftChannelNameChanged = viewModel::onDraftChannelNameChanged,
                    onDraftCtaPromptChanged = viewModel::onDraftCtaPromptChanged,
                    onDraftButtonLabelChanged = viewModel::onDraftButtonLabelChanged,
                    onDraftWelcomeNoteChanged = viewModel::onDraftWelcomeNoteChanged,
                    onDraftPrefilledMsgChanged = viewModel::onDraftPrefilledMsgChanged,
                    onSaveSetup = viewModel::onSaveSetup,
                    onTestDraftLink = viewModel::onTestDraftLink,
                    onResetDefaults = viewModel::onResetDefaults,
                    onCopyTikTokText = viewModel::onCopyTikTokText,
                    onCopyStandaloneHtml = viewModel::onCopyStandaloneHtml,
                    onShareStandaloneHtml = viewModel::onShareStandaloneHtml,
                )
            } else {
                LandingScreen(
                    config = uiState.config,
                    onJoinWhatsApp = viewModel::onJoinWhatsAppClicked,
                    onOpenSetup = viewModel::onOpenSetup,
                    onCopyLink = viewModel::onCopyLink,
                    onShareChannel = viewModel::onShareChannel,
                )
            }
        }
    }
}
