package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Precision Dark Instrument Palette (Obsidian, Electric Cyan, Warm Amber)
val ObsidianBg = Color(0xFF0A0D12)
val ObsidianSurface = Color(0xFF111620)
val ObsidianDisplayTop = Color(0xFF131924)
val ObsidianDisplayBottom = Color(0xFF0D121A)
val ObsidianBorder = Color(0xFF232C3D)

val DarkDigitKey = Color(0xFF1A2230)
val DarkDigitKeyContent = Color(0xFFF3F6FC)

val DarkScientificKey = Color(0xFF131924)
val DarkScientificKeyContent = Color(0xFF7DD3FC)
val DarkScientificActiveKey = Color(0xFF1E3A5F)
val DarkScientificActiveContent = Color(0xFFBAE6FD)

val DarkOperatorKey = Color(0xFF162736)
val DarkOperatorKeyContent = Color(0xFF38BDF8)

val DarkClearKey = Color(0xFF2B1820)
val DarkClearKeyContent = Color(0xFFFB7185)

val DarkEqualsKey = Color(0xFFF59E0B)
val DarkEqualsKeyContent = Color(0xFF0A0D12)

val DarkTextPrimary = Color(0xFFF4F7FB)
val DarkTextSecondary = Color(0xFF8B98AD)
val DarkAccentAmber = Color(0xFFFBBF24)
val DarkAccentCyan = Color(0xFF38BDF8)
val DarkErrorCoral = Color(0xFFFB7185)

// Crisp Daylight Instrument Palette
val AlabasterBg = Color(0xFFF1F4F9)
val AlabasterSurface = Color(0xFFFFFFFF)
val AlabasterDisplayTop = Color(0xFFFFFFFF)
val AlabasterDisplayBottom = Color(0xFFF6F8FC)
val AlabasterBorder = Color(0xFFDCE3EE)

val LightDigitKey = Color(0xFFFFFFFF)
val LightDigitKeyContent = Color(0xFF0F172A)

val LightScientificKey = Color(0xFFE7EDF6)
val LightScientificKeyContent = Color(0xFF0369A1)
val LightScientificActiveKey = Color(0xFFBAE6FD)
val LightScientificActiveContent = Color(0xFF0C4A6E)

val LightOperatorKey = Color(0xFFDCEFFD)
val LightOperatorKeyContent = Color(0xFF0284C7)

val LightClearKey = Color(0xFFFEE2E2)
val LightClearKeyContent = Color(0xFFDC2626)

val LightEqualsKey = Color(0xFFD97706)
val LightEqualsKeyContent = Color(0xFFFFFFFF)

val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF64748B)
val LightAccentAmber = Color(0xFFD97706)
val LightAccentCyan = Color(0xFF0284C7)
val LightErrorCoral = Color(0xFFDC2626)

@Immutable
data class CalculatorColors(
  val displayGradientTop: Color,
  val displayGradientBottom: Color,
  val displayBorder: Color,
  val digitKey: Color,
  val digitKeyContent: Color,
  val scientificKey: Color,
  val scientificKeyContent: Color,
  val scientificActiveKey: Color,
  val scientificActiveContent: Color,
  val operatorKey: Color,
  val operatorKeyContent: Color,
  val clearKey: Color,
  val clearKeyContent: Color,
  val equalsKey: Color,
  val equalsKeyContent: Color,
  val accentAmber: Color,
  val accentCyan: Color,
  val keyBorder: Color,
)
