package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.model.WeatherMood

@Immutable
data class WeatherExtendedColors(
  val heroStart: Color,
  val heroMid: Color,
  val heroEnd: Color,
  val heroOnSurface: Color,
  val heroAccent: Color,
  val aqiGood: Color,
  val aqiModerate: Color,
  val aqiSensitive: Color,
  val aqiUnhealthy: Color,
  val aqiSevere: Color,
  val warmBarStart: Color,
  val warmBarEnd: Color,
  val coolBarStart: Color,
)

object WeatherBadgeColors {
  val Sun = Color(0xFFFFB830)
  val Moon = Color(0xFF9FB4FF)
  val MoonCutout = Color(0xFF1C2754)
  val Cloud = Color(0xFFD8E6F2)
  val CloudShadow = Color(0xFFA8C0D6)
  val Rain = Color(0xFF4FB3E8)
  val Snow = Color(0xFFEAF6FF)
  val Bolt = Color(0xFFFFCA3A)
}

object WeatherPalettes {
  // 1. Clear Day — Crisp Azure Sky & Warm Sun Amber
  val ClearDayLight: ColorScheme =
    lightColorScheme(
      primary = Color(0xFF0E61A4),
      onPrimary = Color(0xFFFFFFFF),
      primaryContainer = Color(0xFFD2E4FF),
      onPrimaryContainer = Color(0xFF001C38),
      secondary = Color(0xFF526070),
      onSecondary = Color(0xFFFFFFFF),
      secondaryContainer = Color(0xFFD6E4F7),
      onSecondaryContainer = Color(0xFF0F1D2A),
      tertiary = Color(0xFF9C5400),
      onTertiary = Color(0xFFFFFFFF),
      tertiaryContainer = Color(0xFFFFDCBE),
      onTertiaryContainer = Color(0xFF331800),
      background = Color(0xFFF4F7FC),
      onBackground = Color(0xFF171C22),
      surface = Color(0xFFF4F7FC),
      onSurface = Color(0xFF171C22),
      surfaceVariant = Color(0xFFDFE3EC),
      onSurfaceVariant = Color(0xFF42474F),
      surfaceContainerLowest = Color(0xFFFFFFFF),
      surfaceContainerLow = Color(0xFFEDF2FA),
      surfaceContainer = Color(0xFFE7EEF8),
      surfaceContainerHigh = Color(0xFFE0E8F4),
      surfaceContainerHighest = Color(0xFFD9E2F0),
      outline = Color(0xFF727780),
      outlineVariant = Color(0xFFC2C7D0),
    )

  val ClearDayDark: ColorScheme =
    darkColorScheme(
      primary = Color(0xFFA0CAFF),
      onPrimary = Color(0xFF00325A),
      primaryContainer = Color(0xFF00497E),
      onPrimaryContainer = Color(0xFFD2E4FF),
      secondary = Color(0xFFBAC8DB),
      onSecondary = Color(0xFF243240),
      secondaryContainer = Color(0xFF3B4858),
      onSecondaryContainer = Color(0xFFD6E4F7),
      tertiary = Color(0xFFFFB870),
      onTertiary = Color(0xFF532A00),
      tertiaryContainer = Color(0xFF753E00),
      onTertiaryContainer = Color(0xFFFFDCBE),
      background = Color(0xFF0E141B),
      onBackground = Color(0xFFE1E6EE),
      surface = Color(0xFF0E141B),
      onSurface = Color(0xFFE1E6EE),
      surfaceVariant = Color(0xFF42474F),
      onSurfaceVariant = Color(0xFFC2C7D0),
      surfaceContainerLowest = Color(0xFF090F15),
      surfaceContainerLow = Color(0xFF161D25),
      surfaceContainer = Color(0xFF1A222B),
      surfaceContainerHigh = Color(0xFF242D37),
      surfaceContainerHighest = Color(0xFF2E3843),
      outline = Color(0xFF8C919A),
      outlineVariant = Color(0xFF42474F),
    )

  // 2. Clear Night — Midnight Indigo & Starlight Lavender
  val ClearNightLight: ColorScheme =
    lightColorScheme(
      primary = Color(0xFF3E559B),
      onPrimary = Color(0xFFFFFFFF),
      primaryContainer = Color(0xFFDCE1FF),
      onPrimaryContainer = Color(0xFF00144C),
      secondary = Color(0xFF575E75),
      onSecondary = Color(0xFFFFFFFF),
      secondaryContainer = Color(0xFFDCE2FD),
      onSecondaryContainer = Color(0xFF141B2F),
      tertiary = Color(0xFF7B5074),
      onTertiary = Color(0xFFFFFFFF),
      tertiaryContainer = Color(0xFFFFD7F6),
      onTertiaryContainer = Color(0xFF300D2D),
      background = Color(0xFFF5F6FC),
      onBackground = Color(0xFF1A1B22),
      surface = Color(0xFFF5F6FC),
      onSurface = Color(0xFF1A1B22),
      surfaceVariant = Color(0xFFE2E2EC),
      onSurfaceVariant = Color(0xFF45464F),
      surfaceContainerLowest = Color(0xFFFFFFFF),
      surfaceContainerLow = Color(0xFFEFF0F9),
      surfaceContainer = Color(0xFFE9EBF5),
      surfaceContainerHigh = Color(0xFFE3E5F1),
      surfaceContainerHighest = Color(0xFFDCE0ED),
      outline = Color(0xFF757780),
      outlineVariant = Color(0xFFC5C6D0),
    )

  val ClearNightDark: ColorScheme =
    darkColorScheme(
      primary = Color(0xFFB6C4FF),
      onPrimary = Color(0xFF092569),
      primaryContainer = Color(0xFF243D82),
      onPrimaryContainer = Color(0xFFDCE1FF),
      secondary = Color(0xFFC0C6E0),
      onSecondary = Color(0xFF293045),
      secondaryContainer = Color(0xFF40465D),
      onSecondaryContainer = Color(0xFFDCE2FD),
      tertiary = Color(0xFFECB6E0),
      onTertiary = Color(0xFF482343),
      tertiaryContainer = Color(0xFF61395B),
      onTertiaryContainer = Color(0xFFFFD7F6),
      background = Color(0xFF0D101B),
      onBackground = Color(0xFFE3E4EF),
      surface = Color(0xFF0D101B),
      onSurface = Color(0xFFE3E4EF),
      surfaceVariant = Color(0xFF45464F),
      onSurfaceVariant = Color(0xFFC5C6D0),
      surfaceContainerLowest = Color(0xFF080A14),
      surfaceContainerLow = Color(0xFF141825),
      surfaceContainer = Color(0xFF191D2C),
      surfaceContainerHigh = Color(0xFF232839),
      surfaceContainerHighest = Color(0xFF2E3345),
      outline = Color(0xFF8F909A),
      outlineVariant = Color(0xFF45464F),
    )

  // 3. Cloudy / Fog — Sage Teal Slate
  val CloudyLight: ColorScheme =
    lightColorScheme(
      primary = Color(0xFF2E6478),
      onPrimary = Color(0xFFFFFFFF),
      primaryContainer = Color(0xFFC4E9FA),
      onPrimaryContainer = Color(0xFF001F29),
      secondary = Color(0xFF4D6169),
      onSecondary = Color(0xFFFFFFFF),
      secondaryContainer = Color(0xFFD0E6EF),
      onSecondaryContainer = Color(0xFF081E25),
      tertiary = Color(0xFF5D5B7D),
      onTertiary = Color(0xFFFFFFFF),
      tertiaryContainer = Color(0xFFE3DFFF),
      onTertiaryContainer = Color(0xFF1A1836),
      background = Color(0xFFF3F7F9),
      onBackground = Color(0xFF171C1E),
      surface = Color(0xFFF3F7F9),
      onSurface = Color(0xFF171C1E),
      surfaceVariant = Color(0xFFDDE3E7),
      onSurfaceVariant = Color(0xFF40484C),
      surfaceContainerLowest = Color(0xFFFFFFFF),
      surfaceContainerLow = Color(0xFFECF2F4),
      surfaceContainer = Color(0xFFE6EDF0),
      surfaceContainerHigh = Color(0xFFE0E7EA),
      surfaceContainerHighest = Color(0xFFD9E1E5),
      outline = Color(0xFF70787C),
      outlineVariant = Color(0xFFC0C8CC),
    )

  val CloudyDark: ColorScheme =
    darkColorScheme(
      primary = Color(0xFF97CEE3),
      onPrimary = Color(0xFF003545),
      primaryContainer = Color(0xFF104C60),
      onPrimaryContainer = Color(0xFFC4E9FA),
      secondary = Color(0xFFB4CAD3),
      onSecondary = Color(0xFF1F333A),
      secondaryContainer = Color(0xFF354A51),
      onSecondaryContainer = Color(0xFFD0E6EF),
      tertiary = Color(0xFFC6C2EA),
      onTertiary = Color(0xFF2F2D4C),
      tertiaryContainer = Color(0xFF454364),
      onTertiaryContainer = Color(0xFFE3DFFF),
      background = Color(0xFF0F1518),
      onBackground = Color(0xFFDFE4E7),
      surface = Color(0xFF0F1518),
      onSurface = Color(0xFFDFE4E7),
      surfaceVariant = Color(0xFF40484C),
      onSurfaceVariant = Color(0xFFC0C8CC),
      surfaceContainerLowest = Color(0xFF0A0F12),
      surfaceContainerLow = Color(0xFF171E21),
      surfaceContainer = Color(0xFF1B2327),
      surfaceContainerHigh = Color(0xFF252D32),
      surfaceContainerHighest = Color(0xFF30383D),
      outline = Color(0xFF8A9296),
      outlineVariant = Color(0xFF40484C),
    )

  // 4. Rain / Thunderstorm — Deep Teal Ocean
  val RainLight: ColorScheme =
    lightColorScheme(
      primary = Color(0xFF00677F),
      onPrimary = Color(0xFFFFFFFF),
      primaryContainer = Color(0xFFB5EBFF),
      onPrimaryContainer = Color(0xFF001F28),
      secondary = Color(0xFF4B626A),
      onSecondary = Color(0xFFFFFFFF),
      secondaryContainer = Color(0xFFCEE7F0),
      onSecondaryContainer = Color(0xFF061E26),
      tertiary = Color(0xFF565D7E),
      onTertiary = Color(0xFFFFFFFF),
      tertiaryContainer = Color(0xFFDDE1FF),
      onTertiaryContainer = Color(0xFF121A37),
      background = Color(0xFFF1F7F9),
      onBackground = Color(0xFF161C1F),
      surface = Color(0xFFF1F7F9),
      onSurface = Color(0xFF161C1F),
      surfaceVariant = Color(0xFFD9E4E8),
      onSurfaceVariant = Color(0xFF3F484C),
      surfaceContainerLowest = Color(0xFFFFFFFF),
      surfaceContainerLow = Color(0xFFEAF2F5),
      surfaceContainer = Color(0xFFE3ECF0),
      surfaceContainerHigh = Color(0xFFDCE7EB),
      surfaceContainerHighest = Color(0xFFD5E1E6),
      outline = Color(0xFF6F797D),
      outlineVariant = Color(0xFFBFC8CC),
    )

  val RainDark: ColorScheme =
    darkColorScheme(
      primary = Color(0xFF7FD2EB),
      onPrimary = Color(0xFF003543),
      primaryContainer = Color(0xFF004E61),
      onPrimaryContainer = Color(0xFFB5EBFF),
      secondary = Color(0xFFB2CBD4),
      onSecondary = Color(0xFF1D343B),
      secondaryContainer = Color(0xFF334A52),
      onSecondaryContainer = Color(0xFFCEE7F0),
      tertiary = Color(0xFFBEC5EB),
      onTertiary = Color(0xFF282E4D),
      tertiaryContainer = Color(0xFF3E4565),
      onTertiaryContainer = Color(0xFFDDE1FF),
      background = Color(0xFF0C1418),
      onBackground = Color(0xFFDDE4E8),
      surface = Color(0xFF0C1418),
      onSurface = Color(0xFFDDE4E8),
      surfaceVariant = Color(0xFF3F484C),
      onSurfaceVariant = Color(0xFFBFC8CC),
      surfaceContainerLowest = Color(0xFF080E12),
      surfaceContainerLow = Color(0xFF141C21),
      surfaceContainer = Color(0xFF182227),
      surfaceContainerHigh = Color(0xFF222C32),
      surfaceContainerHighest = Color(0xFF2D373D),
      outline = Color(0xFF899297),
      outlineVariant = Color(0xFF3F484C),
    )

  fun schemeFor(mood: WeatherMood, darkTheme: Boolean): ColorScheme =
    when (mood) {
      WeatherMood.CLEAR_DAY,
      WeatherMood.PARTLY_CLOUDY_DAY -> if (darkTheme) ClearDayDark else ClearDayLight
      WeatherMood.CLEAR_NIGHT,
      WeatherMood.PARTLY_CLOUDY_NIGHT -> if (darkTheme) ClearNightDark else ClearNightLight
      WeatherMood.CLOUDY,
      WeatherMood.FOG -> if (darkTheme) CloudyDark else CloudyLight
      WeatherMood.RAIN,
      WeatherMood.SNOW,
      WeatherMood.THUNDERSTORM -> if (darkTheme) RainDark else RainLight
    }

  fun extendedFor(mood: WeatherMood, darkTheme: Boolean): WeatherExtendedColors {
    val aqiGood = Color(0xFF2E9E5B)
    val aqiModerate = Color(0xFFD99B16)
    val aqiSensitive = Color(0xFFE06D1F)
    val aqiUnhealthy = Color(0xFFD33B3B)
    val aqiSevere = Color(0xFF8A389E)
    val warmStart = Color(0xFFFFB347)
    val warmEnd = Color(0xFFFF6B4A)
    val coolStart = Color(0xFF56CCF2)

    return when (mood) {
      WeatherMood.CLEAR_DAY ->
        if (darkTheme) {
          WeatherExtendedColors(
            heroStart = Color(0xFF123B6D),
            heroMid = Color(0xFF1B5799),
            heroEnd = Color(0xFF2674BA),
            heroOnSurface = Color(0xFFF6FAFF),
            heroAccent = Color(0xFFFFC95E),
            aqiGood,
            aqiModerate,
            aqiSensitive,
            aqiUnhealthy,
            aqiSevere,
            warmStart,
            warmEnd,
            coolStart,
          )
        } else {
          WeatherExtendedColors(
            heroStart = Color(0xFF1B6EC8),
            heroMid = Color(0xFF3C8CE7),
            heroEnd = Color(0xFF6BB5FF),
            heroOnSurface = Color(0xFFFFFFFF),
            heroAccent = Color(0xFFFFD56B),
            aqiGood,
            aqiModerate,
            aqiSensitive,
            aqiUnhealthy,
            aqiSevere,
            warmStart,
            warmEnd,
            coolStart,
          )
        }

      WeatherMood.PARTLY_CLOUDY_DAY ->
        if (darkTheme) {
          WeatherExtendedColors(
            heroStart = Color(0xFF183657),
            heroMid = Color(0xFF27517C),
            heroEnd = Color(0xFF3B6B96),
            heroOnSurface = Color(0xFFF3F8FF),
            heroAccent = Color(0xFFFFD479),
            aqiGood,
            aqiModerate,
            aqiSensitive,
            aqiUnhealthy,
            aqiSevere,
            warmStart,
            warmEnd,
            coolStart,
          )
        } else {
          WeatherExtendedColors(
            heroStart = Color(0xFF2E6DA4),
            heroMid = Color(0xFF528EC2),
            heroEnd = Color(0xFF86B7DE),
            heroOnSurface = Color(0xFFFFFFFF),
            heroAccent = Color(0xFFFFDE8A),
            aqiGood,
            aqiModerate,
            aqiSensitive,
            aqiUnhealthy,
            aqiSevere,
            warmStart,
            warmEnd,
            coolStart,
          )
        }

      WeatherMood.CLEAR_NIGHT,
      WeatherMood.PARTLY_CLOUDY_NIGHT ->
        WeatherExtendedColors(
          heroStart = Color(0xFF0E1538),
          heroMid = Color(0xFF1B275C),
          heroEnd = Color(0xFF2D3E7E),
          heroOnSurface = Color(0xFFF2F4FF),
          heroAccent = Color(0xFFF5E6A6),
          aqiGood,
          aqiModerate,
          aqiSensitive,
          aqiUnhealthy,
          aqiSevere,
          warmStart,
          warmEnd,
          coolStart,
        )

      WeatherMood.CLOUDY,
      WeatherMood.FOG ->
        if (darkTheme) {
          WeatherExtendedColors(
            heroStart = Color(0xFF1F2D36),
            heroMid = Color(0xFF2F424D),
            heroEnd = Color(0xFF425966),
            heroOnSurface = Color(0xFFEEF4F7),
            heroAccent = Color(0xFFA7D3E6),
            aqiGood,
            aqiModerate,
            aqiSensitive,
            aqiUnhealthy,
            aqiSevere,
            warmStart,
            warmEnd,
            coolStart,
          )
        } else {
          WeatherExtendedColors(
            heroStart = Color(0xFF4D6B7D),
            heroMid = Color(0xFF6B8A9C),
            heroEnd = Color(0xFF93AFBE),
            heroOnSurface = Color(0xFFFFFFFF),
            heroAccent = Color(0xFFE2F3FA),
            aqiGood,
            aqiModerate,
            aqiSensitive,
            aqiUnhealthy,
            aqiSevere,
            warmStart,
            warmEnd,
            coolStart,
          )
        }

      WeatherMood.RAIN ->
        if (darkTheme) {
          WeatherExtendedColors(
            heroStart = Color(0xFF102A3A),
            heroMid = Color(0xFF184259),
            heroEnd = Color(0xFF235B75),
            heroOnSurface = Color(0xFFECF7FC),
            heroAccent = Color(0xFF7AD7F0),
            aqiGood,
            aqiModerate,
            aqiSensitive,
            aqiUnhealthy,
            aqiSevere,
            warmStart,
            warmEnd,
            coolStart,
          )
        } else {
          WeatherExtendedColors(
            heroStart = Color(0xFF1F4F6B),
            heroMid = Color(0xFF2F6E8F),
            heroEnd = Color(0xFF4D91B0),
            heroOnSurface = Color(0xFFFFFFFF),
            heroAccent = Color(0xFFA8E6F7),
            aqiGood,
            aqiModerate,
            aqiSensitive,
            aqiUnhealthy,
            aqiSevere,
            warmStart,
            warmEnd,
            coolStart,
          )
        }

      WeatherMood.SNOW ->
        if (darkTheme) {
          WeatherExtendedColors(
            heroStart = Color(0xFF1E3247),
            heroMid = Color(0xFF2E4B68),
            heroEnd = Color(0xFF486C8E),
            heroOnSurface = Color(0xFFF5FAFF),
            heroAccent = Color(0xFFD6EEFF),
            aqiGood,
            aqiModerate,
            aqiSensitive,
            aqiUnhealthy,
            aqiSevere,
            warmStart,
            warmEnd,
            coolStart,
          )
        } else {
          WeatherExtendedColors(
            heroStart = Color(0xFF4E789E),
            heroMid = Color(0xFF729BBF),
            heroEnd = Color(0xFF9DC0DE),
            heroOnSurface = Color(0xFFFFFFFF),
            heroAccent = Color(0xFFFFFFFF),
            aqiGood,
            aqiModerate,
            aqiSensitive,
            aqiUnhealthy,
            aqiSevere,
            warmStart,
            warmEnd,
            coolStart,
          )
        }

      WeatherMood.THUNDERSTORM ->
        WeatherExtendedColors(
          heroStart = Color(0xFF191D36),
          heroMid = Color(0xFF293257),
          heroEnd = Color(0xFF3E4A75),
          heroOnSurface = Color(0xFFF3F4FF),
          heroAccent = Color(0xFFFFD866),
          aqiGood,
          aqiModerate,
          aqiSensitive,
          aqiUnhealthy,
          aqiSevere,
          warmStart,
          warmEnd,
          coolStart,
        )
    }
  }
}
