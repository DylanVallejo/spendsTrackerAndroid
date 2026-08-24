package com.dylanvallejo.spendstracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val currencyCode: String,
    val category: String,
    val description: String,
    val date: Long,
    val latitude: Double? = null,
    val longitude: Double? = null
)

object ExpenseCategories {
    val ALL = listOf("Comida", "Transporte", "Ocio", "Salud", "Servicios", "Otros")
}
