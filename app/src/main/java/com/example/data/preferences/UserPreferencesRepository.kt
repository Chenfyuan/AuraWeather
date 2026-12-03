package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.TempUnit
import com.example.data.model.ThemeAppearance
import com.example.data.model.UserPreferences
import com.example.data.model.WindUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "aura_weather_prefs")

class UserPreferencesRepository(private val context: Context) {
  private object Keys {
    val TEMP_UNIT = stringPreferencesKey("temp_unit")
    val WIND_UNIT = stringPreferencesKey("wind_unit")
    val THEME_APPEARANCE = stringPreferencesKey("theme_appearance")
    val DYNAMIC_WEATHER_COLOR = booleanPreferencesKey("dynamic_weather_color")
    val SELECTED_CITY_ID = longPreferencesKey("selected_city_id")
  }

  val preferencesFlow: Flow<UserPreferences> =
    context.dataStore.data.map { prefs ->
      UserPreferences(
        tempUnit =
          prefs[Keys.TEMP_UNIT]?.let { runCatching { TempUnit.valueOf(it) }.getOrNull() }
            ?: TempUnit.CELSIUS,
        windUnit =
          prefs[Keys.WIND_UNIT]?.let { runCatching { WindUnit.valueOf(it) }.getOrNull() }
            ?: WindUnit.KMH,
        themeAppearance =
          prefs[Keys.THEME_APPEARANCE]?.let {
            runCatching { ThemeAppearance.valueOf(it) }.getOrNull()
          } ?: ThemeAppearance.SYSTEM,
        dynamicWeatherColor = prefs[Keys.DYNAMIC_WEATHER_COLOR] ?: true,
        selectedCityId = prefs[Keys.SELECTED_CITY_ID] ?: -1L,
      )
    }

  suspend fun setTempUnit(unit: TempUnit) {
    context.dataStore.edit { it[Keys.TEMP_UNIT] = unit.name }
  }

  suspend fun setWindUnit(unit: WindUnit) {
    context.dataStore.edit { it[Keys.WIND_UNIT] = unit.name }
  }

  suspend fun setThemeAppearance(appearance: ThemeAppearance) {
    context.dataStore.edit { it[Keys.THEME_APPEARANCE] = appearance.name }
  }

  suspend fun setDynamicWeatherColor(enabled: Boolean) {
    context.dataStore.edit { it[Keys.DYNAMIC_WEATHER_COLOR] = enabled }
  }

  suspend fun setSelectedCityId(cityId: Long) {
    context.dataStore.edit { it[Keys.SELECTED_CITY_ID] = cityId }
  }
}
