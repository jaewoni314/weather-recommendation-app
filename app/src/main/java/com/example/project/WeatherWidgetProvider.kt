package com.example.project

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.util.Log
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.example.project.data.LocationData
import com.example.project.data.LocationHelper
import com.example.project.data.WeatherRepository
import com.example.project.util.CodiRecommender
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

class WeatherWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        Log.d("WeatherWidget", "🟢 onUpdate 호출됨, IDs=${appWidgetIds.toList()}")
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    // ✅ 위젯 크기 변경 시 호출됨
    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        Log.d("WeatherWidget", "🔄 옵션 변경됨 (크기 변경)")
        updateWidget(context, appWidgetManager, appWidgetId)
    }

    /**
     * 위젯 크기에 따라 적절한 레이아웃 ID 반환
     */
    private fun getLayoutId(
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ): Int {
        val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
        val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
        val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)

        Log.d("WeatherWidget", "📐 위젯 크기: ${minWidth}x${minHeight}")

        // 가로가 세로보다 충분히 크면 가로형(3x2) 레이아웃 사용
        // 대략 한 셀당 70dp 기준
        return if (minWidth >= 220 && minHeight < 220) {
            Log.d("WeatherWidget", "📐 → 3x2 가로형 레이아웃")
            R.layout.widget_weather_3x2
        } else {
            Log.d("WeatherWidget", "📐 → 2x2 기본 레이아웃")
            R.layout.widget_weather
        }
    }

    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val layoutId = getLayoutId(appWidgetManager, appWidgetId)
        val views = RemoteViews(context.packageName, layoutId)
        setupClickIntent(context, views)

        views.setTextViewText(R.id.widget_location, "📍 업데이트 중...")
        views.setTextViewText(R.id.widget_emoji, "🌤️")
        views.setTextViewText(R.id.widget_temp, "--°")
        views.setTextViewText(R.id.widget_desc, "로딩 중")
        views.setTextViewText(R.id.widget_temp_range, "")
        views.setTextViewText(R.id.widget_codi_subtitle, "날씨 정보 가져오는 중")
        views.setTextViewText(R.id.widget_codi, "💡 잠시만 기다려주세요")
        appWidgetManager.updateAppWidget(appWidgetId, views)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                fetchAndUpdate(context, appWidgetManager, appWidgetId, layoutId)
            } catch (e: Exception) {
                Log.e("WeatherWidget", "❌ 예외 발생", e)
                showError(context, appWidgetManager, appWidgetId, layoutId, "오류")
            }
        }
    }

    private fun setupClickIntent(context: Context, views: RemoteViews) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        views.setOnClickPendingIntent(R.id.widget_location, pendingIntent)
        views.setOnClickPendingIntent(R.id.widget_emoji, pendingIntent)
        views.setOnClickPendingIntent(R.id.widget_temp, pendingIntent)
        views.setOnClickPendingIntent(R.id.widget_desc, pendingIntent)
        views.setOnClickPendingIntent(R.id.widget_temp_range, pendingIntent)
        views.setOnClickPendingIntent(R.id.widget_codi, pendingIntent)
        views.setOnClickPendingIntent(R.id.widget_codi_subtitle, pendingIntent)
    }

    @SuppressLint("MissingPermission")
    private suspend fun getWidgetLocation(context: Context): LocationData? {
        val cached = LocationHelper.getCachedLocation(context)
        if (cached != null) {
            Log.d("WeatherWidget", "✅ 캐시 위치 사용: ${cached.addressName}")
            return cached
        }

        Log.d("WeatherWidget", "⚠️ 캐시 위치 없음, GPS 시도")

        if (!hasLocationPermission(context)) {
            Log.e("WeatherWidget", "❌ 위치 권한 없음")
            return null
        }

        return withTimeoutOrNull(10_000) {
            suspendCancellableCoroutine<LocationData?> { cont ->
                val client = LocationServices.getFusedLocationProviderClient(context)
                client.lastLocation
                    .addOnSuccessListener { location ->
                        if (location != null) {
                            Log.d("WeatherWidget", "✅ GPS 위치 받음")
                            val address = getAddressFromCoordinates(
                                context, location.latitude, location.longitude
                            )
                            if (cont.isActive) {
                                cont.resume(
                                    LocationData(location.latitude, location.longitude, address)
                                )
                            }
                        } else {
                            Log.e("WeatherWidget", "❌ GPS lastLocation 이 null")
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                    .addOnFailureListener { e ->
                        Log.e("WeatherWidget", "❌ GPS 실패", e)
                        if (cont.isActive) cont.resume(null)
                    }
            }
        }
    }

    private fun hasLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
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
                val addressLine = list[0].getAddressLine(0) ?: ""
                val regex = Regex("([가-힣]{2,4}(?:구|군))")
                val gugun = regex.find(addressLine)?.value ?: ""

                when {
                    sido.isNotEmpty() && gugun.isNotEmpty() -> "$sido $gugun"
                    sido.isNotEmpty() -> sido
                    gugun.isNotEmpty() -> gugun
                    else -> "현재 위치"
                }
            } else "현재 위치"
        } catch (e: Exception) {
            "현재 위치"
        }
    }

    private suspend fun fetchAndUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        layoutId: Int
    ) {
        val location = getWidgetLocation(context)
        if (location == null) {
            Log.e("WeatherWidget", "❌ 위치 못 받음 - 앱 실행 필요")
            showError(context, appWidgetManager, appWidgetId, layoutId, "앱 먼저 실행")
            return
        }

        Log.d("WeatherWidget", "✅ 위치 OK: ${location.addressName}")

        val repository = WeatherRepository()
        val current = repository.getCurrentWeather(location.latitude, location.longitude)
        val forecast = repository.getForecast(location.latitude, location.longitude)

        current.fold(
            onSuccess = { weather ->
                Log.d("WeatherWidget", "✅ 날씨 OK: ${weather.main.temp}°")

                val forecastList = forecast.getOrNull()?.list ?: emptyList()
                val next24h = forecastList.take(8)
                val realMin = next24h.minOfOrNull { it.main.temp_min }?.toInt()
                    ?: weather.main.temp_min.toInt()
                val realMax = next24h.maxOfOrNull { it.main.temp_max }?.toInt()
                    ?: weather.main.temp_max.toInt()

                val rainProb = ((forecastList.firstOrNull()?.pop ?: 0.0) * 100).toInt()
                val temp = weather.main.temp.toInt()
                val iconCode = weather.weather.firstOrNull()?.icon ?: "01d"
                val description = weather.weather.firstOrNull()?.description ?: "-"
                val humidity = weather.main.humidity
                val windSpeed = (weather.wind?.speed ?: 0.0).toInt()

                val codiTip = CodiRecommender.recommend(weather.main.temp, rainProb)
                val subtitle = getOutfitSubtitle(temp)

                val views = RemoteViews(context.packageName, layoutId)
                setupClickIntent(context, views)

                views.setTextViewText(R.id.widget_location, "📍 ${location.addressName}")
                views.setTextViewText(R.id.widget_emoji, weatherEmoji(iconCode))
                views.setTextViewText(R.id.widget_temp, "${temp}°")
                views.setTextViewText(R.id.widget_desc, description)
                views.setTextViewText(R.id.widget_temp_range, "⬆${realMax}° ⬇${realMin}°")
                views.setTextViewText(R.id.widget_codi_subtitle, subtitle)
                views.setTextViewText(R.id.widget_codi, "💡 $codiTip")

                // ✅ 3x2 레이아웃 전용 필드 (있을 때만 설정 → 2x2 일 때는 무시됨)
                if (layoutId == R.layout.widget_weather_3x2) {
                    views.setTextViewText(R.id.widget_humidity, "${humidity}%")
                    views.setTextViewText(R.id.widget_rain, "${rainProb}%")
                    views.setTextViewText(R.id.widget_wind, "${windSpeed}m/s")
                }

                appWidgetManager.updateAppWidget(appWidgetId, views)
            },
            onFailure = { e ->
                Log.e("WeatherWidget", "❌ 날씨 API 실패", e)
                showError(context, appWidgetManager, appWidgetId, layoutId, "API 오류")
            }
        )
    }

    private fun showError(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        layoutId: Int,
        message: String
    ) {
        val views = RemoteViews(context.packageName, layoutId)
        setupClickIntent(context, views)

        views.setTextViewText(R.id.widget_location, "📍 $message")
        views.setTextViewText(R.id.widget_emoji, "⚠️")
        views.setTextViewText(R.id.widget_temp, "--°")
        views.setTextViewText(R.id.widget_desc, "확인 필요")
        views.setTextViewText(R.id.widget_temp_range, "")
        views.setTextViewText(R.id.widget_codi_subtitle, "위젯 새로고침 필요")
        views.setTextViewText(R.id.widget_codi, "💡 앱을 열어주세요")
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun getOutfitSubtitle(temp: Int): String = when {
        temp < 5 -> "추운 날씨, 보온에 신경 쓰세요"
        temp < 12 -> "쌀쌀한 날씨, 따뜻하게 입으세요"
        temp < 17 -> "선선한 날씨에 어울리는 옷차림"
        temp < 23 -> "활동하기 좋은 날씨예요"
        temp < 28 -> "따뜻한 날씨, 가볍게 입으세요"
        else -> "더운 날씨, 시원하게 입으세요"
    }

    private fun weatherEmoji(icon: String): String = when {
        icon.startsWith("01") -> "☀️"
        icon.startsWith("02") -> "⛅"
        icon.startsWith("03") || icon.startsWith("04") -> "☁️"
        icon.startsWith("09") || icon.startsWith("10") -> "🌧️"
        icon.startsWith("11") -> "⛈️"
        icon.startsWith("13") -> "❄️"
        icon.startsWith("50") -> "🌫️"
        else -> "🌡️"
    }
}