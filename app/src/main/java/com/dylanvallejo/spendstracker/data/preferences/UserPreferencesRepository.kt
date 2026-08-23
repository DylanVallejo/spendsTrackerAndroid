package com.dylanvallejo.spendstracker.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val REPORT_CURRENCY = stringPreferencesKey("report_currency")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
    }

    val reportCurrency: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.REPORT_CURRENCY] ?: DEFAULT_CURRENCY
    }

    val darkMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.DARK_MODE] ?: false
    }

    suspend fun setReportCurrency(currencyCode: String) {
        context.dataStore.edit { prefs -> prefs[Keys.REPORT_CURRENCY] = currencyCode }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.DARK_MODE] = enabled }
    }

    companion object {
        const val DEFAULT_CURRENCY = "USD"
    }
}
