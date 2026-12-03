package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AirQualityData
import com.example.data.model.DailyPoint
import com.example.data.model.HourlyPoint
import com.example.data.model.TempUnit
import com.example.data.model.WeatherFormatters
import com.example.ui.theme.LocalWeatherExtendedColors
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun HourlyForecastCard(
  hourly: List<HourlyPoint>,
  tempUnit: TempUnit,
  modifier: Modifier = Modifier,
) {
  if (hourly.isEmpty()) return
  var selectedIndex by remember(hourly) { mutableIntStateOf(0) }
  val selected = hourly.getOrElse(selectedIndex) { hourly.first() }
  val scrollState = rememberScrollState()

  val minTemp = remember(hourly) { hourly.minOf { it.temperatureC } }
  val maxTemp = remember(hourly) { hourly.maxOf { it.temperatureC } }
  val tempRange = max(1.0, maxTemp - minTemp)

  val primaryColor = MaterialTheme.colorScheme.primary
  val primaryContainer = MaterialTheme.colorScheme.primaryContainer
  val onSurface = MaterialTheme.colorScheme.onSurface
  val surfaceContainerLow = MaterialTheme.colorScheme.surfaceContainerLow
  val outlineVariant = MaterialTheme.colorScheme.outlineVariant

  Card(
    modifier = modifier.fillMaxWidth().testTag("hourly_forecast_card"),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = surfaceContainerLow),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.Schedule,
            contentDescription = null,
            tint = primaryColor,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "24 小时预报",
            style = MaterialTheme.typography.titleMedium,
            color = onSurface,
          )
        }
        Surface(
          shape = CircleShape,
          color = primaryContainer.copy(alpha = 0.7f),
        ) {
          Text(
            text =
              "${selected.hourLabel} · ${selected.condition.labelZh} ${WeatherFormatters.formatTempNumber(selected.temperatureC, tempUnit)}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      val slotWidth = 64.dp
      val totalWidth = slotWidth * hourly.size

      Box(modifier = Modifier.fillMaxWidth().horizontalScroll(scrollState)) {
        Column(modifier = Modifier.width(totalWidth)) {
          Row(modifier = Modifier.fillMaxWidth()) {
            hourly.forEachIndexed { index, point ->
              val isSelected = index == selectedIndex
              Column(
                modifier =
                  Modifier.width(slotWidth)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                      if (isSelected) primaryContainer.copy(alpha = 0.55f) else Color.Transparent
                    )
                    .clickable { selectedIndex = index }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(
                  text = point.hourLabel,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  color =
                    if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                WeatherConditionBadge(
                  condition = point.condition,
                  isDay = point.isDay,
                  iconSize = 26.dp,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text =
                    if (point.precipitationProbability > 5) "${point.precipitationProbability}%"
                    else "",
                  style = MaterialTheme.typography.labelSmall,
                  color = primaryColor,
                  modifier = Modifier.height(14.dp),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = WeatherFormatters.formatTempNumber(point.temperatureC, tempUnit),
                  style = MaterialTheme.typography.titleMedium,
                  color = onSurface,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Smooth Bezier temperature curve across all 24 hours
          Canvas(modifier = Modifier.width(totalWidth).height(64.dp)) {
            val stepX = size.width / hourly.size
            val topPad = 14.dp.toPx()
            val bottomPad = 12.dp.toPx()
            val usableHeight = size.height - topPad - bottomPad

            val points =
              hourly.mapIndexed { idx, item ->
                val x = stepX * idx + stepX / 2f
                val ratio = ((item.temperatureC - minTemp) / tempRange).toFloat()
                val y = topPad + (1f - ratio) * usableHeight
                Offset(x, y)
              }

            if (points.size >= 2) {
              val linePath = Path().apply { moveTo(points.first().x, points.first().y) }
              val fillPath =
                Path().apply {
                  moveTo(points.first().x, size.height)
                  lineTo(points.first().x, points.first().y)
                }

              for (i in 0 until points.size - 1) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val midX = (p0.x + p1.x) / 2f
                linePath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                fillPath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
              }

              fillPath.lineTo(points.last().x, size.height)
              fillPath.close()

              drawPath(
                path = fillPath,
                brush =
                  Brush.verticalGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.24f), Color.Transparent)
                  ),
              )
              drawPath(
                path = linePath,
                color = primaryColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
              )
            }

            // Baseline reference & active node
            drawLine(
              color = outlineVariant.copy(alpha = 0.4f),
              start = Offset(0f, size.height - 1f),
              end = Offset(size.width, size.height - 1f),
              strokeWidth = 1.dp.toPx(),
            )

            points.forEachIndexed { idx, pt ->
              if (idx == selectedIndex) {
                drawCircle(
                  color = primaryColor.copy(alpha = 0.25f),
                  radius = 10.dp.toPx(),
                  center = pt,
                )
                drawCircle(color = primaryColor, radius = 5.dp.toPx(), center = pt)
                drawCircle(color = Color.White, radius = 2.dp.toPx(), center = pt)
              } else if (idx % 3 == 0) {
                drawCircle(
                  color = primaryColor.copy(alpha = 0.65f),
                  radius = 2.5.dp.toPx(),
                  center = pt,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun DailyForecastCard(
  daily: List<DailyPoint>,
  tempUnit: TempUnit,
  modifier: Modifier = Modifier,
) {
  if (daily.isEmpty()) return
  val globalMin = remember(daily) { daily.minOf { it.tempMinC } }
  val globalMax = remember(daily) { daily.maxOf { it.tempMaxC } }
  val globalSpan = max(1.0, globalMax - globalMin)
  val extended = LocalWeatherExtendedColors.current

  Card(
    modifier = modifier.fillMaxWidth().testTag("daily_forecast_card"),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.CalendarMonth,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "${daily.size} 日趋势预报",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      daily.forEachIndexed { index, item ->
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.width(56.dp)) {
            Text(
              text = item.dayLabel,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = item.dateLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Row(
            modifier = Modifier.width(74.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            WeatherConditionBadge(
              condition = item.condition,
              isDay = true,
              iconSize = 26.dp,
            )
            if (item.precipitationProbabilityMax >= 15) {
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "${item.precipitationProbabilityMax}%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }

          Text(
            text = WeatherFormatters.formatTempNumber(item.tempMinC, tempUnit),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(34.dp),
          )

          // Relative temperature range capsule bar
          BoxWithConstraints(
            modifier =
              Modifier.weight(1f)
                .height(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
          ) {
            val startFraction = ((item.tempMinC - globalMin) / globalSpan).toFloat().coerceIn(0f, 0.9f)
            val endFraction = ((item.tempMaxC - globalMin) / globalSpan).toFloat().coerceIn(startFraction + 0.1f, 1f)
            val barWidth = maxWidth * (endFraction - startFraction)
            val barOffset = maxWidth * startFraction

            Box(
              modifier =
                Modifier.offset(x = barOffset)
                  .width(barWidth)
                  .height(8.dp)
                  .clip(CircleShape)
                  .background(
                    Brush.horizontalGradient(
                      colors =
                        listOf(
                          extended.coolBarStart,
                          extended.warmBarStart,
                          extended.warmBarEnd,
                        )
                    )
                  )
            )
          }

          Spacer(modifier = Modifier.width(10.dp))

          Text(
            text = WeatherFormatters.formatTempNumber(item.tempMaxC, tempUnit),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(34.dp),
          )
        }

        if (index < daily.lastIndex) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
        }
      }
    }
  }
}

@Composable
fun AirQualityCard(
  airQuality: AirQualityData?,
  modifier: Modifier = Modifier,
) {
  if (airQuality == null) return
  val rating = WeatherFormatters.aqiRating(airQuality.usAqi)
  val extended = LocalWeatherExtendedColors.current
  val tierColor =
    when (rating.tier) {
      0 -> extended.aqiGood
      1 -> extended.aqiModerate
      2 -> extended.aqiSensitive
      3 -> extended.aqiUnhealthy
      else -> extended.aqiSevere
    }
  val progressTarget = (airQuality.usAqi / 250f).coerceIn(0.05f, 1f)
  val animatedProgress by
    animateFloatAsState(targetValue = progressTarget, animationSpec = tween(700), label = "aqiArc")

  Card(
    modifier = modifier.fillMaxWidth().testTag("air_quality_card"),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.Air,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "空气质量 (AQI)",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Surface(
          shape = CircleShape,
          color = tierColor.copy(alpha = 0.16f),
        ) {
          Text(
            text = rating.label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = tierColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
        Box(
          modifier = Modifier.size(width = 112.dp, height = 74.dp),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val strokePx = 10.dp.toPx()
            drawArc(
              color = trackColor,
              startAngle = 150f,
              sweepAngle = 240f,
              useCenter = false,
              style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            drawArc(
              color = tierColor,
              startAngle = 150f,
              sweepAngle = 240f * animatedProgress,
              useCenter = false,
              style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "${airQuality.usAqi}",
              style = MaterialTheme.typography.headlineMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "US AQI",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
          text = rating.advice,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PollutantChip("PM2.5", "${airQuality.pm25.roundToInt()} µg/m³", Modifier.weight(1f))
        PollutantChip("PM10", "${airQuality.pm10.roundToInt()} µg/m³", Modifier.weight(1f))
        PollutantChip("O₃", "${airQuality.ozone.roundToInt()} µg/m³", Modifier.weight(1f))
        PollutantChip("NO₂", "${airQuality.no2.roundToInt()} µg/m³", Modifier.weight(1f))
      }
    }
  }
}

@Composable
private fun PollutantChip(label: String, value: String, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceContainer,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
