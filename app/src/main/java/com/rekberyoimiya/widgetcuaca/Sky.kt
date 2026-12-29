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

/** Curah minimum (mm per 15 menit) supaya hujan ditampilkan. Naikkan jika masih sering hujan palsu. */
private const val MIN_RAIN_MM = 0.2

/** Gerimis atau hujan dengan curah nyaris nol ditampilkan sebagai mendung. Badai tidak disaring. */
fun rainChecked(code: Int, mm: Double): Int =
    if (Condition.fromCode(code) == Condition.RAIN && mm < MIN_RAIN_MM) 3 else code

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

enum class Mascot { NORMAL, HUJAN, SALJU, PANAS, BERAWAN, MENDUNG, BADAI }

fun mascotFor(code: Int, temp: Int, phase: Phase): Mascot = when (Condition.fromCode(code)) {
    Condition.STORM -> Mascot.BADAI
    Condition.RAIN -> Mascot.HUJAN
    Condition.SNOW -> Mascot.SALJU
    Condition.FOG -> Mascot.MENDUNG
    Condition.CLOUDY -> if (code == 3) Mascot.MENDUNG else Mascot.BERAWAN
    Condition.CLEAR -> if (temp >= 31 && phase != Phase.NIGHT) Mascot.PANAS else Mascot.NORMAL
}

/** Desa adalah bagian tepat sebelum "Kec." di alamat lengkap, jika bukan jalan atau kode. */
fun villageFromLine(line: String?): String? {
    val parts = line?.split(",")?.map { it.trim() } ?: return null
    val kec = parts.indexOfFirst { it.startsWith("Kec") }
    val name = parts.getOrNull(kec - 1) ?: return null
    val isStreet = listOf("Jl", "Jalan", "Gg", "Dusun", "RT").any { name.startsWith(it) }
    return name.takeUnless { isStreet || it.any { c -> c.isDigit() || c == '+' } }
}

/** Nama cuaca yang dikenali sky.html. */
fun skyKey(code: Int?): String = when (code?.let { Condition.fromCode(it) }) {
    Condition.CLEAR -> "cerah"
    Condition.CLOUDY -> if (code == 3) "mendung" else "berawan"
    Condition.RAIN -> "hujan"
    Condition.STORM -> "badai"
    Condition.SNOW -> "salju"
    Condition.FOG, null -> "mendung"
}
