package com.dylanvallejo.spendstracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.dylanvallejo.spendstracker.domain.model.Expense

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val currencyCode: String,
    val category: String,
    val description: String,
    val date: Long,
    val latitude: Double? = null,
    val longitude: Double? = null
)

fun ExpenseEntity.toDomain(): Expense = Expense(
    id = id,
    amount = amount,
    currencyCode = currencyCode,
    category = category,
    description = description,
    date = date,
    latitude = latitude,
    longitude = longitude
)

fun Expense.toEntity(): ExpenseEntity = ExpenseEntity(
    id = id,
    amount = amount,
    currencyCode = currencyCode,
    category = category,
    description = description,
    date = date,
    latitude = latitude,
    longitude = longitude
)
