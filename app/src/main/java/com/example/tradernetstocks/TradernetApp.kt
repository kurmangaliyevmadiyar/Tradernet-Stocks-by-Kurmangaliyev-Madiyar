package com.example.tradernetstocks

import android.app.Application
import com.example.tradernetstocks.di.KoinModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class TradernetApp : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@TradernetApp)
            modules(KoinModules.all)
        }
    }
}
