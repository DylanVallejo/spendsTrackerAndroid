package com.dylanvallejo.spendstracker.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dylanvallejo.spendstracker.data.repository.ExpenseRepository
import com.dylanvallejo.spendstracker.ui.common.appContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class CurrencyTotal(val currencyCode: String, val total: Double)

class DashboardViewModel(
    expenseRepository: ExpenseRepository
) : ViewModel() {

    val totalsByCurrency: StateFlow<List<CurrencyTotal>> = expenseRepository.observeExpenses()
        .map { expenses ->
            expenses.groupBy { it.currencyCode }
                .map { (currency, items) -> CurrencyTotal(currency, items.sumOf { it.amount }) }
                .sortedByDescending { it.total }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    companion object {
        val Factory = viewModelFactory {
            initializer {
                DashboardViewModel(appContainer().expenseRepository)
            }
        }
    }
}
