package com.example.tradernetstocks.core.ui.compose.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class TradernetColors(
    val mainBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textOnAccent: Color,
    val divider: Color,
    val chevron: Color,
    val positive: Color,
    val negative: Color,
    val neutral: Color,
    val accent: Color,
)

private val Green = Color(0xFF72BF44)
private val Red = Color(0xFFF2385A)
private val Gray = Color(0xFF8E8E93)
private val Blue = Color(0xFF0A84FF)

internal val LightTradernetColors = TradernetColors(
    mainBg = Color.White,
    textPrimary = Color.Black,
    textSecondary = Gray,
    textOnAccent = Color.White,
    divider = Color(0xFFE5E5EA),
    chevron = Color(0xFFC7C7CC),
    positive = Green,
    negative = Red,
    neutral = Gray,
    accent = Blue,
)

internal val DarkTradernetColors = TradernetColors(
    mainBg = Color.Black,
    textPrimary = Color.White,
    textSecondary = Gray,
    textOnAccent = Color.White,
    divider = Color(0xFF38383A),
    chevron = Color(0xFF48484A),
    positive = Green,
    negative = Red,
    neutral = Gray,
    accent = Blue,
)
