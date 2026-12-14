package com.clonebot.studio.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.clonebot.studio.ui.theme.CardSlate
import com.clonebot.studio.ui.theme.DeepSlate
import com.clonebot.studio.ui.theme.NeonCyan
import com.clonebot.studio.ui.viewmodel.CloneStudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AITaskPlannerScreen(
    instanceId: String,
    viewModel: CloneStudioViewModel,
    onBack: () -> Unit
) {
    val currentTask by viewModel.currentTask.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    var promptInput by remember { mutableStateOf("") }

    LaunchedEffect(instanceId) {
        viewModel.loadTaskForClone(instanceId)
    }

    LaunchedEffect(currentTask) {
        val task = currentTask
        if (task != null && promptInput.isEmpty()) {
            promptInput = task.prompt
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("AI Task Planner") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = DeepSlate)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(DeepSlate)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = promptInput,
                onValueChange = { promptInput = it },
                label = { Text("Natural Language Automation Instruction") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.generateStepsFromPrompt(instanceId, promptInput) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSlate)
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = DeepSlate)
                    } else {
                        Text("Generate AI Plan", fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = { viewModel.testRunTask(instanceId) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Test Run Now")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Parsed Step Sequence:", style = MaterialTheme.typography.titleMedium, color = Color.White)
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                val steps = currentTask?.steps ?: emptyList()
                itemsIndexed(steps) { index, step ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Step ${index + 1}: ${step.type}", color = NeonCyan, fontWeight = FontWeight.SemiBold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Param: ${step.parameter}", color = Color.LightGray)
                            }
                        }
                    }
                }
            }
        }
    }
}
