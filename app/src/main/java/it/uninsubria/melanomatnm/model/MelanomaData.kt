package it.uninsubria.melanomatnm.model

import androidx.annotation.StringRes

// AJCC 8
data class MelanomaInput(
    val breslowMm: Double,
    val ulcerazione: Boolean,
    val linfonodiPositivi: Int,
    val rilevazioneLinfonodale: RilevazioneLinfonodi = RilevazioneLinfonodi.PATOLOGICA,
    val metastasiInTransit: Boolean = false,
    val metastasiDistanza: Boolean = false,
    val sedeMetastasi: SedeMetastasi? = null,
    val ldhElevato: Boolean = false
)

enum class RilevazioneLinfonodi { CLINICA, PATOLOGICA }
enum class SedeMetastasi { CUTE_LONTANA, POLMONE, VISCERALE, SNC }

// Calcolato
data class StagingResult(
    val categoriaT: String,
    val categoriaN: String,
    val categoriaM: String,
    val stadioComplessivo: String? = null,
    val followUpConsigliato: String? = null,
    @StringRes val stadioComplessivoResId: Int? = null,
    @StringRes val followUpResId: Int? = null,
    val note: String? = null
)
