package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class ResolvedLocation(
  val latitude: Double,
  val longitude: Double,
  val cityName: String,
  val region: String,
  val country: String,
)

class LocationTracker(private val context: Context) {
  private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

  fun hasLocationPermission(): Boolean {
    val fine =
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    val coarse =
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    return fine || coarse
  }

  @SuppressLint("MissingPermission")
  suspend fun getCurrentLocation(): ResolvedLocation? {
    if (!hasLocationPermission()) return null

    val location =
      fetchFreshLocation() ?: fetchLastKnownLocation() ?: return null

    val (city, region, country) = reverseGeocode(location.latitude, location.longitude)
    return ResolvedLocation(
      latitude = location.latitude,
      longitude = location.longitude,
      cityName = city,
      region = region,
      country = country,
    )
  }

  @SuppressLint("MissingPermission")
  private suspend fun fetchFreshLocation(): Location? =
    suspendCancellableCoroutine { continuation ->
      val cancellationSource = CancellationTokenSource()
      continuation.invokeOnCancellation { cancellationSource.cancel() }
      fusedClient
        .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancellationSource.token)
        .addOnSuccessListener { location ->
          if (continuation.isActive) continuation.resume(location)
        }
        .addOnFailureListener {
          if (continuation.isActive) continuation.resume(null)
        }
    }

  @SuppressLint("MissingPermission")
  private suspend fun fetchLastKnownLocation(): Location? =
    suspendCancellableCoroutine { continuation ->
      fusedClient.lastLocation
        .addOnSuccessListener { location ->
          if (continuation.isActive) continuation.resume(location)
        }
        .addOnFailureListener {
          if (continuation.isActive) continuation.resume(null)
        }
    }

  private suspend fun reverseGeocode(lat: Double, lon: Double): Triple<String, String, String> =
    withContext(Dispatchers.IO) {
      if (!Geocoder.isPresent()) {
        return@withContext Triple("当前位置", "", "")
      }
      val geocoder = Geocoder(context, Locale.SIMPLIFIED_CHINESE)
      val addresses: List<Address> =
        try {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
              geocoder.getFromLocation(
                lat,
                lon,
                1,
                object : Geocoder.GeocodeListener {
                  override fun onGeocode(results: MutableList<Address>) {
                    if (cont.isActive) cont.resume(results)
                  }

                  override fun onError(errorMessage: String?) {
                    if (cont.isActive) cont.resume(emptyList())
                  }
                },
              )
            }
          } else {
            @Suppress("DEPRECATION")
            geocoder.getFromLocation(lat, lon, 1).orEmpty()
          }
        } catch (_: Exception) {
          emptyList()
        }

      val first = addresses.firstOrNull()
      if (first == null) {
        Triple("当前位置", "", "")
      } else {
        val city =
          first.locality
            ?: first.subAdminArea
            ?: first.adminArea
            ?: "当前位置"
        val region = first.adminArea ?: ""
        val country = first.countryName ?: ""
        Triple(city, region, country)
      }
    }
}
