package it.uninsubria.melanomatnm

import it.uninsubria.melanomatnm.model.MelanomaInput
import it.uninsubria.melanomatnm.model.RilevazioneLinfonodi
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Test unitari per le classi di dati del modello.
 */
class MelanomaDataTest {

    @Test
    fun testMelanomaInputDefaultValues() {
        val input = MelanomaInput()
        assertEquals(0.0, input.breslowMm, 0.0)
        assertEquals(false, input.ulcerazione)
        assertEquals(0, input.linfonodiPositivi)
        assertEquals(RilevazioneLinfonodi.PATOLOGICA, input.rilevazioneLinfonodale)
    }

    @Test
    fun testMelanomaInputCustomValues() {
        val input = MelanomaInput(
            breslowMm = 1.5,
            ulcerazione = true,
            linfonodiPositivi = 2,
            rilevazioneLinfonodale = RilevazioneLinfonodi.CLINICA,
        )
        assertEquals(1.5, input.breslowMm, 0.0)
        assertEquals(true, input.ulcerazione)
        assertEquals(2, input.linfonodiPositivi)
        assertEquals(RilevazioneLinfonodi.CLINICA, input.rilevazioneLinfonodale)
    }
}
