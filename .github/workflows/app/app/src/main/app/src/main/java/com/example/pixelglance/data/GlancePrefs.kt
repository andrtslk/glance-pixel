package com.example.pixelglance.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore(name = "pixel_glance_prefs")

data class GlanceState(
    val showWeather: Boolean = true,
    val useDarkText: Boolean = false,
    val tempUnit: String = "C",
    val lastTemp: Int? = null,
    val lastWeatherCode: Int = 0,
    val lat: Double = 44.9521,
    val lon: Double = 34.1024,
    val cityName: String = "Симферополь"
)

object GlancePrefs {
    private val SHOW_WEATHER = booleanPreferencesKey("show_weather")
    private val USE_DARK_TEXT = booleanPreferencesKey("use_dark_text")
    private val TEMP_UNIT = stringPreferencesKey("temp_unit")
    private val LAST_TEMP = intPreferencesKey("last_temp")
    private val LAST_CODE = intPreferencesKey("last_code")
    private val LAT = doublePreferencesKey("lat")
    private val LON = doublePreferencesKey("lon")
    private val CITY_NAME = stringPreferencesKey("city_name")

    suspend fun get(context: Context): GlanceState {
        val prefs = context.dataStore.data.first()
        return GlanceState(
            showWeather = prefs[SHOW_WEATHER] ?: true,
            useDarkText = prefs[USE_DARK_TEXT] ?: false,
            tempUnit = prefs[TEMP_UNIT] ?: "C",
            lastTemp = prefs[LAST_TEMP],
            lastWeatherCode = prefs[LAST_CODE] ?: 0,
            lat = prefs[LAT] ?: 44.9521,
            lon = prefs[LON] ?: 34.1024,
            cityName = prefs[CITY_NAME] ?: "Симферополь"
        )
    }

    suspend fun updateWeather(context: Context, temp: Int, code: Int) {
        context.dataStore.edit {
            it[LAST_TEMP] = temp
            it[LAST_CODE] = code
        }
    }

    suspend fun updateSettings(
        context: Context,
        showWeather: Boolean,
        useDarkText: Boolean,
        tempUnit: String,
        lat: Double,
        lon: Double,
        cityName: String
    ) {
        context.dataStore.edit {
            it[SHOW_WEATHER] = showWeather
            it[USE_DARK_TEXT] = useDarkText
            it[TEMP_UNIT] = tempUnit
            it[LAT] = lat
            it[LON] = lon
            it[CITY_NAME] = cityName
        }
    }
}
