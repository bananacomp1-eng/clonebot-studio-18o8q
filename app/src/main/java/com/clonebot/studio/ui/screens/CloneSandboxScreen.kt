package com.clonebot.studio.ui.screens

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.clonebot.studio.services.FloatingOverlayManager
import com.clonebot.studio.ui.theme.DeepSlate
import com.clonebot.studio.ui.theme.NeonCyan
import com.clonebot.studio.ui.viewmodel.CloneStudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloneSandboxScreen(
    instanceId: String,
    viewModel: CloneStudioViewModel,
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.value
    val overlayManager = remember { FloatingOverlayManager(context) }
    var isOverlayActive by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            overlayManager.hideOverlay()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Sandbox Runner ($instanceId)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        if (isOverlayActive) {
                            overlayManager.hideOverlay()
                            isOverlayActive = false
                        } else {
                            overlayManager.showOverlay(
                                instanceName = instanceId.takeLast(10),
                                statusText = "Manual / AI Coexistence Active",
                                onPauseTakeover = { },
                                onStop = { isOverlayActive = false }
                            )
                            isOverlayActive = true
                        }
                    }) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Toggle Overlay", tint = NeonCyan)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = DeepSlate)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(DeepSlate)
        ) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        webViewClient = WebViewClient()
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        loadUrl("https://lite.duckduckgo.com")
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
