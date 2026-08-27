package com.example.roost.data.repository

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.example.roost.database.RoostDatabase
import com.example.roost.domain.network.UserRemoteDataSource
import com.example.roost.domain.repository.UserRepository

internal actual class UserRepositoryTestHarness actual constructor(remote: UserRemoteDataSource) {
    private val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    private val database = RoostDatabase(driver)

    init {
        RoostDatabase.Schema.create(driver)
    }

    actual val repository: UserRepository = UserRepositoryImpl(database, remote)

    actual fun close() {
        driver.close()
    }
}
