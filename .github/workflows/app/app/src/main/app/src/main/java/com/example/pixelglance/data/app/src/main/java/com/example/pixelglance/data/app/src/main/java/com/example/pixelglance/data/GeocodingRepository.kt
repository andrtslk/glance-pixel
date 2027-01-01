package com.example.pixelglance.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class CityOption(
    val name: String,
    val region: String,
    val lat: Double,
    val lon: Double
) {
    val displayName: String
        get() = if (region.isNotBlank()) "$name, $region" else name
}

object GeocodingRepository {
    suspend fun searchCity(query: String): List<CityOption> = withContext(Dispatchers.IO) {
        if (query.trim().length < 2) return@withContext emptyList()
        try {
            val encoded = URLEncoder.encode(query.trim(), "UTF-8")
            val url = URL(
                "https://geocoding-api.open-meteo.com/v1/search" +
                    "?name=$encoded&count=5&language=ru&format=json"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 7000
                readTimeout = 7000
            }
            if (conn.responseCode != 200) return@withContext emptyList()

            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val results = json.optJSONArray("results") ?: return@withContext emptyList()

            buildList {
                for (i in 0 until results.length()) {
                    val item = results.getJSONObject(i)
                    val name = item.getString("name")
                    val admin1 = item.optString("admin1", "")
                    val country = item.optString("country", "")
                    val region = listOf(admin1, country).filter { it.isNotBlank() }.joinToString(", ")
                    add(
                        CityOption(
                            name = name,
                            region = region,
                            lat = item.getDouble("latitude"),
                            lon = item.getDouble("longitude")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
