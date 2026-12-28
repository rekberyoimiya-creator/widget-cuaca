package com.rekberyoimiya.widgetcuaca

/** Memilih warna latar dan animasi. */
object Looks {
    fun background(condition: Condition, phase: Phase): Int = when (condition) {
        Condition.CLEAR -> when (phase) {
            Phase.DAWN -> R.drawable.bg_clear_dawn
            Phase.DAY -> R.drawable.bg_clear_day
            Phase.DUSK -> R.drawable.bg_clear_dusk
            Phase.NIGHT -> R.drawable.bg_clear_night
        }
        Condition.CLOUDY -> when (phase) {
            Phase.DAWN -> R.drawable.bg_cloudy_dawn
            Phase.DAY -> R.drawable.bg_cloudy_day
            Phase.DUSK -> R.drawable.bg_cloudy_dusk
            Phase.NIGHT -> R.drawable.bg_cloudy_night
        }
        Condition.FOG -> when (phase) {
            Phase.DAWN -> R.drawable.bg_fog_dawn
            Phase.DAY -> R.drawable.bg_fog_day
            Phase.DUSK -> R.drawable.bg_fog_dusk
            Phase.NIGHT -> R.drawable.bg_fog_night
        }
        Condition.RAIN -> when (phase) {
            Phase.DAWN -> R.drawable.bg_rain_dawn
            Phase.DAY -> R.drawable.bg_rain_day
            Phase.DUSK -> R.drawable.bg_rain_dusk
            Phase.NIGHT -> R.drawable.bg_rain_night
        }
        Condition.SNOW -> when (phase) {
            Phase.DAWN -> R.drawable.bg_snow_dawn
            Phase.DAY -> R.drawable.bg_snow_day
            Phase.DUSK -> R.drawable.bg_snow_dusk
            Phase.NIGHT -> R.drawable.bg_snow_night
        }
        Condition.STORM -> when (phase) {
            Phase.DAWN -> R.drawable.bg_storm_dawn
            Phase.DAY -> R.drawable.bg_storm_day
            Phase.DUSK -> R.drawable.bg_storm_dusk
            Phase.NIGHT -> R.drawable.bg_storm_night
        }
    }

    fun animation(condition: Condition, phase: Phase): Int = when (condition) {
        Condition.CLEAR -> if (phase == Phase.NIGHT) R.layout.anim_stars else R.layout.anim_sun
        Condition.CLOUDY -> R.layout.anim_cloudy
        Condition.FOG -> R.layout.anim_fog
        Condition.RAIN -> R.layout.anim_rain
        Condition.SNOW -> R.layout.anim_snow
        Condition.STORM -> R.layout.anim_storm
    }

    fun icon(condition: Condition, phase: Phase): Int = when (condition) {
        Condition.CLEAR -> if (phase == Phase.NIGHT) R.drawable.ic_night else R.drawable.ic_clear
        Condition.CLOUDY -> R.drawable.ic_cloudy
        Condition.FOG -> R.drawable.ic_fog
        Condition.RAIN -> R.drawable.ic_rain
        Condition.SNOW -> R.drawable.ic_snow
        Condition.STORM -> R.drawable.ic_storm
    }
}
