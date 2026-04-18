package com.sistema8semanas.tracker.ui.theme

import androidx.compose.ui.graphics.Color

// Paleta principal — inspirada en el azul marino del PDF
val NavyDark = Color(0xFF0A1628)
val NavyMedium = Color(0xFF142040)
val NavyCard = Color(0xFF1A2D52)
val NavyLight = Color(0xFF243860)

val BluePrimary = Color(0xFF4A5FE8)
val BlueSecondary = Color(0xFF6B7FFF)
val BlueAccent = Color(0xFF3B4FDB)

val TealAccent = Color(0xFF00C9A7)
val GoldAccent = Color(0xFFF59E0B)
val RedAccent = Color(0xFFEF4444)
val GreenAccent = Color(0xFF22C55E)

val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFF8899BB)
val TextMuted = Color(0xFF556080)

val DividerColor = Color(0xFF243860)
val CardBorder = Color(0xFF2A3F70)

// Colores por semana
val Week1Color = Color(0xFF4A5FE8)
val Week2Color = Color(0xFF6B5BEB)
val Week3Color = Color(0xFF00C9A7)
val Week4Color = Color(0xFFF59E0B)
val Week5Color = Color(0xFFEF4444)
val Week6Color = Color(0xFF8B5CF6)
val Week7Color = Color(0xFF06B6D4)
val Week8Color = Color(0xFF22C55E)

fun weekColor(week: Int) = when (week) {
    1 -> Week1Color; 2 -> Week2Color; 3 -> Week3Color; 4 -> Week4Color
    5 -> Week5Color; 6 -> Week6Color; 7 -> Week7Color; 8 -> Week8Color
    else -> BluePrimary
}
