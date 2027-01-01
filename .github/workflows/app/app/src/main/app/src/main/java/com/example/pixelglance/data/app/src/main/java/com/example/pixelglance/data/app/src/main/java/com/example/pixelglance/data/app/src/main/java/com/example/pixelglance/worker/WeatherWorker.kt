package com.example.pixelglance.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.pixelglance.data.GlancePrefs
import com.example.pixelglance.data.WeatherRepository
import com.example.pixelglance.widget.PixelGlanceWidget

class WeatherWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val state = GlancePrefs.get(applicationContext)
        if (!state.showWeather) return Result.success()

        val result = WeatherRepository.fetch(state.lat, state.lon, state.tempUnit)
        if (result != null) {
            GlancePrefs.updateWeather(applicationContext, result.temp, result.wmoCode)
            PixelGlanceWidget.updateAll(applicationContext)
        }
        return Result.success()
    }
}
