package com.example.roost.di

import com.example.roost.data.network.createHttpClient
import com.example.roost.data.network.NetworkConfig
import io.ktor.client.HttpClient
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

/** Shared dependency graph. Feature repositories are added as their contracts are introduced. */
fun appModule(networkConfig: NetworkConfig): Module = module {
    single { networkConfig }
    single<HttpClient> { createHttpClient(get()) }
    single<SqlDriver> { get<DatabaseDriverFactory>().createDriver() }
}

fun initKoin(
    networkConfig: NetworkConfig = NetworkConfig(),
    appDeclaration: KoinAppDeclaration = {},
): KoinApplication = startKoin {
    appDeclaration()
    modules(appModule(networkConfig), platformDatabaseModule())
}
import app.cash.sqldelight.db.SqlDriver
import com.example.roost.data.local.DatabaseDriverFactory
import com.example.roost.data.local.platformDatabaseModule
