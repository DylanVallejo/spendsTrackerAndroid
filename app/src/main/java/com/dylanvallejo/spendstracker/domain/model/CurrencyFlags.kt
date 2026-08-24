package com.dylanvallejo.spendstracker.domain.model

object CurrencyFlags {

    private val countryCodeByCurrency = mapOf(
        "USD" to "us",
        "PEN" to "pe",
        "EUR" to "eu",
        "COP" to "co",
        "ARS" to "ar",
        "CLP" to "cl",
        "MXN" to "mx",
        "BRL" to "br",
        "GBP" to "gb"
    )

    fun flagUrl(currencyCode: String): String? =
        countryCodeByCurrency[currencyCode]?.let { countryCode -> "https://flagcdn.com/w40/$countryCode.png" }
}
