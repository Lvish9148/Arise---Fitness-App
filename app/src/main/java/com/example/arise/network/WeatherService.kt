package com.example.arise.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

data class WeatherData(
    val temperature: Int,
    val weatherCode: Int
)

object WeatherService {

    private val client = OkHttpClient()

    suspend fun getWeather(lat: Double, lon: Double): WeatherData? {
        return withContext(Dispatchers.IO) {
            try {
                val url = "https://api.open-meteo.com/v1/forecast?" +
                        "latitude=$lat&longitude=$lon" +
                        "&current_weather=true" +
                        "&temperature_unit=celsius"

                android.util.Log.d("WEATHER_DEBUG", "Fetching URL: $url")

                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()
                val body = response.body?.string() ?: return@withContext null

                android.util.Log.d("WEATHER_DEBUG", "Response: $body")

                val json = JSONObject(body)
                val current = json.getJSONObject("current_weather")
                val temp = current.getDouble("temperature").toInt()
                val code = current.getInt("weathercode")

                android.util.Log.d("WEATHER_DEBUG", "Temp: $temp, Code: $code")

                WeatherData(temp, code)
            } catch (e: Exception) {
                android.util.Log.e("WEATHER_DEBUG", "Error: ${e.message}")
                null
            }
        }
    }


    fun getWeatherIcon(code: Int): String {
        return when (code) {
            0 -> "☀️"           // Clear sky
            1, 2 -> "🌤️"       // Mainly clear, partly cloudy
            3 -> "☁️"           // Overcast
            45, 48 -> "🌫️"     // Fog
            51, 53, 55 -> "🌦️" // Drizzle
            61, 63, 65 -> "🌧️" // Rain
            71, 73, 75 -> "🌨️" // Snow
            77 -> "❄️"          // Snow grains
            80, 81, 82 -> "🌧️" // Rain showers
            85, 86 -> "🌨️"     // Snow showers
            95 -> "⛈️"         // Thunderstorm
            96, 99 -> "⛈️"     // Thunderstorm with hail
            else -> "🌡️"       // Unknown
        }
    }

    fun getWeatherDescription(code: Int): String {
        return when (code) {
            0 -> "Clear"
            1, 2 -> "Partly Cloudy"
            3 -> "Cloudy"
            45, 48 -> "Foggy"
            51, 53, 55 -> "Drizzle"
            61, 63, 65 -> "Rain"
            71, 73, 75 -> "Snow"
            77 -> "Snow"
            80, 81, 82 -> "Showers"
            85, 86 -> "Snow Showers"
            95 -> "Thunder"
            96, 99 -> "Hailstorm"
            else -> "Unknown"
        }
    }
}