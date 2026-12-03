package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeAppearance
import com.example.data.model.WeatherMood

val LocalWeatherExtendedColors = staticCompositionLocalOf {
  WeatherPalettes.extendedFor(WeatherMood.CLEAR_DAY, darkTheme = false)
}

val AuraShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
  )

@Composable
fun AuraWeatherTheme(
  weatherMood: WeatherMood = WeatherMood.CLEAR_DAY,
  appearance: ThemeAppearance = ThemeAppearance.SYSTEM,
  dynamicWeatherColor: Boolean = true,
  content: @Composable () -> Unit,
) {
  val systemDark = isSystemInDarkTheme()
  val isDark =
    when (appearance) {
      ThemeAppearance.SYSTEM -> systemDark
      ThemeAppearance.LIGHT -> false
      ThemeAppearance.DARK -> true
    }

  val targetScheme =
    when {
      dynamicWeatherColor -> WeatherPalettes.schemeFor(weatherMood, isDark)
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      else -> WeatherPalettes.schemeFor(WeatherMood.CLEAR_DAY, isDark)
    }

  val animatedScheme = animateColorScheme(targetScheme)
  val targetExtended = WeatherPalettes.extendedFor(weatherMood, isDark)
  val animatedExtended = animateExtendedColors(targetExtended)

  CompositionLocalProvider(LocalWeatherExtendedColors provides animatedExtended) {
    MaterialTheme(
      colorScheme = animatedScheme,
      typography = AuraTypography,
      shapes = AuraShapes,
      content = content,
    )
  }
}

@Composable
private fun animateColor(target: Color): Color {
  val color by animateColorAsState(targetValue = target, animationSpec = tween(550), label = "themeColor")
  return color
}

@Composable
private fun animateColorScheme(target: ColorScheme): ColorScheme =
  target.copy(
    primary = animateColor(target.primary),
    onPrimary = animateColor(target.onPrimary),
    primaryContainer = animateColor(target.primaryContainer),
    onPrimaryContainer = animateColor(target.onPrimaryContainer),
    secondary = animateColor(target.secondary),
    secondaryContainer = animateColor(target.secondaryContainer),
    tertiary = animateColor(target.tertiary),
    tertiaryContainer = animateColor(target.tertiaryContainer),
    background = animateColor(target.background),
    onBackground = animateColor(target.onBackground),
    surface = animateColor(target.surface),
    onSurface = animateColor(target.onSurface),
    surfaceVariant = animateColor(target.surfaceVariant),
    onSurfaceVariant = animateColor(target.onSurfaceVariant),
    surfaceContainerLowest = animateColor(target.surfaceContainerLowest),
    surfaceContainerLow = animateColor(target.surfaceContainerLow),
    surfaceContainer = animateColor(target.surfaceContainer),
    surfaceContainerHigh = animateColor(target.surfaceContainerHigh),
    surfaceContainerHighest = animateColor(target.surfaceContainerHighest),
    outlineVariant = animateColor(target.outlineVariant),
  )

@Composable
private fun animateExtendedColors(target: WeatherExtendedColors): WeatherExtendedColors =
  target.copy(
    heroStart = animateColor(target.heroStart),
    heroMid = animateColor(target.heroMid),
    heroEnd = animateColor(target.heroEnd),
    heroOnSurface = animateColor(target.heroOnSurface),
    heroAccent = animateColor(target.heroAccent),
  )
