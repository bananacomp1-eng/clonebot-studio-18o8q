package com.clonebot.studio.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.clonebot.studio.ui.theme.CardSlate
import com.clonebot.studio.ui.theme.DeepSlate
import com.clonebot.studio.ui.theme.NeonCyan

@Composable
fun CloneCreationDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Int) -> Unit
) {
    var selectedTemplate by remember { mutableStateOf("Telegram") }
    var packageName by remember { mutableStateOf("org.telegram.messenger") }
    var quantity by remember { mutableStateOf(1f) }

    val templates = listOf(
        Triple("Telegram", "org.telegram.messenger", "#00E5FF"),
        Triple("WhatsApp", "com.whatsapp", "#00E676"),
        Triple("Web Browser", "com.android.browser", "#7C4DFF"),
        Triple("Mini-App Hub", "com.clonebot.miniapp", "#FF1744")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSlate,
        title = { Text("Add / Clone App", color = Color.White) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Select Target Template:", color = Color.LightGray)
                Spacer(modifier = Modifier.height(8.dp))

                templates.forEach { (name, pkg, _) ->
                    val isSelected = selectedTemplate == name
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) NeonCyan.copy(alpha = 0.2f) else Color.Transparent)
                            .clickable {
                                selectedTemplate = name
                                packageName = pkg
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = isSelected, onClick = {
                            selectedTemplate = name
                            packageName = pkg
                        })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(name, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Clone Multiplier Quantity: ${quantity.toInt()}", color = Color.LightGray)
                Slider(
                    value = quantity,
                    onValueChange = { quantity = it },
                    valueRange = 1f..10f,
                    steps = 9
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onCreate(selectedTemplate, packageName, "#00E5FF", quantity.toInt())
            }) {
                Text("Create Clones")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
