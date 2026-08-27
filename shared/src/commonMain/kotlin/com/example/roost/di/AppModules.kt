package com.example.roost.di

import com.example.roost.data.network.createHttpClient
import com.example.roost.data.network.NetworkConfig
import io.ktor.client.HttpClient
import org.koin.core.module.Module
import org.koin.dsl.module
import app.cash.sqldelight.db.SqlDriver
import com.example.roost.BuildConfig
import com.example.roost.data.local.DatabaseDriverFactory
import com.example.roost.data.network.GoRestUserApi
import com.example.roost.data.repository.UserRepositoryImpl
import com.example.roost.database.RoostDatabase
import com.example.roost.domain.network.UserRemoteDataSource
import com.example.roost.domain.repository.UserRepository
import com.example.roost.presentation.userfeed.UserFeedViewModel
import org.koin.core.module.dsl.viewModelOf

/** Shared dependency graph. Feature repositories are added as their contracts are introduced. */
fun appModule(): Module = module {
    single { NetworkConfig(
        baseUrl = BuildConfig.GOREST_BASE_URL,
        accessToken = BuildConfig.GOREST_TOKEN,
    ) }
    single<HttpClient> { createHttpClient(get()) }
    single<SqlDriver> { get<DatabaseDriverFactory>().createDriver() }
    single<RoostDatabase> {
        RoostDatabase(get())
    }

    single<UserRemoteDataSource> {
        GoRestUserApi(
            client = get(),
        )
    }
    single<UserRepository> {
        UserRepositoryImpl(
            database = get(),
            service = get(),
        )
    }

    viewModelOf<UserFeedViewModel, UserRepository>(::UserFeedViewModel)
}
