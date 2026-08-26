package com.example.roost.data.local

import app.cash.sqldelight.db.SqlDriver

/** Platform driver boundary for the SQLDelight-generated RoostDatabase. */
expect class DatabaseDriverFactory {
    fun createDriver(): SqlDriver
}
