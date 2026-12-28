package com.rekberyoimiya.widgetcuaca

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject

data class Snapshot(val place: String, val weather: Weather, val updated: Long)

/** Satu cache untuk widget dan aplikasi. */
object Store {
    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences("cache", Context.MODE_PRIVATE)

    fun save(context: Context, place: String?, w: Weather?, message: String) {
        val edit = prefs(context).edit()
            .putString("message", message)
            .putLong("tick", System.currentTimeMillis())
        if (place != null && w != null) {
            val json = JSONObject()
                .put("place", place).put("updated", System.currentTimeMillis())
                .put("temp", w.temp).put("feels", w.feels).put("humidity", w.humidity)
                .put("wind", w.wind).put("code", w.code).put("max", w.max).put("min", w.min)
                .put("sunrise", w.sunrise).put("sunset", w.sunset)
            edit.putString("snapshot", json.toString())
        }
        edit.apply()
    }

    fun message(context: Context): String = prefs(context).getString("message", "").orEmpty()

    fun load(context: Context): Snapshot? = runCatching {
        val j = JSONObject(prefs(context).getString("snapshot", null)!!)
        Snapshot(
            j.getString("place"),
            Weather(
                j.getInt("temp"), j.getInt("feels"), j.getInt("humidity"), j.getInt("wind"),
                j.getInt("code"), j.getInt("max"), j.getInt("min"),
                j.getLong("sunrise"), j.getLong("sunset"),
            ),
            j.getLong("updated"),
        )
    }.getOrNull()
}
