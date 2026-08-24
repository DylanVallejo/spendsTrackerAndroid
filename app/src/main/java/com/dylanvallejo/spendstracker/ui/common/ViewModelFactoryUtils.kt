package com.dylanvallejo.spendstracker.ui.common

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.dylanvallejo.spendstracker.AppContainer
import com.dylanvallejo.spendstracker.SpendsTrackerApplication

fun CreationExtras.appContainer(): AppContainer {
    val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SpendsTrackerApplication
    return application.container
}
