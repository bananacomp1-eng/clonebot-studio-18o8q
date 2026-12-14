package com.clonebot.studio.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.clonebot.studio.ui.theme.CardSlate
import com.clonebot.studio.ui.theme.DeepSlate
import com.clonebot.studio.ui.theme.NeonCyan
import com.clonebot.studio.ui.viewmodel.CloneStudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchedulesMasterScreen(viewModel: CloneStudioViewModel) {
    val clones by viewModel.clones.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Active Automation Schedules") },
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
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(clones) { clone ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(clone.label, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Status: ${clone.lastStatus}", color = NeonCyan)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Armed state: ${if (clone.isArmed) "Active Background Loop" else "Disarmed"}", color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}
