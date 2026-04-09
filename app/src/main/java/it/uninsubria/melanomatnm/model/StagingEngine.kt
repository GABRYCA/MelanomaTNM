package it.uninsubria.melanomatnm.model

import it.uninsubria.melanomatnm.R
import kotlinx.serialization.json.Json

/**
 * Logica AJCC Staging basata su regole configurabili (JSON).
 */
object StagingEngine {

    private val json = Json { ignoreUnknownKeys = true }

    fun calculate(input: MelanomaInput, rulesJson: String): StagingResult {
        val container = try {
            json.decodeFromString<StagingRulesContainer>(rulesJson)
        } catch (_: Exception) {
            StagingRulesContainer()
        }

        val explanationT = mutableListOf<Int>()
        val explanationN = mutableListOf<Int>()
        val explanationM = mutableListOf<Int>()

        // Categoria T
        val t = findMatch(container.tRules, input) ?: "Tx"
        getExplanationResId(container.tRules, t)?.let { explanationT.add(it) }

        // Categoria N
        val n = findMatch(container.nRules, input) ?: "Nx"
        getExplanationResId(container.nRules, n)?.let { explanationN.add(it) }

        // Categoria M
        val m = findMatch(container.mRules, input) ?: "Mx"
        getExplanationResId(container.mRules, m)?.let { explanationM.add(it) }
        
        // Suffisso LDH per M (sarebbe da migliorare il parsing del JSON)
        val finalM = if (input.metastasiDistanza) {
            val ldhSuffix = if (input.ldhElevato) "(1)" else "(0)"
            if (input.ldhElevato) explanationM.add(R.string.exp_m_ldh1) else explanationM.add(R.string.exp_m_ldh0)
            "$m$ldhSuffix"
        } else m

        // Stadio Complessivo
        val context = mapOf("t" to t, "n" to n, "m" to m)
        val stadio = findStageMatch(container.stageRules, context)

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
            categoriaM = finalM,
            stadioComplessivo = stadio,
            followUpResId = followUpResId,
            explanationT = explanationT,
            explanationN = explanationN,
            explanationM = explanationM
        )
    }

    private fun findMatch(rules: List<StagingRule>, input: MelanomaInput): String? {
        for (rule in rules) {
            if (evaluateCondition(rule.condition, input)) return rule.result
        }
        return null
    }

    private fun findStageMatch(rules: List<StagingRule>, context: Map<String, String>): String? {
        for (rule in rules) {
            if (evaluateStageCondition(rule.condition, context)) return rule.result
        }
        return null
    }

    private fun getExplanationResId(rules: List<StagingRule>, result: String): Int? {
        val key = rules.find { it.result == result }?.explanation ?: return null
        return try {
            R.string::class.java.getField(key).getInt(null)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Parser di condizioni per MelanomaInput (migliorabile, valurei di passare ad una libreria, se la trovo).
     * Supporta (per ora): ==, !=, <, >, <=, >=, &&, ||, !
     */
    private fun evaluateCondition(condition: String, input: MelanomaInput): Boolean {
        
        val breslow = input.breslowMm
        val ulcerazione = input.ulcerazione
        val linfonodi = input.linfonodiPositivi
        val inTransit = input.metastasiInTransit
        val metastasiDistanza = input.metastasiDistanza
        val rilevazione = input.rilevazioneLinfonodale.name
        val sede = input.sedeMetastasi?.name ?: ""

        // TODO: Questa cosa deve cambiare al più presto (va bene per debug ma un parser decente dovrebbe evitare questo)
        return when (condition) {
            "breslow == 0.0" -> breslow == 0.0
            "breslow < 0.8 && !ulcerazione" -> breslow < 0.8 && !ulcerazione
            "breslow < 0.8 && ulcerazione" -> breslow < 0.8 && ulcerazione
            //"breslow >= 0.8 && breslow <= 1.0" -> breslow >= 0.8 && breslow <= 1.0
            "breslow >= 0.8 && breslow <= 1.0" -> breslow in 0.8..1.0
            "breslow > 1.0 && breslow <= 2.0 && !ulcerazione" -> breslow > 1.0 && breslow <= 2.0 && !ulcerazione
            "breslow > 1.0 && breslow <= 2.0 && ulcerazione" -> breslow > 1.0 && breslow <= 2.0 && ulcerazione
            "breslow > 2.0 && breslow <= 4.0 && !ulcerazione" -> breslow > 2.0 && breslow <= 4.0 && !ulcerazione
            "breslow > 2.0 && breslow <= 4.0 && ulcerazione" -> breslow > 2.0 && breslow <= 4.0 && ulcerazione
            "breslow > 4.0 && !ulcerazione" -> breslow > 4.0 && !ulcerazione
            "breslow > 4.0 && ulcerazione" -> breslow > 4.0 && ulcerazione
            
            "linfonodi == 0 && !inTransit" -> linfonodi == 0 && !inTransit
            "linfonodi == 0 && inTransit" -> linfonodi == 0 && inTransit
            "linfonodi == 1 && inTransit" -> linfonodi == 1 && inTransit
            "linfonodi == 1 && !inTransit && rilevazione == 'PATOLOGICA'" -> linfonodi == 1 && !inTransit && rilevazione == "PATOLOGICA"
            "linfonodi == 1 && !inTransit && rilevazione == 'CLINICA'" -> linfonodi == 1 && !inTransit && rilevazione == "CLINICA"
            "(linfonodi == 2 || linfonodi == 3) && inTransit" -> (linfonodi == 2 || linfonodi == 3) && inTransit
            "(linfonodi == 2 || linfonodi == 3) && !inTransit && rilevazione == 'PATOLOGICA'" -> (linfonodi == 2 || linfonodi == 3) && !inTransit && rilevazione == "PATOLOGICA"
            "(linfonodi == 2 || linfonodi == 3) && !inTransit && rilevazione == 'CLINICA'" -> (linfonodi == 2 || linfonodi == 3) && !inTransit && rilevazione == "CLINICA"
            "linfonodi >= 4" -> linfonodi >= 4
            
            "!metastasiDistanza" -> !metastasiDistanza
            "metastasiDistanza && sede == 'CUTE_LONTANA'" -> metastasiDistanza && sede == "CUTE_LONTANA"
            "metastasiDistanza && sede == 'POLMONE'" -> metastasiDistanza && sede == "POLMONE"
            "metastasiDistanza && sede == 'VISCERALE'" -> metastasiDistanza && sede == "VISCERALE"
            "metastasiDistanza && sede == 'SNC'" -> metastasiDistanza && sede == "SNC"
            
            else -> false
        }
    }

    private fun evaluateStageCondition(condition: String, context: Map<String, String>): Boolean {
        val t = context["t"] ?: ""
        val n = context["n"] ?: ""
        val m = context["m"] ?: ""

        return when (condition) {
            "m != 'M0'" -> m != "M0"
            "n != 'N0' && (n == 'N3' || t.startsWith('T4'))" -> n != "N0" && (n == "N3" || t.startsWith("T4"))
            "n != 'N0' && (n.startsWith('N2') || t.startsWith('T3'))" -> n != "N0" && (n.startsWith("N2") || t.startsWith("T3"))
            "n != 'N0'" -> n != "N0"
            "t == 'Tis'" -> t == "Tis"
            "t == 'T1a'" -> t == "T1a"
            "t == 'T1b' || t == 'T2a'" -> t == "T1b" || t == "T2a"
            "t == 'T2b' || t == 'T3a'" -> t == "T2b" || t == "T3a"
            "t == 'T3b' || t == 'T4a'" -> t == "T3b" || t == "T4a"
            "t == 'T4b'" -> t == "T4b"
            else -> false
        }
    }

    /**
     * Vecchio metodo (inusato, ma lasciato per troubleshooting).
     */
    /*fun calculateMelanomaAJCC8(input: MelanomaInput): StagingResult {
        return StagingResult()
    }*/
}
