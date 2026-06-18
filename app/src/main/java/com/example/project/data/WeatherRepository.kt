package com.example.project.data

class WeatherRepository(private val api: WeatherApi = WeatherApi.create()) {

    suspend fun getCurrentWeather(lat: Double, lon: Double): Result<WeatherResponse> {
        return try {
            Result.success(api.getCurrent(lat, lon, WeatherApi.API_KEY))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getForecast(lat: Double, lon: Double): Result<ForecastResponse> {
        return try {
            Result.success(api.getForecast(lat, lon, WeatherApi.API_KEY))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
