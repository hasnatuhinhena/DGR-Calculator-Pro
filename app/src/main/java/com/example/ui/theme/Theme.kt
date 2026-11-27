package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.domain.engine.ThemeMode

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkAccentCyan,
    onPrimary = ObsidianBg,
    primaryContainer = DarkOperatorKey,
    onPrimaryContainer = DarkOperatorKeyContent,
    secondary = DarkAccentAmber,
    onSecondary = ObsidianBg,
    secondaryContainer = DarkScientificActiveKey,
    onSecondaryContainer = DarkScientificActiveContent,
    background = ObsidianBg,
    onBackground = DarkTextPrimary,
    surface = ObsidianSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkDigitKey,
    onSurfaceVariant = DarkTextSecondary,
    outline = ObsidianBorder,
    error = DarkErrorCoral,
    onError = ObsidianBg,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = LightAccentCyan,
    onPrimary = AlabasterSurface,
    primaryContainer = LightOperatorKey,
    onPrimaryContainer = LightOperatorKeyContent,
    secondary = LightAccentAmber,
    onSecondary = AlabasterSurface,
    secondaryContainer = LightScientificActiveKey,
    onSecondaryContainer = LightScientificActiveContent,
    background = AlabasterBg,
    onBackground = LightTextPrimary,
    surface = AlabasterSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightScientificKey,
    onSurfaceVariant = LightTextSecondary,
    outline = AlabasterBorder,
    error = LightErrorCoral,
    onError = AlabasterSurface,
  )

private val DarkCalculatorColors =
  CalculatorColors(
    displayGradientTop = ObsidianDisplayTop,
    displayGradientBottom = ObsidianDisplayBottom,
    displayBorder = ObsidianBorder,
    digitKey = DarkDigitKey,
    digitKeyContent = DarkDigitKeyContent,
    scientificKey = DarkScientificKey,
    scientificKeyContent = DarkScientificKeyContent,
    scientificActiveKey = DarkScientificActiveKey,
    scientificActiveContent = DarkScientificActiveContent,
    operatorKey = DarkOperatorKey,
    operatorKeyContent = DarkOperatorKeyContent,
    clearKey = DarkClearKey,
    clearKeyContent = DarkClearKeyContent,
    equalsKey = DarkEqualsKey,
    equalsKeyContent = DarkEqualsKeyContent,
    accentAmber = DarkAccentAmber,
    accentCyan = DarkAccentCyan,
    keyBorder = ObsidianBorder,
  )

private val LightCalculatorColors =
  CalculatorColors(
    displayGradientTop = AlabasterDisplayTop,
    displayGradientBottom = AlabasterDisplayBottom,
    displayBorder = AlabasterBorder,
    digitKey = LightDigitKey,
    digitKeyContent = LightDigitKeyContent,
    scientificKey = LightScientificKey,
    scientificKeyContent = LightScientificKeyContent,
    scientificActiveKey = LightScientificActiveKey,
    scientificActiveContent = LightScientificActiveContent,
    operatorKey = LightOperatorKey,
    operatorKeyContent = LightOperatorKeyContent,
    clearKey = LightClearKey,
    clearKeyContent = LightClearKeyContent,
    equalsKey = LightEqualsKey,
    equalsKeyContent = LightEqualsKeyContent,
    accentAmber = LightAccentAmber,
    accentCyan = LightAccentCyan,
    keyBorder = AlabasterBorder,
  )

val LocalCalculatorColors = staticCompositionLocalOf { DarkCalculatorColors }

object PrismCalcThemeTokens {
  val calculatorColors: CalculatorColors
    @Composable @ReadOnlyComposable get() = LocalCalculatorColors.current
}

@Composable
fun PrismCalcTheme(
  themeMode: ThemeMode = ThemeMode.DARK,
  content: @Composable () -> Unit,
) {
  val useDarkTheme =
    when (themeMode) {
      ThemeMode.DARK -> true
      ThemeMode.LIGHT -> false
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

  val colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme
  val calculatorColors = if (useDarkTheme) DarkCalculatorColors else LightCalculatorColors

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !useDarkTheme
        WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !useDarkTheme
      }
    }
  }

  CompositionLocalProvider(LocalCalculatorColors provides calculatorColors) {
    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
  }
}
