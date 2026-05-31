package it.uninsubria.melanomatnm

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import it.uninsubria.melanomatnm.model.MelanomaInput
import it.uninsubria.melanomatnm.model.RilevazioneLinfonodi
import it.uninsubria.melanomatnm.model.SedeMetastasi
import it.uninsubria.melanomatnm.model.StagingEngine
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Test di strumentazione per StagingEngine.
 * Verifica che il calcolo dello stadio AJCC sia corretto in base alle regole JSON.
 */
@RunWith(AndroidJUnit4::class)
class StagingEngineTest {

    private lateinit var rulesJson: String

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        rulesJson = context.resources.openRawResource(R.raw.melanoma_rules)
            .bufferedReader().use { it.readText() }
    }

    @Test
    fun testStageTis() {
        val input = MelanomaInput(breslowMm = 0.0)
        val result = StagingEngine.calculate(input, rulesJson)
        
        assertEquals("Tis", result.categoriaT)
        assertEquals("N0", result.categoriaN)
        assertEquals("M0", result.categoriaM)
        assertEquals("0", result.stadioComplessivo)
    }

    @Test
    fun testStageIA() {
        val input = MelanomaInput(breslowMm = 0.5, ulcerazione = false)
        val result = StagingEngine.calculate(input, rulesJson)
        
        assertEquals("T1a", result.categoriaT)
        assertEquals("N0", result.categoriaN)
        assertEquals("M0", result.categoriaM)
        assertEquals("IA", result.stadioComplessivo)
    }

    @Test
    fun testStageIB_T1b() {
        val input = MelanomaInput(breslowMm = 0.5, ulcerazione = true)
        val result = StagingEngine.calculate(input, rulesJson)
        
        assertEquals("T1b", result.categoriaT)
        assertEquals("N0", result.categoriaN)
        assertEquals("IB", result.stadioComplessivo)
    }

    @Test
    fun testStageIV() {
        val input = MelanomaInput(
            breslowMm = 5.0,
            ulcerazione = true,
            metastasiDistanza = true,
            sedeMetastasi = SedeMetastasi.POLMONE,
            ldhElevato = false,
        )
        val result = StagingEngine.calculate(input, rulesJson)
        
        assertEquals("T4b", result.categoriaT)
        assertEquals("M1b(0)", result.categoriaM)
        assertEquals("IV", result.stadioComplessivo)
    }

    @Test
    fun testNodeN1a() {
        val input = MelanomaInput(
            linfonodiPositivi = 1,
            rilevazioneLinfonodale = RilevazioneLinfonodi.PATOLOGICA,
            metastasiInTransit = false,
        )
        val result = StagingEngine.calculate(input, rulesJson)
        
        assertEquals("N1a", result.categoriaN)
    }
}
