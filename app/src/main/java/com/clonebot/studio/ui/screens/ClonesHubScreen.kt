package com.clonebot.studio.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clonebot.studio.data.CloneInstance
import com.clonebot.studio.ui.theme.CardSlate
import com.clonebot.studio.ui.theme.DeepSlate
import com.clonebot.studio.ui.theme.EmeraldActive
import com.clonebot.studio.ui.theme.NeonCyan
import com.clonebot.studio.ui.viewmodel.CloneStudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClonesHubScreen(
    viewModel: CloneStudioViewModel,
    onOpenSandbox: (String) -> Unit,
    onOpenAiTask: (String) -> Unit,
    onOpenPermissions: () -> Unit
) {
    val clones by viewModel.clones.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("CloneBot Studio", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onOpenPermissions) {
                        Icon(Icons.Rounded.Security, contentDescription = "Permissions", tint = NeonCyan)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = DeepSlate)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = NeonCyan,
                contentColor = DeepSlate
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Clone")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(DeepSlate)
        ) {
            if (clones.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No clone instances active.", color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { showCreateDialog = true }) {
                        Text("Create First Clone")
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(1),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(clones) { clone ->
                        CloneCard(
                            clone = clone,
                            onOpenApp = { onOpenSandbox(clone.instanceId) },
                            onAiTask = { onOpenAiTask(clone.instanceId) },
                            onToggleArm = { armed -> viewModel.toggleArmClone(clone.instanceId, armed) },
                            onDelete = { viewModel.deleteClone(clone.instanceId) }
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CloneCreationDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, pkg, color, qty ->
                viewModel.createClones(name, pkg, color, qty)
                showCreateDialog = false
            }
        )
    }
}

@Composable
fun CloneCard(
    clone: CloneInstance,
    onOpenApp: () -> Unit,
    onAiTask: () -> Unit,
    onToggleArm: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = CardSlate),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(if (clone.isArmed) EmeraldActive else Color.Gray)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = clone.label,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Stop, contentDescription = "Delete", tint = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Isolated DB: instance_${clone.instanceId.takeLast(6)}.db",
                style = MaterialTheme.typography.labelSmall,
                color = NeonCyan
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Status: ${clone.lastStatus}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.LightGray
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenApp,
                    modifier = Modifier.weight(1.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSlate)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Open App")
                }

                OutlinedButton(
                    onClick = onAiTask,
                    modifier = Modifier.weight(1.dp)
                ) {
                    Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("AI Task")
                }

                Button(
                    onClick = { onToggleArm(!clone.isArmed) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (clone.isArmed) Color(0xFFFF1744) else EmeraldActive,
                        contentColor = DeepSlate
                    ),
                    modifier = Modifier.width(90.dp)
                ) {
                    Text(if (clone.isArmed) "STOP" else "ARM", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
