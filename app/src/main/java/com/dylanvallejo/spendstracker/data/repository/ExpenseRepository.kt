package com.dylanvallejo.spendstracker.data.repository

import com.dylanvallejo.spendstracker.data.local.Expense
import com.dylanvallejo.spendstracker.data.local.ExpenseDao
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val dao: ExpenseDao) {

    fun observeExpenses(): Flow<List<Expense>> = dao.observeAll()

    suspend fun getExpense(id: Long): Expense? = dao.getById(id)

    suspend fun addExpense(expense: Expense): Long = dao.insert(expense)

    suspend fun updateExpense(expense: Expense) = dao.update(expense)

    suspend fun deleteExpense(expense: Expense) = dao.delete(expense)
}
