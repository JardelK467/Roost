package com.example.roost.data.local

import app.cash.sqldelight.db.SqlDriver

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver = error("RoostDatabase is introduced in GT-51.")
}
