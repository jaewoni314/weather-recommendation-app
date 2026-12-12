package com.example.project

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.project.data.*
import com.example.project.util.CodiRecommender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WeatherUiState(
    val isLoading: Boolean = false,
    val hasWeather: Boolean = false,
    val locationName: String = "위치 정보 없음",
    val currentTemp: Double = 0.0,
    val description: String = "-",
    val humidity: Int = 0,
    val rainProb: Int = 0,
    val tempMin: Double = 0.0,
    val tempMax: Double = 0.0,
    val codiRecommendation: String = "위치 정보 업데이트 버튼을 눌러주세요",
    val hourlyList: List<ForecastItem> = emptyList(),
    val weeklyList: List<ForecastItem> = emptyList(),
    val error: String? = null,
    val iconCode: String = "01d",
    val feelsLike: Double = 0.0,
    val windSpeed: Double = 0.0,
    val isCustomLocation: Boolean = false,
)

class WeatherViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = WeatherRepository()
    private val _state = MutableStateFlow(WeatherUiState())
    val state = _state.asStateFlow()

    fun loadWeather() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val context = getApplication<Application>().applicationContext

            val location = LocationHelper.getCurrentLocation(context)
            if (location == null) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "위치 정보를 가져올 수 없습니다. 권한을 확인하세요."
                )
                return@launch
            }

            LocationHelper.saveCachedLocation(context, location)
            Log.d("WeatherViewModel", "위치 캐시 저장: ${location.addressName}")

            fetchWeatherForLocation(location, isCustom = false)
        }
    }

    fun loadWeatherForLocation(location: LocationData) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            val context = getApplication<Application>().applicationContext
            LocationHelper.saveCachedLocation(context, location)
            
            fetchWeatherForLocation(location, isCustom = true)
        }
    }

    private suspend fun fetchWeatherForLocation(location: LocationData, isCustom: Boolean) {
        val current = repository.getCurrentWeather(location.latitude, location.longitude)
        val forecast = repository.getForecast(location.latitude, location.longitude)

        current.fold(
            onSuccess = { w ->
                val forecastList = forecast.getOrNull()?.list ?: emptyList()

                val hourly = forecastList.take(8)

                val weekly = forecastList
                    .groupBy { it.dt_txt.substring(0, 10) }
                    .map { (_, items) ->
                        val realDayMin = items.minOf { it.main.temp_min }
                        val realDayMax = items.maxOf { it.main.temp_max }
                        val representative = items.find {
                            it.dt_txt.contains("12:00:00")
                        } ?: items.find {
                            it.dt_txt.contains("15:00:00")
                        } ?: items[items.size / 2]

                        representative.copy(
                            main = representative.main.copy(
                                temp_min = realDayMin,
                                temp_max = realDayMax
                            )
                        )
                    }
                    .take(5)

                val rainPercent = ((forecastList.firstOrNull()?.pop ?: 0.0) * 100).toInt()
                val codi = CodiRecommender.recommend(w.main.temp, rainPercent)

                val next24h = forecastList.take(8)
                val realMin = next24h.minOfOrNull { it.main.temp_min } ?: w.main.temp_min
                val realMax = next24h.maxOfOrNull { it.main.temp_max } ?: w.main.temp_max

                _state.value = _state.value.copy(
                    isLoading = false,
                    hasWeather = true,
                    locationName = location.addressName,
                    currentTemp = w.main.temp,
                    description = w.weather.firstOrNull()?.description ?: "-",
                    humidity = w.main.humidity,
                    rainProb = rainPercent,
                    tempMin = realMin,
                    tempMax = realMax,
                    codiRecommendation = codi,
                    hourlyList = hourly,
                    weeklyList = weekly,
                    iconCode = w.weather.firstOrNull()?.icon ?: "01d",
                    feelsLike = w.main.feels_like,
                    windSpeed = w.wind?.speed ?: 0.0,
                    error = null,
                    isCustomLocation = isCustom
                )
            },
            onFailure = { e ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "날씨 정보를 가져오지 못했습니다: ${e.message}"
                )
            }
        )
    }
}
