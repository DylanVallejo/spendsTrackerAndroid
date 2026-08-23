package com.dylanvallejo.spendstracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.dylanvallejo.spendstracker.ui.dashboard.DashboardScreen
import com.dylanvallejo.spendstracker.ui.expenseentry.ExpenseEntryScreen
import com.dylanvallejo.spendstracker.ui.expenselist.ExpenseListScreen
import com.dylanvallejo.spendstracker.ui.settings.SettingsScreen

@Composable
fun SpendsNavGraph(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(navController = navController, startDestination = Screen.ExpenseList.route, modifier = modifier) {
        composable(Screen.ExpenseList.route) {
            ExpenseListScreen(
                onAddExpense = { navController.navigate(Screen.ExpenseEntry.createRoute()) },
                onExpenseClick = { id -> navController.navigate(Screen.ExpenseEntry.createRoute(id)) }
            )
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen()
        }
        composable(Screen.Settings.route) {
            SettingsScreen()
        }
        composable(
            route = Screen.ExpenseEntry.route,
            arguments = listOf(
                navArgument(Screen.ExpenseEntry.ARG_EXPENSE_ID) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            ExpenseEntryScreen(
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
