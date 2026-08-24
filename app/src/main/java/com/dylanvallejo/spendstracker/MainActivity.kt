package com.dylanvallejo.spendstracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dylanvallejo.spendstracker.ui.navigation.Screen
import com.dylanvallejo.spendstracker.ui.navigation.SpendsNavGraph
import com.dylanvallejo.spendstracker.ui.theme.SpendsTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val preferencesRepository = (application as SpendsTrackerApplication).container.userPreferencesRepository

        setContent {
            val darkMode by preferencesRepository.darkMode.collectAsState(initial = false)

            SpendsTrackerTheme(darkTheme = darkMode) {
                SpendsTrackerApp()
            }
        }
    }
}

private data class BottomDestination(val screen: Screen, val label: String, val icon: ImageVector)

private val bottomDestinations = listOf(
    BottomDestination(Screen.ExpenseList, "Gastos", Icons.AutoMirrored.Filled.List),
    BottomDestination(Screen.Dashboard, "Resumen", Icons.Filled.Assessment),
    BottomDestination(Screen.Settings, "Ajustes", Icons.Filled.Settings)
)

@Composable
private fun SpendsTrackerApp() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = backStackEntry?.destination

            val isTopLevel = bottomDestinations.any { destination ->
                currentDestination?.hierarchy?.any { it.route == destination.screen.route } == true
            }

            if (isTopLevel) {
                NavigationBar {
                    bottomDestinations.forEach { destination ->
                        val selected = currentDestination?.hierarchy?.any { it.route == destination.screen.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        SpendsNavGraph(navController = navController, modifier = Modifier.padding(padding))
    }
}
