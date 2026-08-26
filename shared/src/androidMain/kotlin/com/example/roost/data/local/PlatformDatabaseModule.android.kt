package com.example.roost.data.local

import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformDatabaseModule(): Module = module {
    single { DatabaseDriverFactory(androidContext()) }
}
