package com.example.roost.data.repository

import androidx.test.platform.app.InstrumentationRegistry
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.example.roost.database.RoostDatabase
import com.example.roost.domain.network.UserRemoteDataSource
import com.example.roost.domain.repository.UserRepository

internal actual class UserRepositoryTestHarness actual constructor(remote: UserRemoteDataSource) {
    private val driver = AndroidSqliteDriver(
        schema = RoostDatabase.Schema,
        context = InstrumentationRegistry.getInstrumentation().targetContext,
        name = null,
    )

    actual val repository: UserRepository = UserRepositoryImpl(RoostDatabase(driver), remote)

    actual fun close() {
        driver.close()
    }
}
