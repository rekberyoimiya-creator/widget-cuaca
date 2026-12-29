package com.rekberyoimiya.widgetcuaca

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.roundToInt

data class Weather(
    val temp: Int,
    val feels: Int,
    val humidity: Int,
    val wind: Int,
    val code: Int,
    val max: Int,
    val min: Int,
    val sunrise: Long,
    val sunset: Long,
)

object OpenMeteo {
    /** Harus dipanggil di luar main thread. */
    fun fetch(lat: Double, lon: Double): Weather {
        val url = String.format(
            Locale.US,
            "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f" +
                "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,precipitation,wind_speed_10m" +
                "&daily=temperature_2m_max,temperature_2m_min,sunrise,sunset" +
                "&timezone=auto&timeformat=unixtime&forecast_days=1",
            lat, lon,
        )
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 15_000
        try {
            check(connection.responseCode == 200) { "HTTP ${connection.responseCode}" }
            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val current = json.getJSONObject("current")
            val daily = json.getJSONObject("daily")
            fun first(name: String) = daily.getJSONArray(name)
            return Weather(
                temp = current.getDouble("temperature_2m").roundToInt(),
                feels = current.getDouble("apparent_temperature").roundToInt(),
                humidity = current.getInt("relative_humidity_2m"),
                wind = current.getDouble("wind_speed_10m").roundToInt(),
                code = rainChecked(current.getInt("weather_code"), current.optDouble("precipitation", Double.NaN)),
                max = first("temperature_2m_max").getDouble(0).roundToInt(),
                min = first("temperature_2m_min").getDouble(0).roundToInt(),
                sunrise = first("sunrise").getLong(0),
                sunset = first("sunset").getLong(0),
            )
        } finally {
            connection.disconnect()
        }
    }
}
