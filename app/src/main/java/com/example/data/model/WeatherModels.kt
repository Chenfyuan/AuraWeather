package com.example.data.model

import kotlin.math.roundToInt

enum class TempUnit(val symbol: String, val label: String) {
  CELSIUS("°C", "摄氏度 (°C)"),
  FAHRENHEIT("°F", "华氏度 (°F)"),
}

enum class WindUnit(val symbol: String, val label: String) {
  KMH("km/h", "千米/时"),
  MS("m/s", "米/秒"),
  MPH("mph", "英里/时"),
}

enum class ThemeAppearance(val label: String) {
  SYSTEM("跟随系统"),
  LIGHT("浅色"),
  DARK("深色"),
}

data class UserPreferences(
  val tempUnit: TempUnit = TempUnit.CELSIUS,
  val windUnit: WindUnit = WindUnit.KMH,
  val themeAppearance: ThemeAppearance = ThemeAppearance.SYSTEM,
  val dynamicWeatherColor: Boolean = true,
  val selectedCityId: Long = -1L,
)

enum class WeatherMood {
  CLEAR_DAY,
  CLEAR_NIGHT,
  PARTLY_CLOUDY_DAY,
  PARTLY_CLOUDY_NIGHT,
  CLOUDY,
  FOG,
  RAIN,
  SNOW,
  THUNDERSTORM,
}

enum class WeatherCondition(
  val labelZh: String,
  val summaryZh: String,
  val moodDay: WeatherMood,
  val moodNight: WeatherMood,
) {
  CLEAR("晴朗", "天朗气清，阳光柔和", WeatherMood.CLEAR_DAY, WeatherMood.CLEAR_NIGHT),
  MAINLY_CLEAR("大部晴朗", "晴空偶有薄云", WeatherMood.CLEAR_DAY, WeatherMood.CLEAR_NIGHT),
  PARTLY_CLOUDY(
    "多云",
    "云层舒卷，光影交错",
    WeatherMood.PARTLY_CLOUDY_DAY,
    WeatherMood.PARTLY_CLOUDY_NIGHT,
  ),
  OVERCAST("阴天", "云量较厚，光线柔和", WeatherMood.CLOUDY, WeatherMood.CLOUDY),
  FOG("雾霭", "能见度偏低，注意安全", WeatherMood.FOG, WeatherMood.FOG),
  DRIZZLE("毛毛雨", "细雨霏霏，空气湿润", WeatherMood.RAIN, WeatherMood.RAIN),
  RAIN("降雨", "雨滴淅沥，出行备伞", WeatherMood.RAIN, WeatherMood.RAIN),
  HEAVY_RAIN("强降雨", "雨势较大，减少涉水", WeatherMood.RAIN, WeatherMood.RAIN),
  FREEZING_RAIN("冻雨", "路面易结冰，谨慎通行", WeatherMood.SNOW, WeatherMood.SNOW),
  SNOW("降雪", "雪花轻舞，注意防寒", WeatherMood.SNOW, WeatherMood.SNOW),
  SHOWERS("阵雨", "阵性降水，随身带伞", WeatherMood.RAIN, WeatherMood.RAIN),
  THUNDERSTORM("雷阵雨", "伴有雷电，远离空旷处", WeatherMood.THUNDERSTORM, WeatherMood.THUNDERSTORM);

  fun resolveMood(isDay: Boolean): WeatherMood = if (isDay) moodDay else moodNight

  companion object {
    fun fromWmoCode(code: Int): WeatherCondition =
      when (code) {
        0 -> CLEAR
        1 -> MAINLY_CLEAR
        2 -> PARTLY_CLOUDY
        3 -> OVERCAST
        45,
        48 -> FOG
        51,
        53,
        55 -> DRIZZLE
        56,
        57,
        66,
        67 -> FREEZING_RAIN
        61,
        63 -> RAIN
        65 -> HEAVY_RAIN
        71,
        73,
        75,
        77,
        85,
        86 -> SNOW
        80,
        81,
        82 -> SHOWERS
        95,
        96,
        99 -> THUNDERSTORM
        else -> PARTLY_CLOUDY
      }
  }
}

data class CurrentWeather(
  val temperatureC: Double,
  val apparentTemperatureC: Double,
  val humidityPercent: Int,
  val isDay: Boolean,
  val precipitationMm: Double,
  val weatherCode: Int,
  val cloudCoverPercent: Int,
  val pressureHpa: Double,
  val windSpeedKmh: Double,
  val windDirectionDeg: Int,
) {
  val condition: WeatherCondition
    get() = WeatherCondition.fromWmoCode(weatherCode)
}

data class HourlyPoint(
  val timeIso: String,
  val hourLabel: String,
  val temperatureC: Double,
  val weatherCode: Int,
  val precipitationProbability: Int,
  val uvIndex: Double,
  val humidityPercent: Int,
  val isDay: Boolean,
) {
  val condition: WeatherCondition
    get() = WeatherCondition.fromWmoCode(weatherCode)
}

data class DailyPoint(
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
) {
  val condition: WeatherCondition
    get() = WeatherCondition.fromWmoCode(weatherCode)
}

data class AirQualityData(
  val usAqi: Int,
  val europeanAqi: Int,
  val pm25: Double,
  val pm10: Double,
  val no2: Double,
  val ozone: Double,
)

data class WeatherBundle(
  val cityId: Long,
  val cityName: String,
  val timezone: String,
  val current: CurrentWeather,
  val hourly: List<HourlyPoint>,
  val daily: List<DailyPoint>,
  val airQuality: AirQualityData?,
  val fetchedAtMillis: Long,
)

data class SavedCity(
  val id: Long = 0,
  val name: String,
  val region: String,
  val country: String,
  val latitude: Double,
  val longitude: Double,
  val isCurrentLocation: Boolean = false,
  val sortOrder: Int = 0,
)

data class GeocodingResult(
  val id: Long,
  val name: String,
  val admin1: String?,
  val country: String?,
  val latitude: Double,
  val longitude: Double,
)

data class CityWithWeather(
  val city: SavedCity,
  val bundle: WeatherBundle?,
  val isFromCache: Boolean = false,
)

data class AqiRating(val label: String, val advice: String, val tier: Int)

data class UvRating(val label: String, val advice: String)

data class LifestyleTip(val title: String, val value: String, val detail: String)

object WeatherFormatters {
  fun convertTemp(celsius: Double, unit: TempUnit): Double =
    when (unit) {
      TempUnit.CELSIUS -> celsius
      TempUnit.FAHRENHEIT -> celsius * 9.0 / 5.0 + 32.0
    }

  fun formatTempNumber(celsius: Double, unit: TempUnit): String =
    "${convertTemp(celsius, unit).roundToInt()}°"

  fun formatTempWithUnit(celsius: Double, unit: TempUnit): String =
    "${convertTemp(celsius, unit).roundToInt()}${unit.symbol}"

  fun formatWind(kmh: Double, unit: WindUnit): String =
    when (unit) {
      WindUnit.KMH -> "${kmh.roundToInt()} km/h"
      WindUnit.MS -> String.format("%.1f m/s", kmh / 3.6)
      WindUnit.MPH -> "${(kmh * 0.621371).roundToInt()} mph"
    }

  fun windDirectionZh(deg: Int): String {
    val normalized = ((deg % 360) + 360) % 360
    val directions = listOf("北风", "东北风", "东风", "东南风", "南风", "西南风", "西风", "西北风")
    val index = ((normalized + 22.5) / 45.0).toInt() % 8
    return directions[index]
  }

  fun windScaleZh(kmh: Double): String =
    when {
      kmh < 1 -> "0 级"
      kmh <= 5 -> "1 级"
      kmh <= 11 -> "2 级"
      kmh <= 19 -> "3 级"
      kmh <= 28 -> "4 级"
      kmh <= 38 -> "5 级"
      kmh <= 49 -> "6 级"
      kmh <= 61 -> "7 级"
      else -> "8 级+"
    }

  fun aqiRating(usAqi: Int): AqiRating =
    when {
      usAqi <= 50 -> AqiRating("优", "空气清新怡人，非常适合户外活动与开窗通风。", 0)
      usAqi <= 100 -> AqiRating("良", "空气质量尚可，敏感人群可适当减少剧烈户外运动。", 1)
      usAqi <= 150 -> AqiRating("轻度污染", "建议敏感人群佩戴口罩，缩短户外停留时间。", 2)
      usAqi <= 200 -> AqiRating("中度污染", "外出建议佩戴防护口罩，尽量减少户外锻炼。", 3)
      else -> AqiRating("重度污染", "空气污染较重，建议关闭门窗并减少不必要的外出。", 4)
    }

  fun uvRating(uv: Double): UvRating =
    when {
      uv < 3.0 -> UvRating("弱", "无需特殊防晒，舒适出行")
      uv < 6.0 -> UvRating("中等", "建议涂抹 SPF30+ 防晒霜并佩戴墨镜")
      uv < 8.0 -> UvRating("强", "正午尽量避开阳光直射，注意防晒")
      uv < 11.0 -> UvRating("很强", "务必做好防晒伞、防晒霜与遮阳防护")
      else -> UvRating("极强", "避免强光暴晒，做好全面物理防晒")
    }

  fun buildLifestyleTips(bundle: WeatherBundle, tempUnit: TempUnit): List<LifestyleTip> {
    val current = bundle.current
    val today = bundle.daily.firstOrNull()
    val tempC = current.temperatureC
    val apparent = current.apparentTemperatureC
    val uv = today?.uvIndexMax ?: bundle.hourly.firstOrNull()?.uvIndex ?: 0.0
    val rainProb = today?.precipitationProbabilityMax ?: 0

    val dressing =
      when {
        apparent >= 28 -> LifestyleTip("穿衣建议", "轻薄透气", "体感较热（${formatTempWithUnit(apparent, tempUnit)}），建议短袖、亚麻等清凉透气衣物。")
        apparent >= 21 -> LifestyleTip("穿衣建议", "舒适单衣", "气温适宜，长袖 T 恤或薄衬衫即可，早晚可备轻薄开衫。")
        apparent >= 13 -> LifestyleTip("穿衣建议", "薄外套", "微凉舒适，推荐卫衣、风衣或针织开衫叠穿。")
        apparent >= 5 -> LifestyleTip("穿衣建议", "保暖外套", "天气转凉，建议穿着夹克、毛呢大衣并注意颈部保暖。")
        else -> LifestyleTip("穿衣建议", "防寒羽绒", "气温寒冷，请穿戴羽绒服、保暖内衣及防风围巾。")
      }

    val umbrella =
      when {
        current.precipitationMm > 0.2 || rainProb >= 60 ->
          LifestyleTip("雨具出行", "建议带伞", "今日降水概率达 $rainProb%，外出请随身携带折叠伞。")
        rainProb >= 30 ->
          LifestyleTip("雨具出行", "备伞更稳", "局地有 $rainProb% 降水可能，背包可常备晴雨伞。")
        else ->
          LifestyleTip("雨具出行", "无需带伞", "近期降水概率低，路面干爽适合步行与骑行。")
      }

    val sport =
      when {
        (bundle.airQuality?.usAqi ?: 0) > 150 ->
          LifestyleTip("运动指数", "室内为主", "当前空气质量欠佳，推荐改为室内瑜伽或健身房锻炼。")
        current.precipitationMm > 0.5 ->
          LifestyleTip("运动指数", "暂缓户外", "正在降雨且路面湿滑，建议选择室内拉伸或有氧运动。")
        tempC in 12.0..27.0 ->
          LifestyleTip("运动指数", "适宜户外", "温度与风力舒适，非常适合慢跑、散步或骑行。")
        else ->
          LifestyleTip("运动指数", "适度锻炼", "户外温差或风力稍大，运动前请充分热身并补充水分。")
      }

    val uvInfo = uvRating(uv)
    val sunscreen = LifestyleTip("防晒指数", "${uvInfo.label} (UV ${uv.toInt()})", uvInfo.advice)

    return listOf(dressing, umbrella, sport, sunscreen)
  }
}
