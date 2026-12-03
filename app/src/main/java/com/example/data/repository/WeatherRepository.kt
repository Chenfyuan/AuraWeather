package com.example.data.repository

import com.example.data.local.SavedCityEntity
import com.example.data.local.WeatherCacheEntity
import com.example.data.local.WeatherDao
import com.example.data.model.AirQualityData
import com.example.data.model.CityWithWeather
import com.example.data.model.CurrentWeather
import com.example.data.model.DailyPoint
import com.example.data.model.GeocodingResult
import com.example.data.model.HourlyPoint
import com.example.data.model.SavedCity
import com.example.data.model.WeatherBundle
import com.example.data.remote.AirQualityApiService
import com.example.data.remote.AirQualityResponseDto
import com.example.data.remote.ForecastApiService
import com.example.data.remote.ForecastResponseDto
import com.example.data.remote.GeocodingApiService
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@JsonClass(generateAdapter = true)
data class CachedHourlyItem(
  val timeIso: String,
  val hourLabel: String,
  val temperatureC: Double,
  val weatherCode: Int,
  val precipitationProbability: Int,
  val uvIndex: Double,
  val humidityPercent: Int,
  val isDay: Boolean,
)

@JsonClass(generateAdapter = true)
data class CachedHourlyList(val items: List<CachedHourlyItem>)

@JsonClass(generateAdapter = true)
data class CachedDailyItem(
  val dateIso: String,
  val dayLabel: String,
  val dateLabel: String,
  val weatherCode: Int,
  val tempMaxC: Double,
  val tempMinC: Double,
  val sunriseIso: String,
  val sunsetIso: String,
  val uvIndexMax: Double,
  val precipitationProbabilityMax: Int,
)

@JsonClass(generateAdapter = true)
data class CachedDailyList(val items: List<CachedDailyItem>)

@JsonClass(generateAdapter = true)
data class CachedAirQuality(
  val usAqi: Int,
  val europeanAqi: Int,
  val pm25: Double,
  val pm10: Double,
  val no2: Double,
  val ozone: Double,
)

class WeatherRepository(
  private val weatherDao: WeatherDao,
  private val forecastApi: ForecastApiService,
  private val airQualityApi: AirQualityApiService,
  private val geocodingApi: GeocodingApiService,
) {
  private val moshi = Moshi.Builder().build()
  private val hourlyAdapter = moshi.adapter(CachedHourlyList::class.java)
  private val dailyAdapter = moshi.adapter(CachedDailyList::class.java)
  private val aqiAdapter = moshi.adapter(CachedAirQuality::class.java)

  fun observeCitiesWithWeather(): Flow<List<CityWithWeather>> =
    combine(weatherDao.observeCities(), weatherDao.observeAllCaches()) { cities, caches ->
      val cacheMap = caches.associateBy { it.cityId }
      cities.map { entity ->
        val savedCity = entity.toDomain()
        val cached = cacheMap[entity.id]?.toDomain(savedCity.name)
        CityWithWeather(city = savedCity, bundle = cached, isFromCache = cached != null)
      }
    }

  suspend fun ensureDefaultCitySeeded() {
    if (weatherDao.getCityCount() == 0) {
      weatherDao.upsertCity(
        SavedCityEntity(
          name = "北京市",
          region = "北京",
          country = "中国",
          latitude = 39.9042,
          longitude = 116.4074,
          isCurrentLocation = false,
          sortOrder = 0,
        )
      )
    }
  }

  suspend fun getCitiesOnce(): List<SavedCity> = weatherDao.getCitiesOnce().map { it.toDomain() }

  suspend fun refreshCityWeather(city: SavedCity): Result<WeatherBundle> =
    withContext(Dispatchers.IO) {
      runCatching {
        coroutineScope {
          val forecastDeferred = async {
            forecastApi.getForecast(latitude = city.latitude, longitude = city.longitude)
          }
          val airQualityDeferred = async {
            runCatching {
                airQualityApi.getAirQuality(latitude = city.latitude, longitude = city.longitude)
              }
              .getOrNull()
          }

          val forecastDto = forecastDeferred.await()
          val airQualityDto = airQualityDeferred.await()
          val bundle = mapToBundle(city, forecastDto, airQualityDto)
          weatherDao.upsertCache(bundle.toEntity())
          bundle
        }
      }
    }

  suspend fun searchCities(query: String): Result<List<GeocodingResult>> =
    withContext(Dispatchers.IO) {
      val trimmed = query.trim()
      if (trimmed.isEmpty()) return@withContext Result.success(emptyList())
      runCatching {
        val response = geocodingApi.searchLocations(name = trimmed, language = "zh")
        response.results.orEmpty().map {
          GeocodingResult(
            id = it.id,
            name = it.name,
            admin1 = it.admin1,
            country = it.country,
            latitude = it.latitude,
            longitude = it.longitude,
          )
        }
      }
    }

  suspend fun addCity(result: GeocodingResult): SavedCity {
    val existing = weatherDao.getCitiesOnce()
    val duplicate =
      existing.firstOrNull {
        abs(it.latitude - result.latitude) < 0.05 &&
          abs(it.longitude - result.longitude) < 0.05 &&
          !it.isCurrentLocation
      }
    if (duplicate != null) return duplicate.toDomain()

    val nextOrder = (existing.maxOfOrNull { it.sortOrder } ?: 0) + 1
    val insertedId =
      weatherDao.upsertCity(
        SavedCityEntity(
          name = result.name,
          region = result.admin1.orEmpty(),
          country = result.country.orEmpty(),
          latitude = result.latitude,
          longitude = result.longitude,
          isCurrentLocation = false,
          sortOrder = nextOrder,
        )
      )
    return SavedCity(
      id = insertedId,
      name = result.name,
      region = result.admin1.orEmpty(),
      country = result.country.orEmpty(),
      latitude = result.latitude,
      longitude = result.longitude,
      isCurrentLocation = false,
      sortOrder = nextOrder,
    )
  }

  suspend fun upsertCurrentLocationCity(
    latitude: Double,
    longitude: Double,
    cityName: String,
    region: String,
    country: String,
  ): SavedCity {
    val existing = weatherDao.getCurrentLocationCity()
    val entity =
      SavedCityEntity(
        id = existing?.id ?: 0,
        name = cityName,
        region = region,
        country = country,
        latitude = latitude,
        longitude = longitude,
        isCurrentLocation = true,
        sortOrder = -1,
      )
    val id = weatherDao.upsertCity(entity)
    val resolvedId = if (existing != null) existing.id else id
    return entity.copy(id = resolvedId).toDomain()
  }

  suspend fun deleteCity(cityId: Long) {
    weatherDao.deleteCityById(cityId)
    weatherDao.deleteCacheByCityId(cityId)
  }

  private fun mapToBundle(
    city: SavedCity,
    forecast: ForecastResponseDto,
    airQuality: AirQualityResponseDto?,
  ): WeatherBundle {
    val currentDto = forecast.current
    val current =
      CurrentWeather(
        temperatureC = currentDto?.temperature2m ?: 0.0,
        apparentTemperatureC = currentDto?.apparentTemperature ?: currentDto?.temperature2m ?: 0.0,
        humidityPercent = currentDto?.relativeHumidity2m ?: 0,
        isDay = (currentDto?.isDay ?: 1) == 1,
        precipitationMm = currentDto?.precipitation ?: 0.0,
        weatherCode = currentDto?.weatherCode ?: 0,
        cloudCoverPercent = currentDto?.cloudCover ?: 0,
        pressureHpa = currentDto?.pressureMsl ?: 1013.0,
        windSpeedKmh = currentDto?.windSpeed10m ?: 0.0,
        windDirectionDeg = currentDto?.windDirection10m ?: 0,
      )

    val currentIsoPrefix = currentDto?.time?.take(13)
    val hourlyDto = forecast.hourly
    val allHours =
      if (hourlyDto != null) {
        hourlyDto.time.indices.mapNotNull { idx ->
          val timeStr = hourlyDto.time.getOrNull(idx) ?: return@mapNotNull null
          val temp = hourlyDto.temperature2m.getOrNull(idx) ?: return@mapNotNull null
          HourlyPoint(
            timeIso = timeStr,
            hourLabel = timeStr.substringAfter('T', "00:00").take(5),
            temperatureC = temp,
            weatherCode = hourlyDto.weatherCode.getOrNull(idx) ?: 0,
            precipitationProbability = hourlyDto.precipitationProbability.getOrNull(idx) ?: 0,
            uvIndex = hourlyDto.uvIndex.getOrNull(idx) ?: 0.0,
            humidityPercent = hourlyDto.relativeHumidity2m.getOrNull(idx) ?: 0,
            isDay = (hourlyDto.isDay.getOrNull(idx) ?: 1) == 1,
          )
        }
      } else {
        emptyList()
      }

    val startIdx =
      if (currentIsoPrefix != null) {
        allHours.indexOfFirst { it.timeIso >= currentIsoPrefix }.coerceAtLeast(0)
      } else {
        0
      }
    val next24Hours =
      allHours.drop(startIdx).take(24).mapIndexed { index, point ->
        if (index == 0) point.copy(hourLabel = "现在") else point
      }

    val dailyDto = forecast.daily
    val dailyPoints =
      if (dailyDto != null) {
        dailyDto.time.indices.mapNotNull { idx ->
          val dateStr = dailyDto.time.getOrNull(idx) ?: return@mapNotNull null
          val maxT = dailyDto.temperature2mMax.getOrNull(idx) ?: return@mapNotNull null
          val minT = dailyDto.temperature2mMin.getOrNull(idx) ?: return@mapNotNull null
          DailyPoint(
            dateIso = dateStr,
            dayLabel = formatChineseWeekday(dateStr, idx),
            dateLabel = formatShortDate(dateStr),
            weatherCode = dailyDto.weatherCode.getOrNull(idx) ?: 0,
            tempMaxC = maxT,
            tempMinC = minT,
            sunriseIso = dailyDto.sunrise.getOrNull(idx).orEmpty(),
            sunsetIso = dailyDto.sunset.getOrNull(idx).orEmpty(),
            uvIndexMax = dailyDto.uvIndexMax.getOrNull(idx) ?: 0.0,
            precipitationProbabilityMax =
              dailyDto.precipitationProbabilityMax.getOrNull(idx) ?: 0,
          )
        }
      } else {
        emptyList()
      }

    val aqiCurrent = airQuality?.current
    val aqiDomain =
      if (aqiCurrent != null && (aqiCurrent.usAqi != null || aqiCurrent.pm25 != null)) {
        AirQualityData(
          usAqi = aqiCurrent.usAqi ?: aqiCurrent.europeanAqi ?: 0,
          europeanAqi = aqiCurrent.europeanAqi ?: 0,
          pm25 = aqiCurrent.pm25 ?: 0.0,
          pm10 = aqiCurrent.pm10 ?: 0.0,
          no2 = aqiCurrent.nitrogenDioxide ?: 0.0,
          ozone = aqiCurrent.ozone ?: 0.0,
        )
      } else {
        null
      }

    return WeatherBundle(
      cityId = city.id,
      cityName = city.name,
      timezone = forecast.timezone ?: "Asia/Shanghai",
      current = current,
      hourly = next24Hours,
      daily = dailyPoints,
      airQuality = aqiDomain,
      fetchedAtMillis = System.currentTimeMillis(),
    )
  }

  private fun formatChineseWeekday(dateStr: String, index: Int): String {
    if (index == 0) return "今天"
    if (index == 1) return "明天"
    return runCatching {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date: Date = parser.parse(dateStr) ?: return@runCatching dateStr
        val cal = Calendar.getInstance().apply { time = date }
        when (cal.get(Calendar.DAY_OF_WEEK)) {
          Calendar.SUNDAY -> "周日"
          Calendar.MONDAY -> "周一"
          Calendar.TUESDAY -> "周二"
          Calendar.WEDNESDAY -> "周三"
          Calendar.THURSDAY -> "周四"
          Calendar.FRIDAY -> "周五"
          Calendar.SATURDAY -> "周六"
          else -> dateStr
        }
      }
      .getOrDefault(dateStr)
  }

  private fun formatShortDate(dateStr: String): String {
    val parts = dateStr.split("-")
    return if (parts.size == 3) {
      "${parts[1].toIntOrNull() ?: parts[1]}/${parts[2].toIntOrNull() ?: parts[2]}"
    } else {
      dateStr
    }
  }

  private fun SavedCityEntity.toDomain(): SavedCity =
    SavedCity(
      id = id,
      name = name,
      region = region,
      country = country,
      latitude = latitude,
      longitude = longitude,
      isCurrentLocation = isCurrentLocation,
      sortOrder = sortOrder,
    )

  private fun WeatherBundle.toEntity(): WeatherCacheEntity =
    WeatherCacheEntity(
      cityId = cityId,
      cityName = cityName,
      timezone = timezone,
      temperatureC = current.temperatureC,
      apparentTemperatureC = current.apparentTemperatureC,
      humidityPercent = current.humidityPercent,
      isDay = current.isDay,
      precipitationMm = current.precipitationMm,
      weatherCode = current.weatherCode,
      cloudCoverPercent = current.cloudCoverPercent,
      pressureHpa = current.pressureHpa,
      windSpeedKmh = current.windSpeedKmh,
      windDirectionDeg = current.windDirectionDeg,
      hourlyJson =
        hourlyAdapter.toJson(
          CachedHourlyList(
            hourly.map {
              CachedHourlyItem(
                timeIso = it.timeIso,
                hourLabel = it.hourLabel,
                temperatureC = it.temperatureC,
                weatherCode = it.weatherCode,
                precipitationProbability = it.precipitationProbability,
                uvIndex = it.uvIndex,
                humidityPercent = it.humidityPercent,
                isDay = it.isDay,
              )
            }
          )
        ),
      dailyJson =
        dailyAdapter.toJson(
          CachedDailyList(
            daily.map {
              CachedDailyItem(
                dateIso = it.dateIso,
                dayLabel = it.dayLabel,
                dateLabel = it.dateLabel,
                weatherCode = it.weatherCode,
                tempMaxC = it.tempMaxC,
                tempMinC = it.tempMinC,
                sunriseIso = it.sunriseIso,
                sunsetIso = it.sunsetIso,
                uvIndexMax = it.uvIndexMax,
                precipitationProbabilityMax = it.precipitationProbabilityMax,
              )
            }
          )
        ),
      airQualityJson =
        airQuality?.let {
          aqiAdapter.toJson(
            CachedAirQuality(
              usAqi = it.usAqi,
              europeanAqi = it.europeanAqi,
              pm25 = it.pm25,
              pm10 = it.pm10,
              no2 = it.no2,
              ozone = it.ozone,
            )
          )
        },
      fetchedAtMillis = fetchedAtMillis,
    )

  private fun WeatherCacheEntity.toDomain(cityNameOverride: String): WeatherBundle {
    val hourlyItems =
      runCatching { hourlyAdapter.fromJson(hourlyJson)?.items.orEmpty() }
        .getOrDefault(emptyList())
        .map {
          HourlyPoint(
            timeIso = it.timeIso,
            hourLabel = it.hourLabel,
            temperatureC = it.temperatureC,
            weatherCode = it.weatherCode,
            precipitationProbability = it.precipitationProbability,
            uvIndex = it.uvIndex,
            humidityPercent = it.humidityPercent,
            isDay = it.isDay,
          )
        }
    val dailyItems =
      runCatching { dailyAdapter.fromJson(dailyJson)?.items.orEmpty() }
        .getOrDefault(emptyList())
        .map {
          DailyPoint(
            dateIso = it.dateIso,
            dayLabel = it.dayLabel,
            dateLabel = it.dateLabel,
            weatherCode = it.weatherCode,
            tempMaxC = it.tempMaxC,
            tempMinC = it.tempMinC,
            sunriseIso = it.sunriseIso,
            sunsetIso = it.sunsetIso,
            uvIndexMax = it.uvIndexMax,
            precipitationProbabilityMax = it.precipitationProbabilityMax,
          )
        }
    val aqi =
      airQualityJson?.let { json ->
        runCatching { aqiAdapter.fromJson(json) }.getOrNull()?.let {
          AirQualityData(
            usAqi = it.usAqi,
            europeanAqi = it.europeanAqi,
            pm25 = it.pm25,
            pm10 = it.pm10,
            no2 = it.no2,
            ozone = it.ozone,
          )
        }
      }

    return WeatherBundle(
      cityId = cityId,
      cityName = cityNameOverride,
      timezone = timezone,
      current =
        CurrentWeather(
          temperatureC = temperatureC,
          apparentTemperatureC = apparentTemperatureC,
          humidityPercent = humidityPercent,
          isDay = isDay,
          precipitationMm = precipitationMm,
          weatherCode = weatherCode,
          cloudCoverPercent = cloudCoverPercent,
          pressureHpa = pressureHpa,
          windSpeedKmh = windSpeedKmh,
          windDirectionDeg = windDirectionDeg,
        ),
      hourly = hourlyItems,
      daily = dailyItems,
      airQuality = aqi,
      fetchedAtMillis = fetchedAtMillis,
    )
  }
}
