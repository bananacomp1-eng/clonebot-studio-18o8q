package com.clonebot.studio.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.clonebot.studio.ui.theme.CardSlate
import com.clonebot.studio.ui.theme.DeepSlate
import com.clonebot.studio.ui.theme.NeonCyan

@Composable
fun CloneCreationDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, pkg: String, color: String, count: Int) -> Unit
) {
    var name by remember { mutableStateOf("Telegram Channel Bot") }
    var pkg by remember { mutableStateOf("org.telegram.messenger") }
    var color by remember { mutableStateOf("#00E5FF") }
    var countStr by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSlate,
        title = { Text("Create Clone Instances", color = androidx.compose.ui.graphics.Color.White) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Instance Label") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = pkg,
                    onValueChange = { pkg = it },
                    label = { Text("Target Package Name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = color,
                    onValueChange = { color = it },
                    label = { Text("Badge Hex Color") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = countStr,
                    onValueChange = { countStr = it },
                    label = { Text("Batch Quantity") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val count = countStr.toIntOrNull() ?: 1
                    onCreate(name, pkg, color, count)
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSlate)
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = androidx.compose.ui.graphics.Color.Gray)
            }
        }
    )
}
