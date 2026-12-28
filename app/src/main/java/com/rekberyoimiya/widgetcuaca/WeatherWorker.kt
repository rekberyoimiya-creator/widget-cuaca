package com.rekberyoimiya.widgetcuaca

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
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
        val ids = GlanceAppWidgetManager(context).getGlanceIds(WeatherWidget::class.java)
        ids.forEach { id ->
            updateAppWidgetState(context, id) { state: MutablePreferences ->
                // Berubah setiap kali, sehingga warna ikut waktu walau sedang offline.
                state[Keys.tick] = System.currentTimeMillis()
                state[Keys.message] = message
                if (place != null && weather != null) Keys.save(state, place.name, weather)
            }
            WeatherWidget().update(context, id)
        }
        Result.success()
    }

    companion object {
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
