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
    fun mascots() {
        assertEquals(Mascot.PANAS, mascotFor(0, 33, Phase.DAY))
        assertEquals(Mascot.NORMAL, mascotFor(0, 33, Phase.NIGHT))
        assertEquals(Mascot.BERAWAN, mascotFor(2, 28, Phase.DAY))
        assertEquals(Mascot.MENDUNG, mascotFor(3, 28, Phase.DAY))
        assertEquals(Mascot.BADAI, mascotFor(95, 25, Phase.DAY))
    }

    @Test
    fun village() {
        assertEquals("Pejagan", villageFromLine("Jl. Raya, Pejagan, Kec. Jambesari, Bondowoso"))
        assertEquals(null, villageFromLine("Jl. Raya No. 1, Kec. Jambesari, Bondowoso"))
        assertEquals(null, villageFromLine("Kec. Jambesari, Bondowoso"))
    }

    @Test
    fun skyKeys() {
        assertEquals("cerah", skyKey(0))
        assertEquals("berawan", skyKey(2))
        assertEquals("mendung", skyKey(3))
        assertEquals("badai", skyKey(95))
    }

    @Test
    fun codes() {
        assertEquals(Condition.CLEAR, Condition.fromCode(0))
        assertEquals(Condition.RAIN, Condition.fromCode(81))
        assertEquals(Condition.SNOW, Condition.fromCode(85))
        assertEquals(Condition.STORM, Condition.fromCode(95))
    }
}
