package com.example

import com.example.data.model.TempUnit
import com.example.data.model.WeatherCondition
import com.example.data.model.WeatherFormatters
import com.example.data.model.WindUnit
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun tempConversion_isAccurate() {
    assertEquals("25°", WeatherFormatters.formatTempNumber(25.0, TempUnit.CELSIUS))
    assertEquals("77°", WeatherFormatters.formatTempNumber(25.0, TempUnit.FAHRENHEIT))
  }

  @Test
  fun wmoCodeMapping_resolvesExpectedCondition() {
    assertEquals(WeatherCondition.CLEAR, WeatherCondition.fromWmoCode(0))
    assertEquals(WeatherCondition.THUNDERSTORM, WeatherCondition.fromWmoCode(95))
    assertEquals(WeatherCondition.SNOW, WeatherCondition.fromWmoCode(73))
  }

  @Test
  fun windAndAqiFormatting_isConsistent() {
    assertEquals("北风", WeatherFormatters.windDirectionZh(358))
    assertEquals("东风", WeatherFormatters.windDirectionZh(90))
    assertEquals("优", WeatherFormatters.aqiRating(32).label)
    assertEquals("10.0 m/s", WeatherFormatters.formatWind(36.0, WindUnit.MS))
  }
}
