package com.example.pixelglance.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

data class WeatherResult(val temp: Int, val wmoCode: Int)

object WeatherRepository {
    suspend fun fetch(lat: Double, lon: Double, unit: String): WeatherResult? =
        withContext(Dispatchers.IO) {
            try {
                val tempUnitParam = if (unit == "F") "fahrenheit" else "celsius"
                val url = URL(
                    "https://api.open-meteo.com/v1/forecast" +
                        "?latitude=$lat&longitude=$lon" +
                        "&current=temperature_2m,weather_code" +
                        "&temperature_unit=$tempUnitParam"
                )
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                if (conn.responseCode != 200) return@withContext null

                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val current = JSONObject(body).getJSONObject("current")
                WeatherResult(
                    temp = current.getDouble("temperature_2m").roundToInt(),
                    wmoCode = current.getInt("weather_code")
                )
            } catch (_: Exception) {
                null
            }
        }
}
