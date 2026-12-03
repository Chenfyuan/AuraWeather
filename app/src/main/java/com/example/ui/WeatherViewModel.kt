package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.location.LocationTracker
import com.example.data.model.CityWithWeather
import com.example.data.model.GeocodingResult
import com.example.data.model.TempUnit
import com.example.data.model.ThemeAppearance
import com.example.data.model.UserPreferences
import com.example.data.model.WeatherMood
import com.example.data.model.WindUnit
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.WeatherRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherUiState(
  val cities: List<CityWithWeather> = emptyList(),
  val selectedCityId: Long = -1L,
  val preferences: UserPreferences = UserPreferences(),
  val isInitialLoading: Boolean = true,
  val isRefreshing: Boolean = false,
  val isLocating: Boolean = false,
  val hasLocationPermission: Boolean = false,
  val statusBanner: String? = null,
  val searchQuery: String = "",
  val isSearching: Boolean = false,
  val searchResults: List<GeocodingResult> = emptyList(),
  val searchError: String? = null,
) {
  val selectedCityWithWeather: CityWithWeather?
    get() = cities.firstOrNull { it.city.id == selectedCityId } ?: cities.firstOrNull()

  val activeMood: WeatherMood
    get() {
      val current = selectedCityWithWeather?.bundle?.current ?: return WeatherMood.CLEAR_DAY
      return current.condition.resolveMood(current.isDay)
    }
}

private data class TransientUiState(
  val isInitialLoading: Boolean = true,
  val isRefreshing: Boolean = false,
  val isLocating: Boolean = false,
  val hasLocationPermission: Boolean = false,
  val statusBanner: String? = null,
  val searchQuery: String = "",
  val isSearching: Boolean = false,
  val searchResults: List<GeocodingResult> = emptyList(),
  val searchError: String? = null,
)

@OptIn(FlowPreview::class)
class WeatherViewModel(
  private val weatherRepository: WeatherRepository,
  private val preferencesRepository: UserPreferencesRepository,
  private val locationTracker: LocationTracker,
) : ViewModel() {

  private val searchQueryFlow = MutableStateFlow("")
  private val transientState =
    MutableStateFlow(
      TransientUiState(hasLocationPermission = locationTracker.hasLocationPermission())
    )

  val uiState: StateFlow<WeatherUiState> =
    combine(
        weatherRepository.observeCitiesWithWeather(),
        preferencesRepository.preferencesFlow,
        transientState,
      ) { cities, prefs, transient ->
        val resolvedSelectedId =
          when {
            cities.any { it.city.id == prefs.selectedCityId } -> prefs.selectedCityId
            cities.isNotEmpty() -> cities.first().city.id
            else -> -1L
          }
        WeatherUiState(
          cities = cities,
          selectedCityId = resolvedSelectedId,
          preferences = prefs,
          isInitialLoading = transient.isInitialLoading && cities.all { it.bundle == null },
          isRefreshing = transient.isRefreshing,
          isLocating = transient.isLocating,
          hasLocationPermission = transient.hasLocationPermission,
          statusBanner = transient.statusBanner,
          searchQuery = transient.searchQuery,
          isSearching = transient.isSearching,
          searchResults = transient.searchResults,
          searchError = transient.searchError,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WeatherUiState(),
      )

  init {
    bootstrap()
    observeSearchQueries()
  }

  private fun bootstrap() {
    viewModelScope.launch {
      weatherRepository.ensureDefaultCitySeeded()
      val cities = weatherRepository.getCitiesOnce()
      if (locationTracker.hasLocationPermission()) {
        locateAndRefresh(silent = true)
      }
      cities.forEach { city ->
        val result = weatherRepository.refreshCityWeather(city)
        if (result.isFailure) {
          transientState.update {
            it.copy(statusBanner = "部分城市天气刷新失败，正在显示本地缓存")
          }
        }
      }
      transientState.update { it.copy(isInitialLoading = false) }
    }
  }

  private fun observeSearchQueries() {
    viewModelScope.launch {
      searchQueryFlow
        .debounce(350)
        .distinctUntilChanged()
        .collectLatest { query ->
          val trimmed = query.trim()
          if (trimmed.isEmpty()) {
            transientState.update {
              it.copy(isSearching = false, searchResults = emptyList(), searchError = null)
            }
            return@collectLatest
          }
          transientState.update { it.copy(isSearching = true, searchError = null) }
          weatherRepository
            .searchCities(trimmed)
            .onSuccess { results ->
              transientState.update {
                it.copy(isSearching = false, searchResults = results, searchError = null)
              }
            }
            .onFailure {
              transientState.update {
                it.copy(
                  isSearching = false,
                  searchResults = emptyList(),
                  searchError = "城市搜索失败，请检查网络连接后重试",
                )
              }
            }
        }
    }
  }

  fun selectCity(cityId: Long) {
    viewModelScope.launch {
      preferencesRepository.setSelectedCityId(cityId)
      val city = uiState.value.cities.firstOrNull { it.city.id == cityId }?.city ?: return@launch
      val bundle = uiState.value.cities.firstOrNull { it.city.id == cityId }?.bundle
      val isStale =
        bundle == null || System.currentTimeMillis() - bundle.fetchedAtMillis > 10 * 60 * 1000L
      if (isStale) {
        refreshSingleCity(city.id)
      }
    }
  }

  fun refreshSelectedOrAll() {
    viewModelScope.launch {
      transientState.update { it.copy(isRefreshing = true, statusBanner = null) }
      val cities = weatherRepository.getCitiesOnce()
      var anyFailure = false
      cities.forEach { city ->
        val res = weatherRepository.refreshCityWeather(city)
        if (res.isFailure) anyFailure = true
      }
      transientState.update {
        it.copy(
          isRefreshing = false,
          isInitialLoading = false,
          statusBanner = if (anyFailure) "网络暂不可用，正在显示本地缓存天气" else null,
        )
      }
    }
  }

  private suspend fun refreshSingleCity(cityId: Long) {
    val city = weatherRepository.getCitiesOnce().firstOrNull { it.id == cityId } ?: return
    val res = weatherRepository.refreshCityWeather(city)
    if (res.isFailure) {
      transientState.update { it.copy(statusBanner = "网络暂不可用，正在显示本地缓存天气") }
    } else {
      transientState.update { it.copy(statusBanner = null) }
    }
  }

  fun onLocationPermissionResult(granted: Boolean) {
    transientState.update { it.copy(hasLocationPermission = granted) }
    if (granted) {
      locateAndRefresh(silent = false)
    }
  }

  fun locateAndRefresh(silent: Boolean = false) {
    viewModelScope.launch {
      transientState.update {
        it.copy(
          hasLocationPermission = locationTracker.hasLocationPermission(),
          isLocating = true,
          statusBanner = null,
        )
      }
      val resolved = locationTracker.getCurrentLocation()
      if (resolved == null) {
        transientState.update {
          it.copy(
            isLocating = false,
            statusBanner = if (!silent) "暂未获取到定位坐标，可搜索添加城市" else it.statusBanner,
          )
        }
        return@launch
      }
      val savedCity =
        weatherRepository.upsertCurrentLocationCity(
          latitude = resolved.latitude,
          longitude = resolved.longitude,
          cityName = resolved.cityName,
          region = resolved.region,
          country = resolved.country,
        )
      preferencesRepository.setSelectedCityId(savedCity.id)
      val res = weatherRepository.refreshCityWeather(savedCity)
      transientState.update {
        it.copy(
          isLocating = false,
          isInitialLoading = false,
          statusBanner = if (res.isFailure) "已定位到 ${savedCity.name}，但天气拉取失败" else null,
        )
      }
    }
  }

  fun onSearchQueryChanged(query: String) {
    transientState.update { it.copy(searchQuery = query) }
    searchQueryFlow.value = query
  }

  fun addCityAndSelect(result: GeocodingResult, onDone: () -> Unit = {}) {
    viewModelScope.launch {
      val saved = weatherRepository.addCity(result)
      preferencesRepository.setSelectedCityId(saved.id)
      transientState.update {
        it.copy(searchQuery = "", searchResults = emptyList(), searchError = null)
      }
      searchQueryFlow.value = ""
      onDone()
      weatherRepository.refreshCityWeather(saved)
    }
  }

  fun deleteCity(cityId: Long) {
    viewModelScope.launch {
      val currentCities = weatherRepository.getCitiesOnce()
      weatherRepository.deleteCity(cityId)
      if (uiState.value.selectedCityId == cityId) {
        val next = currentCities.firstOrNull { it.id != cityId }
        if (next != null) {
          preferencesRepository.setSelectedCityId(next.id)
        }
      }
    }
  }

  fun dismissStatusBanner() {
    transientState.update { it.copy(statusBanner = null) }
  }

  fun setTempUnit(unit: TempUnit) {
    viewModelScope.launch { preferencesRepository.setTempUnit(unit) }
  }

  fun setWindUnit(unit: WindUnit) {
    viewModelScope.launch { preferencesRepository.setWindUnit(unit) }
  }

  fun setThemeAppearance(appearance: ThemeAppearance) {
    viewModelScope.launch { preferencesRepository.setThemeAppearance(appearance) }
  }

  fun setDynamicWeatherColor(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setDynamicWeatherColor(enabled) }
  }

  class Factory(
    private val weatherRepository: WeatherRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val locationTracker: LocationTracker,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      WeatherViewModel(weatherRepository, preferencesRepository, locationTracker) as T
  }
}
