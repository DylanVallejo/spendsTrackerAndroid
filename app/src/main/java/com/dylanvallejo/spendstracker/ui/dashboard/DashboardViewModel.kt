package com.dylanvallejo.spendstracker.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dylanvallejo.spendstracker.data.remote.RetrofitInstance
import com.dylanvallejo.spendstracker.data.repository.ExpenseRepository
import com.dylanvallejo.spendstracker.ui.common.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

data class CurrencyTotal(val currencyCode: String, val total: Double)

sealed interface RatesUiState {
    data object Loading : RatesUiState
    data class Success(val baseCurrency: String, val rates: List<Pair<String, Double>>) : RatesUiState
    data class Error(val message: String) : RatesUiState
}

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

    private val _ratesUiState = MutableStateFlow<RatesUiState>(RatesUiState.Loading)
    val ratesUiState: StateFlow<RatesUiState> = _ratesUiState.asStateFlow()

    init {
        loadRates()
    }

    fun loadRates() {
        viewModelScope.launch {
            _ratesUiState.value = RatesUiState.Loading
            _ratesUiState.value = try {
                val response = RetrofitInstance.ratesApi.getLatestRates("USD")
                RatesUiState.Success(
                    baseCurrency = response.baseCode,
                    rates = response.rates.entries.sortedBy { it.key }.map { it.key to it.value }
                )
            } catch (e: IOException) {
                RatesUiState.Error("Sin conexión a internet")
            } catch (e: Exception) {
                RatesUiState.Error(e.message ?: "No se pudieron obtener las tasas")
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                DashboardViewModel(appContainer().expenseRepository)
            }
        }
    }
}
