package com.dylanvallejo.spendstracker.ui.expenselist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dylanvallejo.spendstracker.domain.model.Expense
import com.dylanvallejo.spendstracker.data.repository.ExpenseRepository
import com.dylanvallejo.spendstracker.ui.common.appContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExpenseListViewModel(
    private val expenseRepository: ExpenseRepository
) : ViewModel() {

    val expenses: StateFlow<List<Expense>> = expenseRepository.observeExpenses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            expenseRepository.deleteExpense(expense)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                ExpenseListViewModel(appContainer().expenseRepository)
            }
        }
    }
}
