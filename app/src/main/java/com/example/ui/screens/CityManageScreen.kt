package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CityWithWeather
import com.example.data.model.GeocodingResult
import com.example.data.model.TempUnit
import com.example.data.model.WeatherFormatters
import com.example.ui.WeatherUiState
import com.example.ui.components.WeatherConditionBadge

private val QuickPickCities =
  listOf(
    GeocodingResult(1816670L, "北京市", "北京", "中国", 39.9042, 116.4074),
    GeocodingResult(1796236L, "上海市", "上海", "中国", 31.2304, 121.4737),
    GeocodingResult(1809858L, "广州市", "广东", "中国", 23.1291, 113.2644),
    GeocodingResult(1795565L, "深圳市", "广东", "中国", 22.5431, 114.0579),
    GeocodingResult(1808926L, "杭州市", "浙江", "中国", 30.2741, 120.1551),
    GeocodingResult(1815286L, "成都市", "四川", "中国", 30.5728, 104.0668),
    GeocodingResult(1850147L, "东京", "东京都", "日本", 35.6762, 139.6503),
    GeocodingResult(2643743L, "伦敦", "英格兰", "英国", 51.5072, -0.1276),
    GeocodingResult(5128581L, "纽约", "纽约州", "美国", 40.7128, -74.0060),
  )

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CityManageScreen(
  uiState: WeatherUiState,
  onSearchQueryChanged: (String) -> Unit,
  onSelectCity: (Long) -> Unit,
  onAddCity: (GeocodingResult) -> Unit,
  onDeleteCity: (Long) -> Unit,
  onLocateClick: () -> Unit,
  onBack: () -> Unit,
) {
  Scaffold(
    containerColor = MaterialTheme.colorScheme.surface,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "管理城市",
            style = MaterialTheme.typography.titleLarge,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("city_manage_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "返回",
            )
          }
        },
        actions = {
          FilledTonalButton(
            onClick = onLocateClick,
            enabled = !uiState.isLocating,
            modifier = Modifier.padding(end = 12.dp).testTag("city_manage_locate_button"),
          ) {
            if (uiState.isLocating) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
              )
            } else {
              Icon(
                imageVector = Icons.Rounded.MyLocation,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text("定位当前")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .widthIn(max = 680.dp)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
      ) {
        OutlinedTextField(
          value = uiState.searchQuery,
          onValueChange = onSearchQueryChanged,
          placeholder = {
            Text(
              text = "搜索全球城市（如：南京、Paris、Tokyo）",
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          leadingIcon = {
            Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
          },
          trailingIcon = {
            if (uiState.isSearching) {
              CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else if (uiState.searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { onSearchQueryChanged("") },
                modifier = Modifier.testTag("clear_search_button"),
              ) {
                Icon(imageVector = Icons.Rounded.Close, contentDescription = "清除搜索")
              }
            }
          },
          singleLine = true,
          shape = MaterialTheme.shapes.extraLarge,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
              unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
          modifier = Modifier.fillMaxWidth().testTag("city_search_input"),
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (uiState.searchQuery.isNotBlank()) {
          SearchResultsList(
            isSearching = uiState.isSearching,
            searchError = uiState.searchError,
            results = uiState.searchResults,
            onAddCity = onAddCity,
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = "热门城市快选",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  QuickPickCities.forEach { city ->
                    val alreadyAdded =
                      uiState.cities.any {
                        !it.city.isCurrentLocation && it.city.name == city.name
                      }
                    AssistChip(
                      onClick = {
                        if (alreadyAdded) {
                          val existing = uiState.cities.first { it.city.name == city.name }
                          onSelectCity(existing.city.id)
                        } else {
                          onAddCity(city)
                        }
                      },
                      label = { Text(city.name) },
                      leadingIcon = {
                        Icon(
                          imageVector =
                            if (alreadyAdded) Icons.Rounded.CheckCircle else Icons.Rounded.Add,
                          contentDescription = null,
                          modifier = Modifier.size(16.dp),
                        )
                      },
                      modifier = Modifier.testTag("quick_city_${city.name}"),
                    )
                  }
                }
              }
            }

            item {
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "已关注城市 (${uiState.cities.size})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            if (uiState.cities.isEmpty()) {
              item {
                Surface(
                  modifier = Modifier.fillMaxWidth(),
                  shape = MaterialTheme.shapes.large,
                  color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                  Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    Text(
                      text = "还没有关注的城市",
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                      text = "请点击上方定位按钮或搜索框添加您的第一个城市",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            } else {
              items(items = uiState.cities, key = { it.city.id }) { item ->
                SavedCityCard(
                  cityWithWeather = item,
                  isSelected = item.city.id == uiState.selectedCityId,
                  tempUnit = uiState.preferences.tempUnit,
                  canDelete = uiState.cities.size > 1,
                  onSelect = { onSelectCity(item.city.id) },
                  onDelete = { onDeleteCity(item.city.id) },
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
private fun SearchResultsList(
  isSearching: Boolean,
  searchError: String?,
  results: List<GeocodingResult>,
  onAddCity: (GeocodingResult) -> Unit,
) {
  when {
    searchError != null -> {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.errorContainer,
      ) {
        Text(
          text = searchError,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onErrorContainer,
          modifier = Modifier.padding(16.dp),
        )
      }
    }
    !isSearching && results.isEmpty() -> {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
      ) {
        Text(
          text = "未找到匹配的城市，请尝试输入完整城市名或英文名称",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(20.dp),
        )
      }
    }
    else -> {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(items = results, key = { it.id }) { result ->
          val subtitle =
            listOfNotNull(result.admin1, result.country)
              .filter { it.isNotBlank() }
              .distinct()
              .joinToString(" · ")
          Card(
            modifier =
              Modifier.fillMaxWidth()
                .clickable { onAddCity(result) }
                .testTag("search_result_${result.id}"),
            shape = MaterialTheme.shapes.medium,
            colors =
              CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = result.name,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                if (subtitle.isNotEmpty()) {
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "添加城市",
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SavedCityCard(
  cityWithWeather: CityWithWeather,
  isSelected: Boolean,
  tempUnit: TempUnit,
  canDelete: Boolean,
  onSelect: () -> Unit,
  onDelete: () -> Unit,
) {
  val city = cityWithWeather.city
  val bundle = cityWithWeather.bundle
  val today = bundle?.daily?.firstOrNull()

  Card(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onSelect)
        .testTag("saved_city_card_${city.id}"),
    shape = MaterialTheme.shapes.large,
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (isSelected) MaterialTheme.colorScheme.primaryContainer
          else MaterialTheme.colorScheme.surfaceContainerLow
      ),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          if (city.isCurrentLocation) {
            Icon(
              imageVector = Icons.Rounded.LocationOn,
              contentDescription = "当前定位",
              tint =
                if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
          }
          Text(
            text = city.name,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color =
              if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
              else MaterialTheme.colorScheme.onSurface,
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        val regionText =
          listOf(city.region, city.country).filter { it.isNotBlank() }.distinct().joinToString(" · ")
        val conditionText =
          bundle?.current?.condition?.labelZh ?: if (regionText.isNotEmpty()) regionText else "点击查看天气"
        Text(
          text =
            if (today != null) {
              "$conditionText  ${WeatherFormatters.formatTempNumber(today.tempMinC, tempUnit)} / ${WeatherFormatters.formatTempNumber(today.tempMaxC, tempUnit)}"
            } else {
              conditionText
            },
          style = MaterialTheme.typography.bodyMedium,
          color =
            if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (bundle != null) {
        WeatherConditionBadge(
          condition = bundle.current.condition,
          isDay = bundle.current.isDay,
          iconSize = 34.dp,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
          text = WeatherFormatters.formatTempNumber(bundle.current.temperatureC, tempUnit),
          style = MaterialTheme.typography.displaySmall,
          color =
            if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurface,
        )
      }

      if (canDelete) {
        Spacer(modifier = Modifier.width(6.dp))
        IconButton(
          onClick = onDelete,
          modifier = Modifier.testTag("delete_city_button_${city.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = "移除城市",
            tint =
              if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
