package com.dylanvallejo.spendstracker.ui.expenseentry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dylanvallejo.spendstracker.data.location.LocationProvider
import com.dylanvallejo.spendstracker.data.repository.ExpenseRepository
import com.dylanvallejo.spendstracker.domain.model.Currencies
import com.dylanvallejo.spendstracker.domain.model.Expense
import com.dylanvallejo.spendstracker.domain.model.ExpenseCategories
import com.dylanvallejo.spendstracker.ui.common.appContainer
import com.dylanvallejo.spendstracker.ui.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExpenseEntryUiState(
    val id: Long? = null,
    val amount: String = "",
    val currencyCode: String = Currencies.SUPPORTED.first(),
    val category: String = ExpenseCategories.ALL.first(),
    val description: String = "",
    val date: Long = System.currentTimeMillis(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isSaved: Boolean = false,
    val isLocating: Boolean = false,
    val locationMessage: String? = null
) {
    val isValid: Boolean get() = amount.toDoubleOrNull()?.let { it > 0 } == true
}

class ExpenseEntryViewModel(
    private val expenseRepository: ExpenseRepository,
    private val locationProvider: LocationProvider,
    private val expenseId: Long?
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseEntryUiState(id = expenseId))
    val uiState: StateFlow<ExpenseEntryUiState> = _uiState.asStateFlow()

    init {
        if (expenseId != null) {
            viewModelScope.launch {
                expenseRepository.getExpense(expenseId)?.let { expense ->
                    _uiState.value = ExpenseEntryUiState(
                        id = expense.id,
                        amount = expense.amount.toString(),
                        currencyCode = expense.currencyCode,
                        category = expense.category,
                        description = expense.description,
                        date = expense.date,
                        latitude = expense.latitude,
                        longitude = expense.longitude
                    )
                }
            }
        }
    }

    fun onAmountChange(value: String) {
        _uiState.value = _uiState.value.copy(amount = value)
    }

    fun onCurrencyChange(value: String) {
        _uiState.value = _uiState.value.copy(currencyCode = value)
    }

    fun onCategoryChange(value: String) {
        _uiState.value = _uiState.value.copy(category = value)
    }

    fun onDescriptionChange(value: String) {
        _uiState.value = _uiState.value.copy(description = value)
    }

    fun captureLocation() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLocating = true, locationMessage = null)
            val location = locationProvider.getCurrentLocation()
            _uiState.value = if (location != null) {
                _uiState.value.copy(
                    isLocating = false,
                    latitude = location.first,
                    longitude = location.second,
                    locationMessage = "Ubicación agregada"
                )
            } else {
                _uiState.value.copy(
                    isLocating = false,
                    locationMessage = "No se pudo obtener la ubicación. Verifica que el GPS esté activado."
                )
            }
        }
    }

    fun onLocationPermissionDenied() {
        _uiState.value = _uiState.value.copy(
            locationMessage = "Permiso de ubicación denegado. El gasto se guardará sin ubicación."
        )
    }

    fun clearLocation() {
        _uiState.value = _uiState.value.copy(latitude = null, longitude = null, locationMessage = null)
    }

    fun save() {
        val state = _uiState.value
        if (!state.isValid) return
        viewModelScope.launch {
            val expense = Expense(
                id = state.id ?: 0,
                amount = state.amount.toDouble(),
                currencyCode = state.currencyCode,
                category = state.category,
                description = state.description,
                date = state.date,
                latitude = state.latitude,
                longitude = state.longitude
            )
            if (state.id == null) {
                expenseRepository.addExpense(expense)
            } else {
                expenseRepository.updateExpense(expense)
            }
            _uiState.value = _uiState.value.copy(isSaved = true)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val savedStateHandle = createSavedStateHandle()
                val expenseId = savedStateHandle.get<String>(Screen.ExpenseEntry.ARG_EXPENSE_ID)?.toLongOrNull()
                val container = appContainer()
                ExpenseEntryViewModel(container.expenseRepository, container.locationProvider, expenseId)
            }
        }
    }
}
