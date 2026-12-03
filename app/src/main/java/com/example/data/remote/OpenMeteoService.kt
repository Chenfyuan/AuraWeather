package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class ForecastResponseDto(
  val latitude: Double,
  val longitude: Double,
  val timezone: String? = null,
  val current: CurrentWeatherDto? = null,
  val hourly: HourlyWeatherDto? = null,
  val daily: DailyWeatherDto? = null,
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
  val time: String? = null,
  @param:Json(name = "temperature_2m") val temperature2m: Double = 0.0,
  @param:Json(name = "relative_humidity_2m") val relativeHumidity2m: Int = 0,
  @param:Json(name = "apparent_temperature") val apparentTemperature: Double = 0.0,
  @param:Json(name = "is_day") val isDay: Int = 1,
  val precipitation: Double = 0.0,
  @param:Json(name = "weather_code") val weatherCode: Int = 0,
  @param:Json(name = "cloud_cover") val cloudCover: Int = 0,
  @param:Json(name = "pressure_msl") val pressureMsl: Double = 1013.0,
  @param:Json(name = "wind_speed_10m") val windSpeed10m: Double = 0.0,
  @param:Json(name = "wind_direction_10m") val windDirection10m: Int = 0,
)

@JsonClass(generateAdapter = true)
data class HourlyWeatherDto(
  val time: List<String> = emptyList(),
  @param:Json(name = "temperature_2m") val temperature2m: List<Double?> = emptyList(),
  @param:Json(name = "weather_code") val weatherCode: List<Int?> = emptyList(),
  @param:Json(name = "precipitation_probability")
  val precipitationProbability: List<Int?> = emptyList(),
  @param:Json(name = "uv_index") val uvIndex: List<Double?> = emptyList(),
  @param:Json(name = "relative_humidity_2m") val relativeHumidity2m: List<Int?> = emptyList(),
  @param:Json(name = "is_day") val isDay: List<Int?> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class DailyWeatherDto(
  val time: List<String> = emptyList(),
  @param:Json(name = "weather_code") val weatherCode: List<Int?> = emptyList(),
  @param:Json(name = "temperature_2m_max") val temperature2mMax: List<Double?> = emptyList(),
  @param:Json(name = "temperature_2m_min") val temperature2mMin: List<Double?> = emptyList(),
  val sunrise: List<String?> = emptyList(),
  val sunset: List<String?> = emptyList(),
  @param:Json(name = "uv_index_max") val uvIndexMax: List<Double?> = emptyList(),
  @param:Json(name = "precipitation_probability_max")
  val precipitationProbabilityMax: List<Int?> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class AirQualityResponseDto(
  val current: CurrentAirQualityDto? = null,
)

@JsonClass(generateAdapter = true)
data class CurrentAirQualityDto(
  @param:Json(name = "us_aqi") val usAqi: Int? = null,
  @param:Json(name = "european_aqi") val europeanAqi: Int? = null,
  val pm10: Double? = null,
  @param:Json(name = "pm2_5") val pm25: Double? = null,
  @param:Json(name = "nitrogen_dioxide") val nitrogenDioxide: Double? = null,
  val ozone: Double? = null,
)

@JsonClass(generateAdapter = true)
data class GeocodingResponseDto(
  val results: List<GeocodingItemDto>? = null,
)

@JsonClass(generateAdapter = true)
data class GeocodingItemDto(
  val id: Long,
  val name: String,
  val latitude: Double,
  val longitude: Double,
  val country: String? = null,
  val admin1: String? = null,
)

interface ForecastApiService {
  @GET("v1/forecast")
  suspend fun getForecast(
    @Query("latitude") latitude: Double,
    @Query("longitude") longitude: Double,
    @Query("current")
    current: String =
      "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code,cloud_cover,pressure_msl,wind_speed_10m,wind_direction_10m",
    @Query("hourly")
    hourly: String =
      "temperature_2m,weather_code,precipitation_probability,uv_index,relative_humidity_2m,is_day",
    @Query("daily")
    daily: String =
      "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,uv_index_max,precipitation_probability_max",
    @Query("timezone") timezone: String = "auto",
    @Query("forecast_days") forecastDays: Int = 10,
  ): ForecastResponseDto
}

interface AirQualityApiService {
  @GET("v1/air-quality")
  suspend fun getAirQuality(
    @Query("latitude") latitude: Double,
    @Query("longitude") longitude: Double,
    @Query("current") current: String = "us_aqi,european_aqi,pm10,pm2_5,nitrogen_dioxide,ozone",
    @Query("timezone") timezone: String = "auto",
  ): AirQualityResponseDto
}

interface GeocodingApiService {
  @GET("v1/search")
  suspend fun searchLocations(
    @Query("name") name: String,
    @Query("count") count: Int = 12,
    @Query("language") language: String = "zh",
    @Query("format") format: String = "json",
  ): GeocodingResponseDto
}

object NetworkModule {
  private val okHttpClient: OkHttpClient by lazy {
    val logging =
      HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
    OkHttpClient.Builder()
      .connectTimeout(12, TimeUnit.SECONDS)
      .readTimeout(15, TimeUnit.SECONDS)
      .addInterceptor(logging)
      .build()
  }

  private val moshiFactory: MoshiConverterFactory by lazy { MoshiConverterFactory.create() }

  val forecastApi: ForecastApiService by lazy {
    Retrofit.Builder()
      .baseUrl("https://api.open-meteo.com/")
      .client(okHttpClient)
      .addConverterFactory(moshiFactory)
      .build()
      .create(ForecastApiService::class.java)
  }

  val airQualityApi: AirQualityApiService by lazy {
    Retrofit.Builder()
      .baseUrl("https://air-quality-api.open-meteo.com/")
      .client(okHttpClient)
      .addConverterFactory(moshiFactory)
      .build()
      .create(AirQualityApiService::class.java)
  }

  val geocodingApi: GeocodingApiService by lazy {
    Retrofit.Builder()
      .baseUrl("https://geocoding-api.open-meteo.com/")
      .client(okHttpClient)
      .addConverterFactory(moshiFactory)
      .build()
      .create(GeocodingApiService::class.java)
  }
}
