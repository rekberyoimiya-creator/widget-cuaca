package com.rekberyoimiya.widgetcuaca

/** Memilih animasi cuaca yang tampil di atas karakter. */
object Looks {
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
