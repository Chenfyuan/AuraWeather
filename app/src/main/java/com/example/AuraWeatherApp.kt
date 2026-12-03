package com.example

import android.app.Application
import com.example.data.local.WeatherDatabase
import com.example.data.location.LocationTracker
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.NetworkModule
import com.example.data.repository.WeatherRepository

class AuraWeatherApp : Application() {
  val database: WeatherDatabase by lazy { WeatherDatabase.getInstance(this) }
  val preferencesRepository: UserPreferencesRepository by lazy {
    UserPreferencesRepository(this)
  }
  val locationTracker: LocationTracker by lazy { LocationTracker(this) }
  val weatherRepository: WeatherRepository by lazy {
    WeatherRepository(
      weatherDao = database.weatherDao(),
      forecastApi = NetworkModule.forecastApi,
      airQualityApi = NetworkModule.airQualityApi,
      geocodingApi = NetworkModule.geocodingApi,
    )
  }
}
