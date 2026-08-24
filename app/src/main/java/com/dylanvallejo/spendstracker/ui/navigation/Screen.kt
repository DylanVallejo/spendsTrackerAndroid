package com.dylanvallejo.spendstracker.ui.navigation

sealed class Screen(val route: String) {
    data object ExpenseList : Screen("expense_list")
    data object Dashboard : Screen("dashboard")
    data object Settings : Screen("settings")

    data object ExpenseEntry : Screen("expense_entry?expenseId={expenseId}") {
        const val ARG_EXPENSE_ID = "expenseId"

        fun createRoute(expenseId: Long? = null): String =
            if (expenseId != null) "expense_entry?expenseId=$expenseId" else "expense_entry"
    }
}
