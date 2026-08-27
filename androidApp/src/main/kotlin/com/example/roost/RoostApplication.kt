package com.example.roost

import android.app.Application
import com.example.roost.di.KoinHelper
import org.koin.android.ext.koin.androidContext

class RoostApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        KoinHelper.initKoin {
            androidContext(this@RoostApplication)
        }
    }
}
