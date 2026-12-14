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
import com.clonebot.studio.ui.theme.EmeraldActive
import com.clonebot.studio.ui.theme.NeonCyan
import com.clonebot.studio.ui.viewmodel.CloneStudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExecutionLogsScreen(viewModel: CloneStudioViewModel) {
    val logs by viewModel.logs.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Execution Run Logs") },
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
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(logs) { log ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(log.instanceId, color = NeonCyan, style = MaterialTheme.typography.labelMedium)
                                Text(log.status, color = if (log.status == "SUCCESS") EmeraldActive else Color.Yellow, style = MaterialTheme.typography.labelSmall)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(log.message, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
