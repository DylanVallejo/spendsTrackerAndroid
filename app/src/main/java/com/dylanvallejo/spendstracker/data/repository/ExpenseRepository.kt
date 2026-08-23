package com.dylanvallejo.spendstracker.data.repository

import com.dylanvallejo.spendstracker.data.local.ExpenseDao
import com.dylanvallejo.spendstracker.data.local.toDomain
import com.dylanvallejo.spendstracker.data.local.toEntity
import com.dylanvallejo.spendstracker.domain.model.Expense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ExpenseRepository(private val dao: ExpenseDao) {

    fun observeExpenses(): Flow<List<Expense>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    suspend fun getExpense(id: Long): Expense? = dao.getById(id)?.toDomain()

    suspend fun addExpense(expense: Expense): Long = dao.insert(expense.toEntity())

    suspend fun updateExpense(expense: Expense) = dao.update(expense.toEntity())

    suspend fun deleteExpense(expense: Expense) = dao.delete(expense.toEntity())
}
