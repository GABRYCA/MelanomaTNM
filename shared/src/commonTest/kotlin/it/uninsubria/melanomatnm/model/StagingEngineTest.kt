package it.uninsubria.melanomatnm.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class StagingEngineTest {

    private val rulesJson = """
    {
      "t_rules": [
        { "condition": "breslow == 0.0", "result": "Tis", "explanation": "exp_t_tis" },
        { "condition": "breslow < 0.8 && !ulcerazione", "result": "T1a", "explanation": "exp_t_1a" },
        { "condition": "breslow < 0.8 && ulcerazione", "result": "T1b", "explanation": "exp_t_1b" },
        { "condition": "breslow >= 0.8 && breslow <= 1.0", "result": "T1b", "explanation": "exp_t_1b" },
        { "condition": "breslow > 1.0 && breslow <= 2.0 && !ulcerazione", "result": "T2a", "explanation": "exp_t_2a" },
        { "condition": "breslow > 1.0 && breslow <= 2.0 && ulcerazione", "result": "T2b", "explanation": "exp_t_2b" },
        { "condition": "breslow > 2.0 && breslow <= 4.0 && !ulcerazione", "result": "T3a", "explanation": "exp_t_3a" },
        { "condition": "breslow > 2.0 && breslow <= 4.0 && ulcerazione", "result": "T3b", "explanation": "exp_t_3b" },
        { "condition": "breslow > 4.0 && !ulcerazione", "result": "T4a", "explanation": "exp_t_4a" },
        { "condition": "breslow > 4.0 && ulcerazione", "result": "T4b", "explanation": "exp_t_4b" }
      ],
      "n_rules": [
        { "condition": "linfonodi == 0 && !inTransit", "result": "N0", "explanation": "exp_n_0" },
        { "condition": "linfonodi == 0 && inTransit", "result": "N1c", "explanation": "exp_n_1c" },
        { "condition": "linfonodi == 1 && inTransit", "result": "N2c", "explanation": "exp_n_2c" },
        { "condition": "linfonodi == 1 && !inTransit && rilevazione == 'PATOLOGICA'", "result": "N1a", "explanation": "exp_n_1a" },
        { "condition": "linfonodi == 1 && !inTransit && rilevazione == 'CLINICA'", "result": "N1b", "explanation": "exp_n_1b" },
        { "condition": "linfonodi >= 2 && linfonodi <= 3 && inTransit", "result": "N3c", "explanation": "exp_n_3c" },
        { "condition": "linfonodi >= 2 && linfonodi <= 3 && !inTransit && rilevazione == 'PATOLOGICA'", "result": "N2a", "explanation": "exp_n_2a" },
        { "condition": "linfonodi >= 2 && linfonodi <= 3 && !inTransit && rilevazione == 'CLINICA'", "result": "N2b", "explanation": "exp_n_2b" },
        { "condition": "linfonodi >= 4 && inTransit", "result": "N3c", "explanation": "exp_n_3c" },
        { "condition": "linfonodi >= 4 && !inTransit && rilevazione == 'PATOLOGICA'", "result": "N3a", "explanation": "exp_n_3a" },
        { "condition": "linfonodi >= 4 && !inTransit && rilevazione == 'CLINICA'", "result": "N3b", "explanation": "exp_n_3b" }
      ],
      "m_rules": [
        { "condition": "!metastasiDistanza", "result": "M0", "explanation": "exp_m_0" },
        { "condition": "metastasiDistanza && sede == 'CUTE_LONTANA'", "result": "M1a", "explanation": "exp_m_1a" },
        { "condition": "metastasiDistanza && sede == 'POLMONE'", "result": "M1b", "explanation": "exp_m_1b" },
        { "condition": "metastasiDistanza && sede == 'VISCERALE'", "result": "M1c", "explanation": "exp_m_1c" },
        { "condition": "metastasiDistanza && sede == 'SNC'", "result": "M1d", "explanation": "exp_m_1d" }
      ],
      "stage_rules": [
        { "condition": "m != 'M0'", "result": "IV" },
        { "condition": "n != 'N0' && t == 'T4b' && n.startsWith('N3')", "result": "IIID" },
        { "condition": "n != 'N0' && (t.startsWith('T4') || n.startsWith('N3') || n == 'N2c')", "result": "IIIC" },
        { "condition": "n != 'N0' && (t.startsWith('T3') || n == 'N2b' || n == 'N1b' || n == 'N1c')", "result": "IIIB" },
        { "condition": "n != 'N0'", "result": "IIIA" },
        { "condition": "t == 'Tis'", "result": "0" },
        { "condition": "t == 'T1a'", "result": "IA" },
        { "condition": "t == 'T1b' || t == 'T2a'", "result": "IB" },
        { "condition": "t == 'T2b' || t == 'T3a'", "result": "IIA" },
        { "condition": "t == 'T3b' || t == 'T4a'", "result": "IIB" },
        { "condition": "t == 'T4b'", "result": "IIC" }
      ]
    }
    """.trimIndent()

    @Test
    fun testBreslow1_0() {
        val input = MelanomaInput(
            breslowMm = 1.0,
            ulcerazione = false,
            linfonodiPositivi = 0,
            rilevazioneLinfonodale = RilevazioneLinfonodi.PATOLOGICA,
            metastasiInTransit = false,
            metastasiDistanza = false
        )

        val result = StagingEngine.calculate(input, rulesJson)

        assertEquals("T1b", result.categoriaT)
        assertEquals("N0", result.categoriaN)
        assertEquals("M0", result.categoriaM)
        assertEquals("IB", result.stadioComplessivo)
    }

    @Test
    fun testBreslow0_5_Ulcerated() {
        val input = MelanomaInput(
            breslowMm = 0.5,
            ulcerazione = true,
            linfonodiPositivi = 0,
            rilevazioneLinfonodale = RilevazioneLinfonodi.PATOLOGICA,
            metastasiInTransit = false,
            metastasiDistanza = false
        )

        val result = StagingEngine.calculate(input, rulesJson)

        assertEquals("T1b", result.categoriaT)
        assertEquals("N0", result.categoriaN)
        assertEquals("M0", result.categoriaM)
        assertEquals("IB", result.stadioComplessivo)
    }

    @Test
    fun testStageIIIC() {
        val input = MelanomaInput(
            breslowMm = 5.0,
            ulcerazione = false,
            linfonodiPositivi = 1,
            rilevazioneLinfonodale = RilevazioneLinfonodi.PATOLOGICA,
            metastasiInTransit = false,
            metastasiDistanza = false
        )

        val result = StagingEngine.calculate(input, rulesJson)

        assertEquals("T4a", result.categoriaT)
        assertEquals("N1a", result.categoriaN)
        assertEquals("M0", result.categoriaM)
        assertEquals("IIIC", result.stadioComplessivo)
    }
}
