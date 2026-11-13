package com.osakaresearch.rig

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Gamepad
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.osakaresearch.rig.ui.DebuggerScreen
import com.osakaresearch.rig.ui.PerceptionScreen
import com.osakaresearch.rig.ui.TeleopScreen

private val RigDarkColors = darkColorScheme(
    primary = Color(0xFFFF7A59),
    secondary = Color(0xFFFFD166),
    background = Color(0xFF0E0E10),
    surface = Color(0xFF17171B),
    onPrimary = Color.Black,
    onBackground = Color(0xFFEDEDED),
    onSurface = Color(0xFFEDEDED),
)

private sealed class Mode(val route: String, val label: String, val icon: ImageVector) {
    data object Debugger : Mode("debugger", "Debugger", Icons.Outlined.BugReport)
    data object Teleop : Mode("teleop", "Teleop", Icons.Outlined.Gamepad)
    data object Perception : Mode("perception", "Perception", Icons.Outlined.Visibility)
}

private val Modes = listOf(Mode.Debugger, Mode.Teleop, Mode.Perception)

@Composable
fun RigApp() {
    MaterialTheme(colorScheme = RigDarkColors) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route

        Scaffold(
            bottomBar = {
                NavigationBar {
                    Modes.forEach { mode ->
                        val selected = backStackEntry?.destination?.hierarchy
                            ?.any { it.route == mode.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != mode.route) {
                                    navController.navigate(mode.route) {
                                        popUpTo(navController.graph.startDestinationId) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { androidx.compose.material3.Icon(mode.icon, contentDescription = mode.label) },
                            label = { Text(mode.label) },
                        )
                    }
                }
            },
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = Mode.Debugger.route,
                modifier = Modifier.padding(padding),
            ) {
                composable(Mode.Debugger.route) { DebuggerScreen() }
                composable(Mode.Teleop.route) { TeleopScreen() }
                composable(Mode.Perception.route) { PerceptionScreen() }
            }
        }
    }
}
