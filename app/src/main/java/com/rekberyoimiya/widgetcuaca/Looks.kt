package com.rekberyoimiya.widgetcuaca

/** Memilih animasi cuaca yang tampil di atas karakter. */
object Looks {
    /** Langit separuh atas widget: (animasi, warna latar). */
    fun sky(code: Int?, phase: Phase): Pair<Int, Int> {
        val night = phase == Phase.NIGHT
        val fair = when {
            night -> R.drawable.sky_bg_malam
            phase == Phase.DAY -> R.drawable.sky_bg_cerah
            else -> R.drawable.sky_bg_senja
        }
        return when (skyKey(code)) {
            "cerah" -> (if (night) R.layout.sky_bintang else R.layout.sky_awan) to fair
            "berawan" -> R.layout.sky_awan to fair
            "hujan" -> R.layout.sky_hujan to R.drawable.sky_bg_gelap
            "badai" -> R.layout.sky_badai to R.drawable.sky_bg_gelap
            "salju" -> R.layout.sky_salju to R.drawable.sky_bg_kelabu
            else -> R.layout.sky_awan to R.drawable.sky_bg_kelabu
        }
    }

    fun animation(code: Int?, phase: Phase): Int {
        val night = phase == Phase.NIGHT
        return when (code?.let { Condition.fromCode(it) }) {
            Condition.CLEAR -> if (night) R.layout.anim_stars else R.layout.anim_sun
            Condition.CLOUDY -> when {
                code == 3 -> R.layout.anim_cloudy
                night -> R.layout.anim_partlynight
                else -> R.layout.anim_partly
            }
            Condition.FOG -> R.layout.anim_fog
            Condition.RAIN -> R.layout.anim_rain
            Condition.SNOW -> R.layout.anim_snow
            Condition.STORM -> R.layout.anim_storm
            null -> R.layout.anim_cloudy
        }
    }
}
