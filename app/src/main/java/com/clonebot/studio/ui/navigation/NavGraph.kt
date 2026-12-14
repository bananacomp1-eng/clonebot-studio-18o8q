package com.clonebot.studio.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavArray
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.clonebot.studio.ui.screens.AITaskPlannerScreen
import com.clonebot.studio.ui.screens.CloneSandboxScreen
import com.clonebot.studio.ui.screens.ClonesHubScreen
import com.clonebot.studio.ui.screens.ExecutionLogsScreen
import com.clonebot.studio.ui.screens.PermissionsSetupScreen
import com.clonebot.studio.ui.screens.SchedulesMasterScreen
import com.clonebot.studio.ui.screens.SettingsScreen
import com.clonebot.studio.ui.viewmodel.CloneStudioViewModel

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Clones : Screen("clones", "Clones", Icons.Rounded.Build)
    object Schedules : Screen("schedules", "Schedules", Icons.Rounded.Schedule)
    object Logs : Screen("logs", "Logs", Icons.Rounded.History)
    object Settings : Screen("settings", "Settings", Icons.Rounded.Settings)
}

@Composable
fun NavGraph(viewModel: CloneStudioViewModel) {
    val navController = rememberNavController()
    val items = listOf(Screen.Clones, Screen.Schedules, Screen.Logs, Screen.Settings)

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            if (currentRoute in items.map { it.route }) {
                NavigationBar {
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Clones.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Clones.route) {
                ClonesHubScreen(
                    viewModel = viewModel,
                    onOpenSandbox = { instanceId -> navController.navigate("sandbox/$instanceId") },
                    onOpenAiTask = { instanceId -> navController.navigate("aitask/$instanceId") },
                    onOpenPermissions = { navController.navigate("permissions") }
                )
            }
            composable(Screen.Schedules.route) {
                SchedulesMasterScreen(viewModel = viewModel)
            }
            composable(Screen.Logs.route) {
                ExecutionLogsScreen(viewModel = viewModel)
            }
            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = viewModel, onOpenPermissions = { navController.navigate("permissions") })
            }
            composable(
                route = "sandbox/{instanceId}",
                arguments = listOf(navArgument("instanceId") { type = NavType.StringType })
            ) { backStackEntry ->
                val instanceId = backStackEntry.arguments?.getString("instanceId") ?: ""
                CloneSandboxScreen(
                    instanceId = instanceId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "aitask/{instanceId}",
                arguments = listOf(navArgument("instanceId") { type = NavType.StringType })
            ) { backStackEntry ->
                val instanceId = backStackEntry.arguments?.getString("instanceId") ?: ""
                AITaskPlannerScreen(
                    instanceId = instanceId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("permissions") {
                PermissionsSetupScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
