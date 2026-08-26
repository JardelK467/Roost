package com.example.roost.data.local

import app.cash.sqldelight.db.SqlDriver

/** Platform driver boundary; the generated database is introduced with the SQLDelight schema. */
expect class DatabaseDriverFactory {
    fun createDriver(): SqlDriver
}
