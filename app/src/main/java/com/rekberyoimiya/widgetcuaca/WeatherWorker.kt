package com.rekberyoimiya.widgetcuaca

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class WeatherWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val context = applicationContext
        val place = Locator.locate(context, inputData.getBoolean(PRECISE, false))
        val weather = place?.let { runCatching { OpenMeteo.fetch(it.lat, it.lon) }.getOrNull() }
        val message = when {
            place == null -> "Buka aplikasi untuk izinkan lokasi"
            weather == null -> "Gagal memuat, coba lagi"
            else -> ""
        }
        Store.save(context, place?.name, weather, message)
        GlanceAppWidgetManager(context).getGlanceIds(WeatherWidget::class.java).forEach { id ->
            // Mengubah state memaksa widget digambar ulang.
            updateAppWidgetState(context, id) { state: MutablePreferences ->
                state[TICK] = System.currentTimeMillis()
            }
            WeatherWidget().update(context, id)
        }
        Result.success()
    }

    companion object {
        val TICK = longPreferencesKey("tick")
        private const val PRECISE = "precise"
        private const val PERIODIC = "weather-periodic"
        private const val NOW = "weather-now"

        fun schedule(context: Context) {
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC,
                ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<WeatherWorker>(15, TimeUnit.MINUTES).build(),
            )
        }

        fun refreshNow(context: Context) {
            WorkManager.getInstance(context).enqueueUniqueWork(
                NOW,
                ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequestBuilder<WeatherWorker>()
                    .setInputData(workDataOf(PRECISE to true))
                    .build(),
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(PERIODIC)
        }
    }
}
