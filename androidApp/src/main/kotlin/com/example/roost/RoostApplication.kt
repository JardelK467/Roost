package com.example.roost

import android.app.Application
import com.example.roost.data.network.NetworkConfig
import com.example.roost.di.initKoin
import org.koin.android.ext.koin.androidContext

class RoostApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(networkConfig = NetworkConfig(accessToken = BuildConfig.GOREST_TOKEN)) {
            androidContext(this@RoostApplication)
        }
    }
}
