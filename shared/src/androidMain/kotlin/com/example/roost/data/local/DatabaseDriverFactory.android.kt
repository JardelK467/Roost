package com.example.roost.data.local

import android.content.Context
import app.cash.sqldelight.db.SqlDriver

actual class DatabaseDriverFactory(
    private val context: Context,
) {
    actual fun createDriver(): SqlDriver = error("RoostDatabase is introduced in GT-51.")
}
