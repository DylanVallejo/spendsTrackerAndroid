package com.dylanvallejo.spendstracker.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dylanvallejo.spendstracker.data.repository.ExpenseRepository
import com.dylanvallejo.spendstracker.data.repository.RateRepository
import com.dylanvallejo.spendstracker.data.preferences.UserPreferencesRepository
import com.dylanvallejo.spendstracker.domain.model.Expense
import com.dylanvallejo.spendstracker.domain.model.RatesSnapshot
import com.dylanvallejo.spendstracker.domain.model.Resource
import com.dylanvallejo.spendstracker.ui.common.appContainer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class CurrencyTotal(
    val currencyCode: String,
    val total: Double,
    val convertedTotal: Double?
)

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data class Error(val message: String) : DashboardUiState
    data class Success(
        val reportCurrency: String,
        val totalConverted: Double,
        val byCurrency: List<CurrencyTotal>,
        val isStale: Boolean,
        val lastUpdated: Long
    ) : DashboardUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    expenseRepository: ExpenseRepository,
    rateRepository: RateRepository,
    userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val refreshTrigger = MutableStateFlow(0)

    val uiState: StateFlow<DashboardUiState> = combine(
        userPreferencesRepository.reportCurrency,
        refreshTrigger
    ) { reportCurrency, _ -> reportCurrency }
        .flatMapLatest { reportCurrency ->
            combine(
                expenseRepository.observeExpenses(),
                rateRepository.observeRates(reportCurrency)
            ) { expenses, ratesResource ->
                buildUiState(reportCurrency, expenses, ratesResource)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState.Loading)

    fun retry() {
        refreshTrigger.value++
    }

    private fun buildUiState(
        reportCurrency: String,
        expenses: List<Expense>,
        ratesResource: Resource<RatesSnapshot>
    ): DashboardUiState = when (ratesResource) {
        is Resource.Loading -> DashboardUiState.Loading
        is Resource.Error -> DashboardUiState.Error(ratesResource.message)
        is Resource.Success -> {
            val snapshot = ratesResource.data
            val totals = expenses.groupBy { it.currencyCode }
                .map { (currency, items) -> currency to items.sumOf { it.amount } }
                .map { (currency, total) ->
                    val rate = snapshot.rates[currency]
                    val converted = if (rate != null && rate != 0.0) total / rate else null
                    CurrencyTotal(currency, total, converted)
                }
                .sortedByDescending { it.total }

            DashboardUiState.Success(
                reportCurrency = reportCurrency,
                totalConverted = totals.sumOf { it.convertedTotal ?: 0.0 },
                byCurrency = totals,
                isStale = snapshot.isStale,
                lastUpdated = snapshot.fetchedAt
            )
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                DashboardViewModel(
                    container.expenseRepository,
                    container.rateRepository,
                    container.userPreferencesRepository
                )
            }
        }
    }
}
