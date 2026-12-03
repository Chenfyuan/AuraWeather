package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.WeatherCondition
import com.example.data.model.WeatherMood
import com.example.ui.theme.LocalWeatherExtendedColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WeatherAtmosphereCanvas(mood: WeatherMood, modifier: Modifier = Modifier) {
  val extended = LocalWeatherExtendedColors.current
  val infinite = rememberInfiniteTransition(label = "atmosphere")
  val phase by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Restart),
      label = "phase",
    )
  val pulse by
    infinite.animateFloat(
      initialValue = 0.85f,
      targetValue = 1.15f,
      animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Reverse),
      label = "pulse",
    )

  Canvas(modifier = modifier) {
    drawRect(
      brush =
        Brush.linearGradient(
          colors = listOf(extended.heroStart, extended.heroMid, extended.heroEnd),
          start = Offset(0f, 0f),
          end = Offset(size.width * 0.7f, size.height),
        )
    )

    when (mood) {
      WeatherMood.CLEAR_DAY -> drawClearDay(extended.heroAccent, phase, pulse)
      WeatherMood.PARTLY_CLOUDY_DAY -> {
        drawClearDay(extended.heroAccent, phase, pulse)
        drawDriftingClouds(Color.White.copy(alpha = 0.16f), phase)
      }
      WeatherMood.CLEAR_NIGHT,
      WeatherMood.PARTLY_CLOUDY_NIGHT -> {
        drawNightStars(extended.heroAccent, extended.heroMid, phase)
        if (mood == WeatherMood.PARTLY_CLOUDY_NIGHT) {
          drawDriftingClouds(Color.White.copy(alpha = 0.08f), phase)
        }
      }
      WeatherMood.CLOUDY,
      WeatherMood.FOG -> drawDriftingClouds(Color.White.copy(alpha = 0.18f), phase)
      WeatherMood.RAIN -> {
        drawDriftingClouds(Color.White.copy(alpha = 0.10f), phase)
        drawRainDrops(extended.heroAccent.copy(alpha = 0.42f), phase)
      }
      WeatherMood.SNOW -> drawSnowFlakes(Color.White.copy(alpha = 0.65f), phase)
      WeatherMood.THUNDERSTORM -> {
        drawDriftingClouds(Color.White.copy(alpha = 0.08f), phase)
        drawRainDrops(extended.heroAccent.copy(alpha = 0.38f), phase)
        drawLightningGlow(extended.heroAccent, phase)
      }
    }
  }
}

private fun DrawScope.drawClearDay(accent: Color, phase: Float, pulse: Float) {
  val center = Offset(size.width * 0.84f, size.height * 0.22f)
  val maxRadius = size.minDimension * 0.56f * pulse
  drawCircle(
    brush =
      Brush.radialGradient(
        colors = listOf(accent.copy(alpha = 0.48f), accent.copy(alpha = 0.14f), Color.Transparent),
        center = center,
        radius = maxRadius,
      ),
    radius = maxRadius,
    center = center,
  )
  rotate(degrees = phase * 360f, pivot = center) {
    val rayCount = 8
    for (i in 0 until rayCount) {
      val angle = (i * (360f / rayCount)) * (PI.toFloat() / 180f)
      val r1 = size.minDimension * 0.17f
      val r2 = size.minDimension * 0.30f
      drawLine(
        color = accent.copy(alpha = 0.24f),
        start = Offset(center.x + cos(angle) * r1, center.y + sin(angle) * r1),
        end = Offset(center.x + cos(angle) * r2, center.y + sin(angle) * r2),
        strokeWidth = 6f,
        cap = StrokeCap.Round,
      )
    }
  }
  drawCircle(
    color = accent.copy(alpha = 0.88f),
    radius = size.minDimension * 0.125f,
    center = center,
  )
}

private fun DrawScope.drawNightStars(accent: Color, cutoutColor: Color, phase: Float) {
  val moonCenter = Offset(size.width * 0.83f, size.height * 0.23f)
  val moonRadius = size.minDimension * 0.11f
  drawCircle(
    brush =
      Brush.radialGradient(
        colors = listOf(accent.copy(alpha = 0.25f), Color.Transparent),
        center = moonCenter,
        radius = moonRadius * 3.2f,
      ),
    radius = moonRadius * 3.2f,
    center = moonCenter,
  )
  drawCircle(color = accent.copy(alpha = 0.92f), radius = moonRadius, center = moonCenter)
  drawCircle(
    color = cutoutColor,
    radius = moonRadius * 0.84f,
    center = Offset(moonCenter.x + moonRadius * 0.42f, moonCenter.y - moonRadius * 0.22f),
  )

  val starPositions =
    listOf(
      Offset(0.14f, 0.18f),
      Offset(0.28f, 0.12f),
      Offset(0.45f, 0.22f),
      Offset(0.62f, 0.15f),
      Offset(0.20f, 0.36f),
      Offset(0.55f, 0.34f),
      Offset(0.71f, 0.40f),
      Offset(0.37f, 0.42f),
    )
  starPositions.forEachIndexed { idx, rel ->
    val twinkle = 0.35f + 0.65f * ((sin((phase * 2 * PI + idx * 1.1).toDouble()).toFloat() + 1f) / 2f)
    drawCircle(
      color = Color.White.copy(alpha = twinkle * 0.85f),
      radius = if (idx % 3 == 0) 3.4f else 2.2f,
      center = Offset(size.width * rel.x, size.height * rel.y),
    )
  }
}

private fun DrawScope.drawDriftingClouds(cloudColor: Color, phase: Float) {
  val shift1 = ((phase * size.width * 0.3f) % (size.width * 0.3f)) - size.width * 0.15f
  val shift2 = ((phase * size.width * 0.2f) % (size.width * 0.2f)) - size.width * 0.1f
  drawCloudBlob(Offset(size.width * 0.72f + shift1, size.height * 0.24f), size.minDimension * 0.22f, cloudColor)
  drawCloudBlob(Offset(size.width * 0.25f - shift2, size.height * 0.35f), size.minDimension * 0.17f, cloudColor.copy(alpha = cloudColor.alpha * 0.8f))
}

private fun DrawScope.drawCloudBlob(center: Offset, scale: Float, color: Color) {
  drawCircle(color = color, radius = scale * 0.68f, center = Offset(center.x - scale * 0.45f, center.y + scale * 0.1f))
  drawCircle(color = color, radius = scale * 0.85f, center = Offset(center.x, center.y - scale * 0.15f))
  drawCircle(color = color, radius = scale * 0.62f, center = Offset(center.x + scale * 0.55f, center.y + scale * 0.12f))
  drawRoundRect(
    color = color,
    topLeft = Offset(center.x - scale * 1.05f, center.y - scale * 0.05f),
    size = Size(scale * 2.15f, scale * 0.82f),
    cornerRadius = CornerRadius(scale * 0.4f, scale * 0.4f),
  )
}

private fun DrawScope.drawRainDrops(dropColor: Color, phase: Float) {
  val columns = 14
  for (i in 0 until columns) {
    val xBase = (i + 0.5f) * (size.width / columns)
    val speedOffset = (i * 0.17f) % 1f
    val progress = (phase * 4f + speedOffset) % 1f
    val y = progress * (size.height + 60f) - 30f
    drawLine(
      color = dropColor,
      start = Offset(xBase, y),
      end = Offset(xBase - 8f, y + 26f),
      strokeWidth = 2.6f,
      cap = StrokeCap.Round,
    )
  }
}

private fun DrawScope.drawSnowFlakes(snowColor: Color, phase: Float) {
  val count = 18
  for (i in 0 until count) {
    val baseX = ((i * 73) % 100) / 100f * size.width
    val progress = (phase * 2.2f + i * 0.13f) % 1f
    val sway = sin((progress * 2 * PI + i).toDouble()).toFloat() * 18f
    val y = progress * size.height
    drawCircle(
      color = snowColor,
      radius = if (i % 3 == 0) 4.5f else 3f,
      center = Offset(baseX + sway, y),
    )
  }
}

private fun DrawScope.drawLightningGlow(accent: Color, phase: Float) {
  val flashAlpha = if ((phase * 6f) % 1f < 0.06f) 0.25f else 0f
  if (flashAlpha > 0f) {
    drawRect(color = accent.copy(alpha = flashAlpha))
  }
}

@Composable
fun WeatherConditionBadge(
  condition: WeatherCondition,
  isDay: Boolean,
  modifier: Modifier = Modifier,
  iconSize: Dp = 28.dp,
) {
  val sunColor = com.example.ui.theme.WeatherBadgeColors.Sun
  val moonColor = com.example.ui.theme.WeatherBadgeColors.Moon
  val moonCutout = com.example.ui.theme.WeatherBadgeColors.MoonCutout
  val cloudColor = com.example.ui.theme.WeatherBadgeColors.Cloud
  val cloudShadow = com.example.ui.theme.WeatherBadgeColors.CloudShadow
  val rainColor = com.example.ui.theme.WeatherBadgeColors.Rain
  val snowColor = com.example.ui.theme.WeatherBadgeColors.Snow
  val boltColor = com.example.ui.theme.WeatherBadgeColors.Bolt

  Canvas(modifier = modifier.size(iconSize)) {
    val w = size.width
    val h = size.height

    when (condition) {
      WeatherCondition.CLEAR,
      WeatherCondition.MAINLY_CLEAR -> {
        if (isDay) {
          drawCircle(color = sunColor.copy(alpha = 0.28f), radius = w * 0.44f, center = Offset(w * 0.5f, h * 0.5f))
          drawCircle(color = sunColor, radius = w * 0.28f, center = Offset(w * 0.5f, h * 0.5f))
        } else {
          drawCircle(color = moonColor, radius = w * 0.28f, center = Offset(w * 0.48f, h * 0.5f))
          drawCircle(color = moonCutout, radius = w * 0.23f, center = Offset(w * 0.59f, h * 0.42f))
        }
      }

      WeatherCondition.PARTLY_CLOUDY -> {
        if (isDay) {
          drawCircle(color = sunColor, radius = w * 0.20f, center = Offset(w * 0.65f, h * 0.34f))
        } else {
          drawCircle(color = moonColor, radius = w * 0.18f, center = Offset(w * 0.66f, h * 0.34f))
        }
        drawMiniCloud(Offset(w * 0.45f, h * 0.60f), w * 0.28f, cloudColor)
      }

      WeatherCondition.OVERCAST -> {
        drawMiniCloud(Offset(w * 0.56f, h * 0.45f), w * 0.23f, cloudShadow)
        drawMiniCloud(Offset(w * 0.44f, h * 0.58f), w * 0.28f, cloudColor)
      }

      WeatherCondition.FOG -> {
        drawMiniCloud(Offset(w * 0.5f, h * 0.42f), w * 0.24f, cloudColor)
        for (row in 0..1) {
          val y = h * (0.72f + row * 0.13f)
          drawLine(
            color = cloudShadow,
            start = Offset(w * 0.2f, y),
            end = Offset(w * 0.8f, y),
            strokeWidth = w * 0.08f,
            cap = StrokeCap.Round,
          )
        }
      }

      WeatherCondition.DRIZZLE,
      WeatherCondition.RAIN,
      WeatherCondition.HEAVY_RAIN,
      WeatherCondition.SHOWERS -> {
        drawMiniCloud(Offset(w * 0.5f, h * 0.42f), w * 0.27f, cloudColor)
        val drops = if (condition == WeatherCondition.HEAVY_RAIN) 3 else 2
        for (i in 0 until drops) {
          val x = w * (0.34f + i * 0.17f)
          drawLine(
            color = rainColor,
            start = Offset(x, h * 0.68f),
            end = Offset(x - w * 0.06f, h * 0.86f),
            strokeWidth = w * 0.08f,
            cap = StrokeCap.Round,
          )
        }
      }

      WeatherCondition.FREEZING_RAIN,
      WeatherCondition.SNOW -> {
        drawMiniCloud(Offset(w * 0.5f, h * 0.42f), w * 0.27f, cloudColor)
        for (i in 0..2) {
          drawCircle(
            color = snowColor,
            radius = w * 0.055f,
            center = Offset(w * (0.32f + i * 0.18f), h * 0.78f),
          )
        }
      }

      WeatherCondition.THUNDERSTORM -> {
        drawMiniCloud(Offset(w * 0.5f, h * 0.38f), w * 0.27f, cloudShadow)
        val bolt =
          Path().apply {
            moveTo(w * 0.54f, h * 0.52f)
            lineTo(w * 0.40f, h * 0.72f)
            lineTo(w * 0.51f, h * 0.72f)
            lineTo(w * 0.44f, h * 0.92f)
            lineTo(w * 0.64f, h * 0.66f)
            lineTo(w * 0.52f, h * 0.66f)
            close()
          }
        drawPath(path = bolt, color = boltColor)
      }
    }
  }
}

private fun DrawScope.drawMiniCloud(center: Offset, scale: Float, color: Color) {
  drawCircle(color = color, radius = scale * 0.58f, center = Offset(center.x - scale * 0.42f, center.y + scale * 0.08f))
  drawCircle(color = color, radius = scale * 0.72f, center = Offset(center.x, center.y - scale * 0.12f))
  drawCircle(color = color, radius = scale * 0.52f, center = Offset(center.x + scale * 0.46f, center.y + scale * 0.10f))
  drawRoundRect(
    color = color,
    topLeft = Offset(center.x - scale * 0.95f, center.y - scale * 0.02f),
    size = Size(scale * 1.92f, scale * 0.68f),
    cornerRadius = CornerRadius(scale * 0.34f, scale * 0.34f),
  )
}
