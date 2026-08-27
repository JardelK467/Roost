package com.example.roost.presentation.userfeed.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF3D5AFE),
    secondary = Color(0xFF00BFA5),
    background = Color(0xFFFAFAFA),
    surface = Color.White,
    error = Color(0xFFB00020),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8C9EFF),
    secondary = Color(0xFF64FFDA),
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    error = Color(0xFFCF6679),
)

class ThemeState(initialDarkTheme: Boolean) {
    var isDarkTheme by mutableStateOf(initialDarkTheme)
    fun toggle() { isDarkTheme = !isDarkTheme }
}

val LocalThemeState = compositionLocalOf<ThemeState> {
    error("ThemeState not provided — wrap content in RoostTheme")
}

@Composable
fun rememberThemeState(
    initialDarkTheme: Boolean = false,
): ThemeState {
    return rememberSaveable(
        saver = Saver(
            save = { it.isDarkTheme },
            restore = { ThemeState(it) }
        )
    ) {
        ThemeState(initialDarkTheme)
    }
}


@Composable
fun RoostTheme(
    themeState: ThemeState,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (themeState.isDarkTheme) DarkColors else LightColors

    CompositionLocalProvider(LocalThemeState provides themeState) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}
