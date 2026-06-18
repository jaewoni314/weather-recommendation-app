package com.example.project.data

data class WeatherResponse(
    val main: Main,
    val weather: List<Weather>,
    val name: String,
    val wind: Wind?
)

data class Main(
    val temp: Double,
    val humidity: Int,
    val temp_min: Double,
    val temp_max: Double,
    val feels_like: Double
)

data class Weather(
    val main: String,
    val description: String,
    val icon: String
)

data class Wind(val speed: Double)

data class ForecastResponse(val list: List<ForecastItem>)

data class ForecastItem(
    val dt: Long,
    val main: Main,
    val weather: List<Weather>,
    val pop: Double,
    val dt_txt: String
)
