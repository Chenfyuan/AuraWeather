package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_cities")
data class SavedCityEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val region: String,
  val country: String,
  val latitude: Double,
  val longitude: Double,
  val isCurrentLocation: Boolean = false,
  val sortOrder: Int = 0,
)

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
  @PrimaryKey val cityId: Long,
  val cityName: String,
  val timezone: String,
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
  val hourlyJson: String,
  val dailyJson: String,
  val airQualityJson: String?,
  val fetchedAtMillis: Long,
)

@Dao
interface WeatherDao {
  @Query("SELECT * FROM saved_cities ORDER BY isCurrentLocation DESC, sortOrder ASC, id ASC")
  fun observeCities(): Flow<List<SavedCityEntity>>

  @Query("SELECT * FROM saved_cities ORDER BY isCurrentLocation DESC, sortOrder ASC, id ASC")
  suspend fun getCitiesOnce(): List<SavedCityEntity>

  @Query("SELECT COUNT(*) FROM saved_cities")
  suspend fun getCityCount(): Int

  @Query("SELECT * FROM saved_cities WHERE isCurrentLocation = 1 LIMIT 1")
  suspend fun getCurrentLocationCity(): SavedCityEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCity(city: SavedCityEntity): Long

  @Query("DELETE FROM saved_cities WHERE id = :cityId")
  suspend fun deleteCityById(cityId: Long)

  @Query("SELECT * FROM weather_cache")
  fun observeAllCaches(): Flow<List<WeatherCacheEntity>>

  @Query("SELECT * FROM weather_cache WHERE cityId = :cityId LIMIT 1")
  suspend fun getCacheByCityId(cityId: Long): WeatherCacheEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCache(cache: WeatherCacheEntity)

  @Query("DELETE FROM weather_cache WHERE cityId = :cityId")
  suspend fun deleteCacheByCityId(cityId: Long)
}

@Database(
  entities = [SavedCityEntity::class, WeatherCacheEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class WeatherDatabase : RoomDatabase() {
  abstract fun weatherDao(): WeatherDao

  companion object {
    @Volatile private var instance: WeatherDatabase? = null

    fun getInstance(context: Context): WeatherDatabase =
      instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                WeatherDatabase::class.java,
                "aura_weather.db",
              )
              .build()
              .also { instance = it }
        }
  }
}
