package com.example.roost

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform