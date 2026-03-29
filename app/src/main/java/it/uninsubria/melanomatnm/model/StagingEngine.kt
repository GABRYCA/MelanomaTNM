package it.uninsubria.melanomatnm.model

import it.uninsubria.melanomatnm.R

/**
 * Logica AJCC Staging.
 * */
object StagingEngine {

    fun calculateMelanomaAJCC8(input: MelanomaInput): StagingResult {
        val explanationT = mutableListOf<Int>()
        val explanationN = mutableListOf<Int>()
        val explanationM = mutableListOf<Int>()

        // Categoria T
        val t = when {
            input.breslowMm == 0.0 -> {
                explanationT.add(R.string.exp_t_tis)
                "Tis"
            }
            input.breslowMm < 0.8 -> {
                if (input.ulcerazione) {
                    explanationT.add(R.string.exp_t_1b)
                    "T1b"
                } else {
                    explanationT.add(R.string.exp_t_1a)
                    "T1a"
                }
            }
            input.breslowMm <= 1.0 -> {
                explanationT.add(R.string.exp_t_1b)
                "T1b"
            }
            input.breslowMm <= 2.0 -> {
                if (input.ulcerazione) {
                    explanationT.add(R.string.exp_t_2b)
                    "T2b"
                } else {
                    explanationT.add(R.string.exp_t_2a)
                    "T2a"
                }
            }
            input.breslowMm <= 4.0 -> {
                if (input.ulcerazione) {
                    explanationT.add(R.string.exp_t_3b)
                    "T3b"
                } else {
                    explanationT.add(R.string.exp_t_3a)
                    "T3a"
                }
            }
            else -> {
                if (input.ulcerazione) {
                    explanationT.add(R.string.exp_t_4b)
                    "T4b"
                } else {
                    explanationT.add(R.string.exp_t_4a)
                    "T4a"
                }
            }
        }

        // Categoria N
        val n = when (input.linfonodiPositivi) {
            0 -> {
                if (input.metastasiInTransit) {
                    explanationN.add(R.string.exp_n_1c)
                    "N1c"
                } else {
                    explanationN.add(R.string.exp_n_0)
                    "N0"
                }
            }
            1 -> {
                if (input.metastasiInTransit) {
                    explanationN.add(R.string.exp_n_2c)
                    "N2c"
                } else {
                    if (input.rilevazioneLinfonodale == RilevazioneLinfonodi.PATOLOGICA) {
                        explanationN.add(R.string.exp_n_1a)
                        "N1a"
                    } else {
                        explanationN.add(R.string.exp_n_1b)
                        "N1b"
                    }
                }
            }
            in 2..3 -> {
                if (input.metastasiInTransit) {
                    explanationN.add(R.string.exp_n_2c)
                    "N3"
                } else {
                    if (input.rilevazioneLinfonodale == RilevazioneLinfonodi.PATOLOGICA) {
                        explanationN.add(R.string.exp_n_2a)
                        "N2a"
                    } else {
                        explanationN.add(R.string.exp_n_2b)
                        "N2b"
                    }
                }
            }
            else -> {
                explanationN.add(R.string.exp_n_3)
                "N3"
            }
        }

        // Categoria M
        val m = if (!input.metastasiDistanza) {
            explanationM.add(R.string.exp_m_0)
            "M0"
        } else {
            val suffix = when (input.sedeMetastasi) {
                SedeMetastasi.CUTE_LONTANA -> { explanationM.add(R.string.exp_m_1a); "1a" }
                SedeMetastasi.POLMONE -> { explanationM.add(R.string.exp_m_1b); "1b" }
                SedeMetastasi.VISCERALE -> { explanationM.add(R.string.exp_m_1c); "1c" }
                SedeMetastasi.SNC -> { explanationM.add(R.string.exp_m_1d); "1d" }
                null -> ""
            }
            if (input.ldhElevato) explanationM.add(R.string.exp_m_ldh1) else explanationM.add(R.string.exp_m_ldh0)
            val ldhSuffix = if (input.ldhElevato) "(1)" else "(0)"
            "M$suffix$ldhSuffix"
        }

        // Stadio complessivo
        var stadioResId: Int? = null
        val stadio = when {
            input.metastasiDistanza -> "IV"
            n != "N0" -> {
                if (n == "N3" || t.startsWith("T4")) "IIID"
                else if (n.startsWith("N2") || t.startsWith("T3")) "IIIC"
                else "IIIA/B"
            }
            t == "Tis" -> "0"
            t == "T1a" -> "IA"
            t == "T1b" || t == "T2a" -> "IB"
            t == "T2b" || t == "T3a" -> "IIA"
            t == "T3b" || t == "T4a" -> "IIB"
            t == "T4b" -> "IIC"
            else -> {
                stadioResId = R.string.stage_indeterminate
                null
            }
        }

        val followUpResId = when (stadio) {
            "0", "IA" -> R.string.fu_annual
            "IB", "IIA", "IIB", "IIC" -> R.string.fu_6months
            "IIIA/B", "IIIC", "IIID" -> R.string.fu_intensive
            "IV" -> R.string.fu_systemic
            else -> R.string.fu_multidisciplinary
        }

        return StagingResult(
            categoriaT = t,
            categoriaN = n,
            categoriaM = m,
            stadioComplessivo = stadio,
            stadioComplessivoResId = stadioResId,
            followUpResId = followUpResId,
            explanationT = explanationT,
            explanationN = explanationN,
            explanationM = explanationM
        )
    }
}
