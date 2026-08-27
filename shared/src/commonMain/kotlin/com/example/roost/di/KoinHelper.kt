package com.example.roost.di

import com.example.roost.data.local.platformDatabaseModule
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

object KoinHelper {
    fun initKoin(
        appDeclaration: KoinAppDeclaration = {},
    ): KoinApplication = startKoin {
        appDeclaration()
        modules(appModule(), platformDatabaseModule())
    }
}

