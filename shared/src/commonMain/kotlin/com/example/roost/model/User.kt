package com.example.roost.model

import kotlin.time.Clock
import kotlin.time.Instant

data class User(
    val name: String,
    val email: String,
    val gender: String,
    val timeCreated: Instant = Clock.System.now()
)
