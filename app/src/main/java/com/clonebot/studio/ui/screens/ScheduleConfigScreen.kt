package com.clonebot.studio.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.clonebot.studio.ui.theme.DeepSlate
import com.clonebot.studio.ui.viewmodel.CloneStudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleConfigScreen(viewModel: CloneStudioViewModel) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Schedule Config") },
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
            Text("Scheduler configuration panel", modifier = Modifier.padding(16.dp))
        }
    }
}
