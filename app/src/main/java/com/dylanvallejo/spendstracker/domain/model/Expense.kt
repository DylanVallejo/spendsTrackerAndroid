package com.dylanvallejo.spendstracker.domain.model

data class Expense(
    val id: Long = 0,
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
