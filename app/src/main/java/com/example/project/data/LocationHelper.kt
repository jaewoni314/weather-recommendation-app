package com.example.project.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val addressName: String
)

object LocationHelper {

    fun hasLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): LocationData? {
        if (!hasLocationPermission(context)) return null

        val client = LocationServices.getFusedLocationProviderClient(context)
        return suspendCancellableCoroutine { cont ->
            client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { location ->
                    if (location != null) {
                        val address = getAddressFromCoordinates(
                            context, location.latitude, location.longitude
                        )
                        cont.resume(
                            LocationData(location.latitude, location.longitude, address)
                        )
                    } else {
                        cont.resume(null)
                    }
                }
                .addOnFailureListener { cont.resume(null) }
        }
    }

    suspend fun searchLocations(context: Context, query: String): List<LocationData> {
        if (query.isBlank()) return emptyList()

        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.KOREAN)
                @Suppress("DEPRECATION")
                val results = geocoder.getFromLocationName(query, 10) ?: emptyList()

                results.mapNotNull { address ->
                    val displayName = formatSearchResult(address)
                    if (displayName.isNotBlank() && address.latitude != 0.0) {
                        LocationData(
                            latitude = address.latitude,
                            longitude = address.longitude,
                            addressName = displayName
                        )
                    } else null
                }.distinctBy { it.addressName }
            } catch (e: Exception) {
                Log.e("LocationHelper", "Search error", e)
                emptyList()
            }
        }
    }

    private fun formatSearchResult(addr: Address): String {
        val sido = addr.adminArea ?: ""
        val gugun = listOfNotNull(
            addr.subAdminArea,
            addr.subLocality,
            addr.locality
        ).firstOrNull { it.endsWith("구") || it.endsWith("군") || it.endsWith("시") } ?: ""

        val fallback = if (gugun.isEmpty()) {
            val line = addr.getAddressLine(0) ?: ""
            Regex("([가-힣]{2,4}(?:구|군|시))").find(line)?.value ?: ""
        } else ""

        val finalGugun = gugun.ifEmpty { fallback }

        return when {
            sido.isNotEmpty() && finalGugun.isNotEmpty() && finalGugun != sido -> "$sido $finalGugun"
            sido.isNotEmpty() -> sido
            finalGugun.isNotEmpty() -> finalGugun
            else -> addr.getAddressLine(0) ?: ""
        }
    }

    private fun getAddressFromCoordinates(
        context: Context,
        lat: Double,
        lon: Double
    ): String {
        return try {
            val geocoder = Geocoder(context, Locale.KOREAN)
            @Suppress("DEPRECATION")
            val list = geocoder.getFromLocation(lat, lon, 5)

            if (!list.isNullOrEmpty()) {
                val sido = list.firstNotNullOfOrNull { it.adminArea } ?: ""
                var gugun = list.firstNotNullOfOrNull { addr ->
                    pickGuGun(addr)
                } ?: ""

                if (gugun.isEmpty()) {
                    gugun = estimateDistrictByCoordinates(lat, lon)
                }

                when {
                    sido.isNotEmpty() && gugun.isNotEmpty() -> "$sido $gugun"
                    sido.isNotEmpty() -> sido
                    gugun.isNotEmpty() -> gugun
                    else -> "알 수 없음"
                }
            } else "알 수 없음"
        } catch (e: Exception) {
            "알 수 없음"
        }
    }

    private fun pickGuGun(addr: Address): String? {
        val addressLine = addr.getAddressLine(0) ?: ""
        val regex = Regex("([가-힣]{1,5}(?:구|군))")
        regex.find(addressLine)?.value?.let { return it }

        val candidates = listOfNotNull(
            addr.subAdminArea,
            addr.subLocality,
            addr.locality
        )
        return candidates.firstOrNull { value ->
            (value.endsWith("구") || value.endsWith("군")) &&
                    value != addr.adminArea
        }
    }

    private fun estimateDistrictByCoordinates(lat: Double, lon: Double): String {
        val seoulDistricts = listOf(
            Triple("종로구", 37.5735, 126.9788),
            Triple("중구", 37.5641, 126.9979),
            Triple("용산구", 37.5326, 126.9905),
            Triple("성동구", 37.5634, 127.0371),
            Triple("광진구", 37.5384, 127.0822),
            Triple("동대문구", 37.5744, 127.0395),
            Triple("중랑구", 37.6063, 127.0925),
            Triple("성북구", 37.5894, 127.0167),
            Triple("강북구", 37.6396, 127.0257),
            Triple("도봉구", 37.6688, 127.0471),
            Triple("노원구", 37.6542, 127.0568),
            Triple("은평구", 37.6027, 126.9291),
            Triple("서대문구", 37.5791, 126.9368),
            Triple("마포구", 37.5663, 126.9019),
            Triple("양천구", 37.5170, 126.8666),
            Triple("강서구", 37.5509, 126.8495),
            Triple("구로구", 37.4954, 126.8874),
            Triple("금천구", 37.4569, 126.8954),
            Triple("영등포구", 37.5264, 126.8962),
            Triple("동작구", 37.5124, 126.9393),
            Triple("관악구", 37.4784, 126.9516),
            Triple("서초구", 37.4836, 127.0327),
            Triple("강남구", 37.5172, 127.0473),
            Triple("송파구", 37.5145, 127.1059),
            Triple("강동구", 37.5301, 127.1238)
        )

        if (lat in 37.42..37.70 && lon in 126.76..127.18) {
            val nearest = seoulDistricts.minByOrNull { (_, dLat, dLon) ->
                val dy = lat - dLat
                val dx = lon - dLon
                dy * dy + dx * dx
            }
            return nearest?.first ?: ""
        }

        return ""
    }

    // ===== 즐겨찾기 저장/불러오기 =====

    private const val PREFS_NAME = "favorite_locations"
    private const val KEY_FAVORITES = "favorites"

    private fun getPrefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun addFavorite(context: Context, location: LocationData) {
        val prefs = getPrefs(context)
        val current = getFavorites(context).toMutableList()

        if (current.any { it.addressName == location.addressName }) return

        current.add(0, location)
        val limited = current.take(10)

        val serialized = limited.joinToString("§") {
            "${it.addressName}|${it.latitude}|${it.longitude}"
        }
        prefs.edit().putString(KEY_FAVORITES, serialized).apply()
    }

    fun removeFavorite(context: Context, addressName: String) {
        val prefs = getPrefs(context)
        val current = getFavorites(context).filter { it.addressName != addressName }
        val serialized = current.joinToString("§") {
            "${it.addressName}|${it.latitude}|${it.longitude}"
        }
        prefs.edit().putString(KEY_FAVORITES, serialized).apply()
    }

    fun getFavorites(context: Context): List<LocationData> {
        val prefs = getPrefs(context)
        val raw = prefs.getString(KEY_FAVORITES, "") ?: ""
        if (raw.isBlank()) return emptyList()

        return raw.split("§").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size == 3) {
                try {
                    LocationData(
                        latitude = parts[1].toDouble(),
                        longitude = parts[2].toDouble(),
                        addressName = parts[0]
                    )
                } catch (e: Exception) {
                    null
                }
            } else null
        }
    }

    fun isFavorite(context: Context, addressName: String): Boolean {
        return getFavorites(context).any { it.addressName == addressName }
    }

    // ===== ✅ 새 기능: 위치 캐시 (위젯용) =====

    private const val PREFS_LOCATION = "cached_location"
    private const val KEY_LAT = "last_lat"
    private const val KEY_LON = "last_lon"
    private const val KEY_NAME = "last_name"

    /**
     * 마지막 위치 캐시 저장 (위젯이 사용)
     */
    fun saveCachedLocation(context: Context, location: LocationData) {
        val prefs = context.getSharedPreferences(PREFS_LOCATION, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_LAT, location.latitude.toString())
            .putString(KEY_LON, location.longitude.toString())
            .putString(KEY_NAME, location.addressName)
            .apply()
        Log.d("LocationHelper", "💾 위치 캐시 저장: ${location.addressName}")
    }

    /**
     * 마지막 위치 캐시 불러오기 (위젯에서 사용)
     */
    fun getCachedLocation(context: Context): LocationData? {
        val prefs = context.getSharedPreferences(PREFS_LOCATION, Context.MODE_PRIVATE)
        val lat = prefs.getString(KEY_LAT, null)?.toDoubleOrNull() ?: return null
        val lon = prefs.getString(KEY_LON, null)?.toDoubleOrNull() ?: return null
        val name = prefs.getString(KEY_NAME, null) ?: return null
        Log.d("LocationHelper", "📂 위치 캐시 불러옴: $name")
        return LocationData(lat, lon, name)
    }
}
