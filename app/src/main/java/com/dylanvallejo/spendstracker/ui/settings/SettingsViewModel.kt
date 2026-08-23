package com.dylanvallejo.spendstracker.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dylanvallejo.spendstracker.data.preferences.UserPreferencesRepository
import com.dylanvallejo.spendstracker.ui.common.appContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val reportCurrency: StateFlow<String> = preferencesRepository.reportCurrency
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferencesRepository.DEFAULT_CURRENCY)

    val darkMode: StateFlow<Boolean> = preferencesRepository.darkMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun setReportCurrency(code: String) {
        viewModelScope.launch { preferencesRepository.setReportCurrency(code) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setDarkMode(enabled) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                SettingsViewModel(appContainer().userPreferencesRepository)
            }
        }
    }
}
