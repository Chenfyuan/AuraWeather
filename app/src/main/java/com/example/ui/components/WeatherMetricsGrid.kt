package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CompassCalibration
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.TempUnit
import com.example.data.model.WeatherBundle
import com.example.data.model.WeatherFormatters
import com.example.data.model.WindUnit
import com.example.ui.theme.LocalWeatherExtendedColors
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun WeatherMetricsGrid(
  bundle: WeatherBundle,
  tempUnit: TempUnit,
  windUnit: WindUnit,
  modifier: Modifier = Modifier,
) {
  val current = bundle.current
  val today = bundle.daily.firstOrNull()
  val uvMax = today?.uvIndexMax ?: bundle.hourly.firstOrNull()?.uvIndex ?: 0.0
  val uvInfo = WeatherFormatters.uvRating(uvMax)

  Column(
    modifier = modifier.fillMaxWidth().testTag("weather_metrics_grid"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      MetricTileCard(
        icon = Icons.Rounded.WbSunny,
        title = "紫外线指数",
        primaryValue = "${uvMax.roundToInt()} · ${uvInfo.label}",
        subtitle = uvInfo.advice,
        modifier = Modifier.weight(1f),
      ) {
        UvScaleIndicator(uvIndex = uvMax)
      }

      MetricTileCard(
        icon = Icons.Rounded.WaterDrop,
        title = "相对湿度",
        primaryValue = "${current.humidityPercent}%",
        subtitle = "当前云量 ${current.cloudCoverPercent}% · 降水 ${String.format("%.1f", current.precipitationMm)} mm",
        modifier = Modifier.weight(1f),
      ) {
        HumidityProgressBar(humidity = current.humidityPercent)
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      MetricTileCard(
        icon = Icons.Rounded.CompassCalibration,
        title = "风速与风向",
        primaryValue = WeatherFormatters.formatWind(current.windSpeedKmh, windUnit),
        subtitle =
          "${WeatherFormatters.windDirectionZh(current.windDirectionDeg)} · ${WeatherFormatters.windScaleZh(current.windSpeedKmh)}",
        modifier = Modifier.weight(1f),
      ) {
        WindCompassCanvas(directionDeg = current.windDirectionDeg)
      }

      MetricTileCard(
        icon = Icons.Rounded.Thermostat,
        title = "体感与气压",
        primaryValue = WeatherFormatters.formatTempWithUnit(current.apparentTemperatureC, tempUnit),
        subtitle = "海平面气压 ${current.pressureHpa.roundToInt()} hPa",
        modifier = Modifier.weight(1f),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Icon(
            imageVector = Icons.Rounded.Speed,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text =
              when {
                current.pressureHpa >= 1020 -> "高压晴稳"
                current.pressureHpa <= 1005 -> "低压偏湿"
                else -> "气压平稳"
              },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }

    if (today != null && today.sunriseIso.isNotBlank() && today.sunsetIso.isNotBlank()) {
      SunPathCard(
        sunriseIso = today.sunriseIso,
        sunsetIso = today.sunsetIso,
        isDay = current.isDay,
      )
    }

    LifestyleAdviceCard(bundle = bundle, tempUnit = tempUnit)
  }
}

@Composable
private fun MetricTileCard(
  icon: ImageVector,
  title: String,
  primaryValue: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  visual: @Composable () -> Unit = {},
) {
  Card(
    modifier = modifier,
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = primaryValue,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(8.dp))
      visual()
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun UvScaleIndicator(uvIndex: Double) {
  val extended = LocalWeatherExtendedColors.current
  val ratio = (uvIndex / 11.0).toFloat().coerceIn(0.05f, 1f)
  val dotColor = MaterialTheme.colorScheme.onSurface
  Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
    drawLine(
      brush =
        Brush.horizontalGradient(
          colors =
            listOf(
              extended.aqiGood,
              extended.aqiModerate,
              extended.aqiSensitive,
              extended.aqiUnhealthy,
              extended.aqiSevere,
            )
        ),
      start = Offset(4.dp.toPx(), size.height / 2f),
      end = Offset(size.width - 4.dp.toPx(), size.height / 2f),
      strokeWidth = 6.dp.toPx(),
      cap = StrokeCap.Round,
    )
    val x = 4.dp.toPx() + (size.width - 8.dp.toPx()) * ratio
    drawCircle(color = Color.White, radius = 5.dp.toPx(), center = Offset(x, size.height / 2f))
    drawCircle(color = dotColor, radius = 3.dp.toPx(), center = Offset(x, size.height / 2f))
  }
}

@Composable
private fun HumidityProgressBar(humidity: Int) {
  val track = MaterialTheme.colorScheme.surfaceContainerHighest
  val primary = MaterialTheme.colorScheme.primary
  val ratio = (humidity / 100f).coerceIn(0.04f, 1f)
  Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
    val startX = 3.dp.toPx()
    val endX = size.width - 3.dp.toPx()
    drawLine(
      color = track,
      start = Offset(startX, size.height / 2f),
      end = Offset(endX, size.height / 2f),
      strokeWidth = 6.dp.toPx(),
      cap = StrokeCap.Round,
    )
    drawLine(
      color = primary,
      start = Offset(startX, size.height / 2f),
      end = Offset(startX + (endX - startX) * ratio, size.height / 2f),
      strokeWidth = 6.dp.toPx(),
      cap = StrokeCap.Round,
    )
  }
}

@Composable
private fun WindCompassCanvas(directionDeg: Int) {
  val outline = MaterialTheme.colorScheme.outlineVariant
  val primary = MaterialTheme.colorScheme.primary
  Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
    Canvas(modifier = Modifier.size(36.dp)) {
      drawCircle(
        color = outline.copy(alpha = 0.7f),
        style = Stroke(width = 2.dp.toPx()),
      )
      rotate(degrees = directionDeg.toFloat()) {
        drawLine(
          color = primary,
          start = Offset(size.width / 2f, size.height * 0.78f),
          end = Offset(size.width / 2f, size.height * 0.20f),
          strokeWidth = 2.6.dp.toPx(),
          cap = StrokeCap.Round,
        )
        drawCircle(
          color = primary,
          radius = 3.dp.toPx(),
          center = Offset(size.width / 2f, size.height * 0.20f),
        )
      }
    }
  }
}

@Composable
private fun SunPathCard(sunriseIso: String, sunsetIso: String, isDay: Boolean) {
  val sunriseLabel = sunriseIso.substringAfter('T', "06:30").take(5)
  val sunsetLabel = sunsetIso.substringAfter('T', "17:30").take(5)
  val progress = computeSunProgress(sunriseIso, sunsetIso, isDay)
  val extended = LocalWeatherExtendedColors.current
  val arcTrack = MaterialTheme.colorScheme.outlineVariant
  val sunTint = extended.heroAccent

  Card(
    modifier = Modifier.fillMaxWidth().testTag("sun_path_card"),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.WbSunny,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "日出与日落",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Text(
          text = if (isDay) "白昼光照中" else "已进入夜间",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Canvas(modifier = Modifier.fillMaxWidth().height(72.dp)) {
        val marginX = 28.dp.toPx()
        val horizonY = size.height - 14.dp.toPx()
        val radiusX = (size.width - marginX * 2) / 2f
        val radiusY = horizonY - 10.dp.toPx()
        val centerX = size.width / 2f

        drawLine(
          color = arcTrack.copy(alpha = 0.6f),
          start = Offset(marginX - 10.dp.toPx(), horizonY),
          end = Offset(size.width - marginX + 10.dp.toPx(), horizonY),
          strokeWidth = 1.5.dp.toPx(),
        )

        drawArc(
          color = arcTrack,
          startAngle = 180f,
          sweepAngle = 180f,
          useCenter = false,
          topLeft = Offset(centerX - radiusX, horizonY - radiusY),
          size = androidx.compose.ui.geometry.Size(radiusX * 2, radiusY * 2),
          style =
            Stroke(
              width = 2.5.dp.toPx(),
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
            ),
        )

        if (progress in 0f..1f) {
          drawArc(
            color = sunTint,
            startAngle = 180f,
            sweepAngle = 180f * progress,
            useCenter = false,
            topLeft = Offset(centerX - radiusX, horizonY - radiusY),
            size = androidx.compose.ui.geometry.Size(radiusX * 2, radiusY * 2),
            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
          )
          val theta = PI * (1.0 - progress.toDouble())
          val sunX = centerX + (radiusX * cos(theta)).toFloat()
          val sunY = horizonY - (radiusY * sin(theta)).toFloat()
          drawCircle(color = sunTint.copy(alpha = 0.3f), radius = 12.dp.toPx(), center = Offset(sunX, sunY))
          drawCircle(color = sunTint, radius = 6.dp.toPx(), center = Offset(sunX, sunY))
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "日出 $sunriseLabel",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "日落 $sunsetLabel",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

private fun computeSunProgress(sunriseIso: String, sunsetIso: String, isDay: Boolean): Float {
  if (!isDay) return -1f
  return runCatching {
      val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
      val rise = parser.parse(sunriseIso)?.time ?: return@runCatching 0.5f
      val set = parser.parse(sunsetIso)?.time ?: return@runCatching 0.5f
      val now = System.currentTimeMillis()
      if (set <= rise) 0.5f else ((now - rise).toFloat() / (set - rise).toFloat()).coerceIn(0.02f, 0.98f)
    }
    .getOrDefault(0.5f)
}

@Composable
fun LifestyleAdviceCard(
  bundle: WeatherBundle,
  tempUnit: TempUnit,
  modifier: Modifier = Modifier,
) {
  val tips = WeatherFormatters.buildLifestyleTips(bundle, tempUnit)
  Card(
    modifier = modifier.fillMaxWidth().testTag("lifestyle_advice_card"),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "生活与出行建议",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      tips.chunked(2).forEachIndexed { rowIdx, pair ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          pair.forEach { tip ->
            Surface(
              modifier = Modifier.weight(1f),
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(
                  text = tip.title,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = tip.value,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = tip.detail,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
        if (rowIdx == 0) Spacer(modifier = Modifier.height(10.dp))
      }
    }
  }
}
