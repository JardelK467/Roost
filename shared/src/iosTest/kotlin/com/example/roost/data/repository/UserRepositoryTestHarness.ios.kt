package com.example.roost.data.repository

import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.example.roost.database.RoostDatabase
import com.example.roost.domain.network.UserRemoteDataSource
import com.example.roost.domain.repository.UserRepository

internal actual class UserRepositoryTestHarness actual constructor(remote: UserRemoteDataSource) {
    private val driver = NativeSqliteDriver(
        schema = RoostDatabase.Schema,
        name = "roost-test-${kotlin.random.Random.nextLong()}.db",
    )

    actual val repository: UserRepository = UserRepositoryImpl(RoostDatabase(driver), remote)

    actual fun close() {
        driver.close()
    }
}
