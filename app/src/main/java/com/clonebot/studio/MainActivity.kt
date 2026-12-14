package com.clonebot.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewmodel.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.clonebot.studio.ui.navigation.NavGraph
import com.clonebot.studio.ui.theme.CloneBotStudioTheme
import com.clonebot.studio.ui.viewmodel.CloneStudioViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: CloneStudioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CloneBotStudioTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    NavGraph(viewModel = viewModel)
                }
            }
        }
    }
}
