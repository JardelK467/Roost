package com.example.roost

import androidx.compose.ui.window.ComposeUIViewController
import com.example.roost.di.initKoin

fun MainViewController() = ComposeUIViewController {
    initKoin()
    App()
}
