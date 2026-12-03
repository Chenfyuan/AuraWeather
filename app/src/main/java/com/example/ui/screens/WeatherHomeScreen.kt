package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CityWithWeather
import com.example.data.model.TempUnit
import com.example.data.model.WeatherBundle
import com.example.data.model.WeatherFormatters
import com.example.data.model.WeatherMood
import com.example.data.model.WindUnit
import com.example.ui.WeatherUiState
import com.example.ui.components.AirQualityCard
import com.example.ui.components.DailyForecastCard
import com.example.ui.components.HourlyForecastCard
import com.example.ui.components.WeatherAtmosphereCanvas
import com.example.ui.components.WeatherConditionBadge
import com.example.ui.components.WeatherMetricsGrid
import com.example.ui.theme.LocalWeatherExtendedColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherHomeScreen(
  uiState: WeatherUiState,
  onSelectCity: (Long) -> Unit,
  onRefresh: () -> Unit,
  onLocateClick: () -> Unit,
  onOpenCityManager: () -> Unit,
  onOpenSettings: () -> Unit,
  onDismissBanner: () -> Unit,
) {
  val cities = uiState.cities
  val initialPage =
    cities.indexOfFirst { it.city.id == uiState.selectedCityId }.coerceAtLeast(0)
  val pagerState =
    rememberPagerState(initialPage = initialPage, pageCount = { cities.size.coerceAtLeast(1) })

  LaunchedEffect(uiState.selectedCityId, cities.size) {
    val idx = cities.indexOfFirst { it.city.id == uiState.selectedCityId }
    if (idx >= 0 && idx != pagerState.currentPage && !pagerState.isScrollInProgress) {
      pagerState.animateScrollToPage(idx)
    }
  }

  LaunchedEffect(pagerState, cities) {
    snapshotFlow { pagerState.settledPage }
      .distinctUntilChanged()
      .collect { page ->
        val targetCity = cities.getOrNull(page)?.city ?: return@collect
        if (targetCity.id != uiState.selectedCityId) {
          onSelectCity(targetCity.id)
        }
      }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.surface,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
  ) { innerPadding ->
    PullToRefreshBox(
      isRefreshing = uiState.isRefreshing,
      onRefresh = onRefresh,
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      if (cities.isEmpty()) {
        EmptyCitiesView(
          isLoading = uiState.isInitialLoading,
          onOpenCityManager = onOpenCityManager,
          onLocateClick = onLocateClick,
        )
      } else {
        HorizontalPager(
          state = pagerState,
          modifier = Modifier.fillMaxSize().testTag("city_weather_pager"),
        ) { pageIndex ->
          val item = cities.getOrNull(pageIndex) ?: return@HorizontalPager
          CityWeatherPage(
            cityWithWeather = item,
            totalCities = cities.size,
            currentPage = pageIndex,
            tempUnit = uiState.preferences.tempUnit,
            windUnit = uiState.preferences.windUnit,
            isLocating = uiState.isLocating,
            hasLocationPermission = uiState.hasLocationPermission,
            hasCurrentLocationCity = cities.any { it.city.isCurrentLocation },
            statusBanner = uiState.statusBanner,
            onLocateClick = onLocateClick,
            onRefreshClick = onRefresh,
            onOpenCityManager = onOpenCityManager,
            onOpenSettings = onOpenSettings,
            onDismissBanner = onDismissBanner,
          )
        }
      }
    }
  }
}

@Composable
private fun CityWeatherPage(
  cityWithWeather: CityWithWeather,
  totalCities: Int,
  currentPage: Int,
  tempUnit: TempUnit,
  windUnit: WindUnit,
  isLocating: Boolean,
  hasLocationPermission: Boolean,
  hasCurrentLocationCity: Boolean,
  statusBanner: String?,
  onLocateClick: () -> Unit,
  onRefreshClick: () -> Unit,
  onOpenCityManager: () -> Unit,
  onOpenSettings: () -> Unit,
  onDismissBanner: () -> Unit,
) {
  val city = cityWithWeather.city
  val bundle = cityWithWeather.bundle
  val mood = bundle?.current?.let { it.condition.resolveMood(it.isDay) } ?: WeatherMood.CLEAR_DAY
  val scrollState = rememberScrollState()

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isWideLayout = maxWidth >= 720.dp

    if (isWideLayout) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(scrollState)
            .navigationBarsPadding(),
      ) {
        HeroWeatherBanner(
          cityName = city.name,
          region = city.region,
          isCurrentLocation = city.isCurrentLocation,
          bundle = bundle,
          mood = mood,
          tempUnit = tempUnit,
          totalCities = totalCities,
          currentPage = currentPage,
          isLocating = isLocating,
          onLocateClick = onLocateClick,
          onRefreshClick = onRefreshClick,
          onOpenCityManager = onOpenCityManager,
          onOpenSettings = onOpenSettings,
        )

        Column(
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 24.dp, vertical = 18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          StatusAndLocationBanners(
            statusBanner = statusBanner,
            showLocationPrompt = !hasLocationPermission && !hasCurrentLocationCity,
            isLocating = isLocating,
            onLocateClick = onLocateClick,
            onRefreshClick = onRefreshClick,
            onDismissBanner = onDismissBanner,
          )

          if (bundle == null) {
            WeatherLoadingState()
          } else {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(16.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                HourlyForecastCard(hourly = bundle.hourly, tempUnit = tempUnit)
                AirQualityCard(airQuality = bundle.airQuality)
              }
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                DailyForecastCard(daily = bundle.daily, tempUnit = tempUnit)
                WeatherMetricsGrid(
                  bundle = bundle,
                  tempUnit = tempUnit,
                  windUnit = windUnit,
                )
              }
            }
          }
        }
      }
    } else {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(scrollState)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        HeroWeatherBanner(
          cityName = city.name,
          region = city.region,
          isCurrentLocation = city.isCurrentLocation,
          bundle = bundle,
          mood = mood,
          tempUnit = tempUnit,
          totalCities = totalCities,
          currentPage = currentPage,
          isLocating = isLocating,
          onLocateClick = onLocateClick,
          onRefreshClick = onRefreshClick,
          onOpenCityManager = onOpenCityManager,
          onOpenSettings = onOpenSettings,
        )

        Column(
          modifier =
            Modifier.fillMaxWidth()
              .widthIn(max = 600.dp)
              .padding(horizontal = 16.dp, vertical = 16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          StatusAndLocationBanners(
            statusBanner = statusBanner,
            showLocationPrompt = !hasLocationPermission && !hasCurrentLocationCity,
            isLocating = isLocating,
            onLocateClick = onLocateClick,
            onRefreshClick = onRefreshClick,
            onDismissBanner = onDismissBanner,
          )

          if (bundle == null) {
            WeatherLoadingState()
          } else {
            HourlyForecastCard(hourly = bundle.hourly, tempUnit = tempUnit)
            DailyForecastCard(daily = bundle.daily, tempUnit = tempUnit)
            AirQualityCard(airQuality = bundle.airQuality)
            WeatherMetricsGrid(
              bundle = bundle,
              tempUnit = tempUnit,
              windUnit = windUnit,
            )
            FooterAttribution(fetchedAtMillis = bundle.fetchedAtMillis)
          }
        }
      }
    }
  }
}

@Composable
private fun HeroWeatherBanner(
  cityName: String,
  region: String,
  isCurrentLocation: Boolean,
  bundle: WeatherBundle?,
  mood: WeatherMood,
  tempUnit: TempUnit,
  totalCities: Int,
  currentPage: Int,
  isLocating: Boolean,
  onLocateClick: () -> Unit,
  onRefreshClick: () -> Unit,
  onOpenCityManager: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  val extended = LocalWeatherExtendedColors.current
  val onHero = extended.heroOnSurface
  val today = bundle?.daily?.firstOrNull()

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)),
  ) {
    WeatherAtmosphereCanvas(
      mood = mood,
      modifier = Modifier.matchParentSize(),
    )

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
      // Top Navigation Action Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Surface(
          shape = CircleShape,
          color = Color.White.copy(alpha = 0.16f),
          modifier =
            Modifier.clip(CircleShape)
              .clickable(onClick = onOpenCityManager)
              .testTag("city_selector_pill"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (isCurrentLocation) {
              Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = onHero,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
              text = cityName,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
              color = onHero,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (region.isNotBlank() && region != cityName) {
              Text(
                text = " · $region",
                style = MaterialTheme.typography.bodySmall,
                color = onHero.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.Rounded.KeyboardArrowDown,
              contentDescription = "切换城市",
              tint = onHero,
              modifier = Modifier.size(18.dp),
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onLocateClick,
            enabled = !isLocating,
            modifier = Modifier.testTag("locate_button"),
          ) {
            if (isLocating) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = onHero,
              )
            } else {
              Icon(
                imageVector = Icons.Rounded.MyLocation,
                contentDescription = "定位当前位置",
                tint = onHero,
              )
            }
          }
          IconButton(
            onClick = onOpenCityManager,
            modifier = Modifier.testTag("manage_cities_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.LocationCity,
              contentDescription = "管理城市",
              tint = onHero,
            )
          }
          IconButton(
            onClick = onOpenSettings,
            modifier = Modifier.testTag("settings_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Tune,
              contentDescription = "设置",
              tint = onHero,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      if (bundle != null) {
        val current = bundle.current
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text(
              text = WeatherFormatters.formatTempNumber(current.temperatureC, tempUnit),
              style = MaterialTheme.typography.displayLarge,
              color = onHero,
              modifier = Modifier.testTag("hero_temperature_text"),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              WeatherConditionBadge(
                condition = current.condition,
                isDay = current.isDay,
                iconSize = 26.dp,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = current.condition.labelZh,
                style = MaterialTheme.typography.headlineSmall,
                color = onHero,
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = current.condition.summaryZh,
              style = MaterialTheme.typography.bodyMedium,
              color = onHero.copy(alpha = 0.88f),
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (today != null) {
            HeroStatChip(
              text =
                "最高 ${WeatherFormatters.formatTempNumber(today.tempMaxC, tempUnit)}  最低 ${WeatherFormatters.formatTempNumber(today.tempMinC, tempUnit)}",
              onHero = onHero,
            )
          }
          HeroStatChip(
            text = "体感 ${WeatherFormatters.formatTempNumber(current.apparentTemperatureC, tempUnit)}",
            onHero = onHero,
          )
          bundle.airQuality?.let { aqi ->
            val rating = WeatherFormatters.aqiRating(aqi.usAqi)
            HeroStatChip(text = "空气 ${rating.label} ${aqi.usAqi}", onHero = onHero)
          }
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp, horizontal = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          CircularProgressIndicator(
            color = onHero,
            strokeWidth = 3.dp,
            modifier = Modifier.size(28.dp),
          )
          Spacer(modifier = Modifier.width(14.dp))
          Text(
            text = "正在连接气象站点获取实时天色…",
            style = MaterialTheme.typography.titleMedium,
            color = onHero,
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // City pager dot indicators & subtle refresh trigger
      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (totalCities > 1) {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(totalCities) { idx ->
              val active = idx == currentPage
              Box(
                modifier =
                  Modifier.height(6.dp)
                    .width(if (active) 20.dp else 6.dp)
                    .clip(CircleShape)
                    .background(
                      if (active) onHero else onHero.copy(alpha = 0.4f)
                    )
              )
            }
          }
        } else {
          Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.14f),
            modifier =
              Modifier.clip(CircleShape)
                .clickable(onClick = onRefreshClick)
                .testTag("hero_refresh_chip"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "刷新",
                tint = onHero,
                modifier = Modifier.size(14.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "下拉或点击刷新",
                style = MaterialTheme.typography.labelSmall,
                color = onHero.copy(alpha = 0.9f),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HeroStatChip(text: String, onHero: Color) {
  Surface(
    shape = CircleShape,
    color = Color.White.copy(alpha = 0.17f),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = onHero,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
    )
  }
}

@Composable
private fun StatusAndLocationBanners(
  statusBanner: String?,
  showLocationPrompt: Boolean,
  isLocating: Boolean,
  onLocateClick: () -> Unit,
  onRefreshClick: () -> Unit,
  onDismissBanner: () -> Unit,
) {
  AnimatedVisibility(visible = statusBanner != null, enter = fadeIn(), exit = fadeOut()) {
    if (statusBanner != null) {
      Card(
        modifier = Modifier.fillMaxWidth().testTag("status_banner_card"),
        shape = MaterialTheme.shapes.large,
        colors =
          CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
          ),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.WifiOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = statusBanner,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.weight(1f),
          )
          TextButton(
            onClick = {
              onDismissBanner()
              onRefreshClick()
            },
            modifier = Modifier.testTag("retry_banner_button"),
          ) {
            Text("重试")
          }
        }
      }
    }
  }

  AnimatedVisibility(visible = showLocationPrompt, enter = fadeIn(), exit = fadeOut()) {
    Card(
      modifier = Modifier.fillMaxWidth().testTag("location_prompt_card"),
      shape = MaterialTheme.shapes.large,
      colors =
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.AddLocationAlt,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "获取当前所在城市天气",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Text(
            text = "授权单次定位后即可同步本地实时预报",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Button(
          onClick = onLocateClick,
          enabled = !isLocating,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
          modifier = Modifier.testTag("grant_location_button"),
        ) {
          Text("定位")
        }
      }
    }
  }
}

@Composable
private fun WeatherLoadingState() {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      CircularProgressIndicator(modifier = Modifier.size(32.dp))
      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = "正在同步逐时与 10 日气象数据…",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun EmptyCitiesView(
  isLoading: Boolean,
  onOpenCityManager: () -> Unit,
  onLocateClick: () -> Unit,
) {
  Box(
    modifier = Modifier.fillMaxSize().padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    if (isLoading) {
      CircularProgressIndicator()
    } else {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.LocationCity,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(52.dp),
        )
        Text(
          text = "暂无关注城市",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "开启定位或搜索添加您关心的城市",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          FilledTonalButton(onClick = onLocateClick) { Text("定位当前") }
          Button(onClick = onOpenCityManager) { Text("添加城市") }
        }
      }
    }
  }
}

@Composable
private fun FooterAttribution(fetchedAtMillis: Long) {
  val timeStr =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(fetchedAtMillis))
  Text(
    text = "数据来源：Open-Meteo 气象与空气质量中心 · 更新于 $timeStr",
    style = MaterialTheme.typography.labelSmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
  )
}
