package com.dylanvallejo.spendstracker

import android.content.Context
import com.dylanvallejo.spendstracker.data.local.AppDatabase
import com.dylanvallejo.spendstracker.data.location.LocationProvider
import com.dylanvallejo.spendstracker.data.preferences.UserPreferencesRepository
import com.dylanvallejo.spendstracker.data.remote.RetrofitInstance
import com.dylanvallejo.spendstracker.data.repository.ExpenseRepository
import com.dylanvallejo.spendstracker.data.repository.RateRepository

class AppContainer(context: Context) {
    private val database = AppDatabase.getInstance(context)

    val expenseRepository = ExpenseRepository(database.expenseDao())
    val userPreferencesRepository = UserPreferencesRepository(context)
    val rateRepository = RateRepository(RetrofitInstance.ratesApi, database.rateCacheDao())
    val locationProvider = LocationProvider(context.applicationContext)
}
