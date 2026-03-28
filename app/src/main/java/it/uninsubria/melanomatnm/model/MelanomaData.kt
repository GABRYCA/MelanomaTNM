package it.uninsubria.melanomatnm.model

import androidx.annotation.StringRes
import java.util.Date

// AJCC 8
data class MelanomaInput(
    val breslowMm: Double = 0.0,
    val ulcerazione: Boolean = false,
    val linfonodiPositivi: Int = 0,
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
    val categoriaT: String = "",
    val categoriaN: String = "",
    val categoriaM: String = "",
    val stadioComplessivo: String? = null,
    @StringRes val stadioComplessivoResId: Int? = null,
    @StringRes val followUpResId: Int? = null,
    @StringRes val explanationT: List<Int> = emptyList(),
    @StringRes val explanationN: List<Int> = emptyList(),
    @StringRes val explanationM: List<Int> = emptyList()
)

data class Patient(
    val id: String = "",
    val name: String = "",
    val surname: String = "",
    val birthDate: Date? = null,
    val history: List<StagingRecord> = emptyList()
)

data class StagingRecord(
    val id: String = "",
    val timestamp: Date = Date(),
    val input: MelanomaInput = MelanomaInput(),
    val result: StagingResult = StagingResult()
)
