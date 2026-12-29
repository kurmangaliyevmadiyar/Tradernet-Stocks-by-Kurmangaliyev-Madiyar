package com.example.tradernetstocks.core.ui.compose.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalTradernetColors = staticCompositionLocalOf { LightTradernetColors }

object TradernetTheme {

    val colors: TradernetColors
        @Composable
        @ReadOnlyComposable
        get() = LocalTradernetColors.current
}

@Composable
fun TradernetTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors =
        if (darkTheme) DarkTradernetColors
        else LightTradernetColors
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.accent,
            background = colors.mainBg,
            surface = colors.mainBg
        )
    } else {
        lightColorScheme(
            primary = colors.accent,
            background = colors.mainBg,
            surface = colors.mainBg
        )
    }

    CompositionLocalProvider(LocalTradernetColors provides colors) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content,
        )
    }
}
