package com.example

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.model.ThemeAppearance
import com.example.ui.WeatherViewModel
import com.example.ui.screens.CityManageScreen
import com.example.ui.screens.SettingsSheet
import com.example.ui.screens.WeatherHomeScreen
import com.example.ui.theme.AuraWeatherTheme

const val ROUTE_HOME = "home"
const val ROUTE_CITIES = "cities"

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val app = application as AuraWeatherApp

    setContent {
      val viewModel: WeatherViewModel =
        viewModel(
          factory =
            WeatherViewModel.Factory(
              weatherRepository = app.weatherRepository,
              preferencesRepository = app.preferencesRepository,
              locationTracker = app.locationTracker,
            )
        )
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      var showSettings by rememberSaveable { mutableStateOf(false) }

      val systemDark = isSystemInDarkTheme()
      val isDark =
        when (uiState.preferences.themeAppearance) {
          ThemeAppearance.SYSTEM -> systemDark
          ThemeAppearance.LIGHT -> false
          ThemeAppearance.DARK -> true
        }

      LaunchedEffect(isDark) {
        enableEdgeToEdge(
          statusBarStyle =
            if (isDark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            else SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
          navigationBarStyle =
            if (isDark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
      }

      val permissionLauncher =
        rememberLauncherForActivityResult(
          contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
          val granted =
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
              permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
          viewModel.onLocationPermissionResult(granted)
        }

      val requestOrLocate: () -> Unit = {
        if (app.locationTracker.hasLocationPermission()) {
          viewModel.locateAndRefresh(silent = false)
        } else {
          permissionLauncher.launch(
            arrayOf(
              Manifest.permission.ACCESS_COARSE_LOCATION,
              Manifest.permission.ACCESS_FINE_LOCATION,
            )
          )
        }
      }

      AuraWeatherTheme(
        weatherMood = uiState.activeMood,
        appearance = uiState.preferences.themeAppearance,
        dynamicWeatherColor = uiState.preferences.dynamicWeatherColor,
      ) {
        val navController = rememberNavController()

        NavHost(navController = navController, startDestination = ROUTE_HOME) {
          composable(ROUTE_HOME) {
            WeatherHomeScreen(
              uiState = uiState,
              onSelectCity = viewModel::selectCity,
              onRefresh = viewModel::refreshSelectedOrAll,
              onLocateClick = requestOrLocate,
              onOpenCityManager = { navController.navigate(ROUTE_CITIES) },
              onOpenSettings = { showSettings = true },
              onDismissBanner = viewModel::dismissStatusBanner,
            )
          }

          composable(ROUTE_CITIES) {
            CityManageScreen(
              uiState = uiState,
              onSearchQueryChanged = viewModel::onSearchQueryChanged,
              onSelectCity = { cityId ->
                viewModel.selectCity(cityId)
                navController.popBackStack()
              },
              onAddCity = { result ->
                viewModel.addCityAndSelect(result) {
                  navController.popBackStack()
                }
              },
              onDeleteCity = viewModel::deleteCity,
              onLocateClick = {
                requestOrLocate()
                navController.popBackStack()
              },
              onBack = { navController.popBackStack() },
            )
          }
        }

        if (showSettings) {
          SettingsSheet(
            preferences = uiState.preferences,
            onTempUnitSelected = viewModel::setTempUnit,
            onWindUnitSelected = viewModel::setWindUnit,
            onAppearanceSelected = viewModel::setThemeAppearance,
            onDynamicWeatherColorChanged = viewModel::setDynamicWeatherColor,
            onDismiss = { showSettings = false },
          )
        }
      }
    }
  }
}
