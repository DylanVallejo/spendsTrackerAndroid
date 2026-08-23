package com.dylanvallejo.spendstracker

import android.app.Application

class SpendsTrackerApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
