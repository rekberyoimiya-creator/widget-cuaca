package com.rekberyoimiya.widgetcuaca

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object Keys {
    val tick = longPreferencesKey("tick")
    val message = stringPreferencesKey("message")
    private val place = stringPreferencesKey("place")
    private val temp = intPreferencesKey("temp")
    private val feels = intPreferencesKey("feels")
    private val humidity = intPreferencesKey("humidity")
    private val wind = intPreferencesKey("wind")
    private val code = intPreferencesKey("code")
    private val max = intPreferencesKey("max")
    private val min = intPreferencesKey("min")
    private val sunrise = longPreferencesKey("sunrise")
    private val sunset = longPreferencesKey("sunset")
    private val updated = longPreferencesKey("updated")

    data class Snapshot(val place: String, val weather: Weather, val updated: Long)

    fun save(state: MutablePreferences, name: String, w: Weather) {
        state[place] = name
        state[temp] = w.temp
        state[feels] = w.feels
        state[humidity] = w.humidity
        state[wind] = w.wind
        state[code] = w.code
        state[max] = w.max
        state[min] = w.min
        state[sunrise] = w.sunrise
        state[sunset] = w.sunset
        state[updated] = System.currentTimeMillis()
    }

    fun load(state: Preferences): Snapshot? {
        return Snapshot(
            place = state[place] ?: return null,
            weather = Weather(
                temp = state[temp] ?: return null,
                feels = state[feels] ?: return null,
                humidity = state[humidity] ?: return null,
                wind = state[wind] ?: return null,
                code = state[code] ?: return null,
                max = state[max] ?: return null,
                min = state[min] ?: return null,
                sunrise = state[sunrise] ?: return null,
                sunset = state[sunset] ?: return null,
            ),
            updated = state[updated] ?: return null,
        )
    }
}
