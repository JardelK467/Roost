package com.example.roost

import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.example.roost.presentation.userfeed.theme.RoostTheme
import com.example.roost.presentation.userfeed.theme.rememberThemeState
import com.example.roost.presentation.userfeed.UserFeedScreenRoot

@Composable
@Preview
fun App() {
    val themeState = rememberThemeState()
    RoostTheme(themeState = themeState) {
        UserFeedScreenRoot()
    }
}