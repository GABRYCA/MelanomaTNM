package it.uninsubria.melanomatnm.model

import kotlinx.serialization.Serializable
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
    val stadioComplessivoKey: String? = null,
    val followUpKey: String? = null,
    val explanationKeysT: List<String> = emptyList(),
    val explanationKeysN: List<String> = emptyList(),
    val explanationKeysM: List<String> = emptyList()
)

object ResResolver {
    fun resolve(key: String): Int {
        return try {
            val field = it.uninsubria.melanomatnm.R.string::class.java.getField(key)
            field.getInt(null)
        } catch (_: Exception) {
            0
        }
    }
}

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

// Modelli e regole JSON
@Serializable
data class StagingRule(
    val condition: String,
    val result: String,
    val explanation: String? = null
)

@Serializable
data class StagingRulesContainer(
    @kotlinx.serialization.SerialName("t_rules")
    val tRules: List<StagingRule> = emptyList(),
    @kotlinx.serialization.SerialName("n_rules")
    val nRules: List<StagingRule> = emptyList(),
    @kotlinx.serialization.SerialName("m_rules")
    val mRules: List<StagingRule> = emptyList(),
    @kotlinx.serialization.SerialName("stage_rules")
    val stageRules: List<StagingRule> = emptyList()
)
