package com.rekberyoimiya.widgetcuaca

/** Memilih animasi. */
object Looks {
    fun animation(condition: Condition, phase: Phase): Int = when (condition) {
        Condition.CLEAR -> if (phase == Phase.NIGHT) R.layout.anim_stars else R.layout.anim_birds
        Condition.CLOUDY -> R.layout.anim_cloudy
        Condition.FOG -> R.layout.anim_fog
        Condition.RAIN -> R.layout.anim_rain
        Condition.SNOW -> R.layout.anim_snow
        Condition.STORM -> R.layout.anim_storm
    }
}
