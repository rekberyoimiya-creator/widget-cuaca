package com.rekberyoimiya.widgetcuaca

/** Logika murni (tanpa Android) supaya bisa diuji. */
enum class Condition(val label: String) {
    CLEAR("Cerah"),
    CLOUDY("Berawan"),
    FOG("Berkabut"),
    RAIN("Hujan"),
    SNOW("Salju"),
    STORM("Badai petir");

    companion object {
        /** Kode cuaca WMO yang dipakai Open-Meteo. */
        fun fromCode(code: Int): Condition = when (code) {
            0, 1 -> CLEAR
            2, 3 -> CLOUDY
            45, 48 -> FOG
            in 51..67, in 80..82 -> RAIN
            in 71..77, 85, 86 -> SNOW
            in 95..99 -> STORM
            else -> CLOUDY
        }
    }
}

enum class Phase { DAWN, DAY, DUSK, NIGHT }

private const val DAY_SECONDS = 86_400L
private const val TWILIGHT = 45 * 60L

/** Semua waktu dalam detik epoch. Tetap benar walau data berumur beberapa hari. */
fun phaseAt(now: Long, sunrise: Long, sunset: Long): Phase {
    val sinceSunrise = Math.floorMod(now - sunrise, DAY_SECONDS)
    val dayLength = Math.floorMod(sunset - sunrise, DAY_SECONDS)
    return when {
        sinceSunrise <= TWILIGHT || sinceSunrise >= DAY_SECONDS - TWILIGHT -> Phase.DAWN
        kotlin.math.abs(sinceSunrise - dayLength) <= TWILIGHT -> Phase.DUSK
        sinceSunrise < dayLength -> Phase.DAY
        else -> Phase.NIGHT
    }
}

data class Track(val isDay: Boolean, val fraction: Float)

/** Sejauh mana siang (atau malam) sudah berjalan, 0..1. */
fun trackAt(now: Long, sunrise: Long, sunset: Long): Track {
    val since = Math.floorMod(now - sunrise, DAY_SECONDS)
    val dayLength = Math.floorMod(sunset - sunrise, DAY_SECONDS).coerceAtLeast(1)
    return if (since <= dayLength) Track(true, since.toFloat() / dayLength)
    else Track(false, (since - dayLength).toFloat() / (DAY_SECONDS - dayLength))
}
