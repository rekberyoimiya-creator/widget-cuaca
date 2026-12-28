package com.rekberyoimiya.widgetcuaca

import org.junit.Assert.assertEquals
import org.junit.Test

class SkyTest {
    private val sunrise = 6 * 3600L
    private val sunset = 18 * 3600L

    @Test
    fun phases() {
        assertEquals(Phase.DAWN, phaseAt(sunrise - 600, sunrise, sunset))
        assertEquals(Phase.DAY, phaseAt(12 * 3600L, sunrise, sunset))
        assertEquals(Phase.DUSK, phaseAt(sunset + 600, sunrise, sunset))
        assertEquals(Phase.NIGHT, phaseAt(23 * 3600L, sunrise, sunset))
        // data kemarin tetap memberi fase yang benar
        assertEquals(Phase.DAY, phaseAt(86_400L + 12 * 3600L, sunrise, sunset))
    }

    @Test
    fun track() {
        assertEquals(Track(true, 0.5f), trackAt(12 * 3600L, sunrise, sunset))
        assertEquals(Track(false, 0.5f), trackAt(0L, sunrise, sunset))
    }

    @Test
    fun codes() {
        assertEquals(Condition.CLEAR, Condition.fromCode(0))
        assertEquals(Condition.RAIN, Condition.fromCode(81))
        assertEquals(Condition.SNOW, Condition.fromCode(85))
        assertEquals(Condition.STORM, Condition.fromCode(95))
    }
}
