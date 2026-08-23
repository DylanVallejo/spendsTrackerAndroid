package com.dylanvallejo.spendstracker.domain.model

data class RatesSnapshot(
    val baseCurrency: String,
    val rates: Map<String, Double>,
    val fetchedAt: Long,
    val isStale: Boolean = false
)

object Currencies {
    val SUPPORTED = listOf("USD", "PEN", "EUR", "COP", "ARS", "CLP", "MXN", "BRL", "GBP")
}
