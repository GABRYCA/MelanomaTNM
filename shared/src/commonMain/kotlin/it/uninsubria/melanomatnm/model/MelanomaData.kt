package it.uninsubria.melanomatnm.model

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import melanomatnm.shared.generated.resources.Res
import melanomatnm.shared.generated.resources.allStringResources
import org.jetbrains.compose.resources.StringResource
import kotlin.time.Clock
import kotlin.time.Instant

enum class TipoTumore { MELANOMA, SCC_TESTA_COLLO }
enum class LatoLinfonodi { IPSILATERALE, BILATERALE_CONTROLATERALE }

// AJCC 8
@Serializable
data class MelanomaInput(
    val tipoTumore: TipoTumore = TipoTumore.MELANOMA,

    // Campi Melanoma TNM e cSCC
    val breslowMm: Double = 0.0,
    val ulcerazione: Boolean = false,
    val linfonodiPositivi: Int = 0,
    val rilevazioneLinfonodale: RilevazioneLinfonodi = RilevazioneLinfonodi.PATOLOGICA,
    val metastasiInTransit: Boolean = false,
    val metastasiDistanza: Boolean = false,
    val sedeMetastasi: SedeMetastasi? = null,
    val ldhElevato: Boolean = false,

    // Campi specifici cSCC (T)
    val dimensioneSccMm: Double = 0.0,
    val invasioneProfonda: Boolean = false,
    val invasionePerineurale: Boolean = false,
    val erosioneOsseaLieve: Boolean = false,
    val invasioneOsseaCorticale: Boolean = false,
    val invasioneBaseCranica: Boolean = false,

    // Campi specifici cSCC (N)
    val diametroLinfonodoMaxMm: Double = 0.0,
    val latoLinfonodi: LatoLinfonodi = LatoLinfonodi.IPSILATERALE,
    val estensioneExtracapsulare: Boolean = false
)

enum class RilevazioneLinfonodi { CLINICA, PATOLOGICA }
enum class SedeMetastasi { CUTE_LONTANA, POLMONE, VISCERALE, SNC }

// Calcolato
@Serializable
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
    fun resolve(key: String): StringResource? {
        return Res.allStringResources[key]
    }
}

@Serializable
data class Patient(
    val id: String = "",
    val name: String = "",
    val surname: String = "",
    val birthDate: LocalDate? = null,
    val history: List<StagingRecord> = emptyList()
)

@Serializable
data class StagingRecord(
    val id: String = "",
    val timestamp: Instant = Clock.System.now(),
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