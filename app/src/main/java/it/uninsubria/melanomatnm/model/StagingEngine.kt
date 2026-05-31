package it.uninsubria.melanomatnm.model

import android.util.Log
import it.uninsubria.melanomatnm.R
import com.ezylang.evalex.Expression
import com.ezylang.evalex.config.ExpressionConfiguration
import com.ezylang.evalex.data.EvaluationValue
import com.ezylang.evalex.functions.AbstractFunction
import com.ezylang.evalex.parser.Token
import kotlinx.serialization.json.Json

/**
 * Logica AJCC Staging basata su regole configurabili (JSON).
 * Utilizza EvalEx per parsing  condizioni.
 */
object StagingEngine {

    private val json = Json { ignoreUnknownKeys = true }

    private val stagingConfig = ExpressionConfiguration.defaultConfiguration().apply {
        functionDictionary.addFunction("STARTS_WITH", object : AbstractFunction() {
            override fun evaluate(
                expression: Expression,
                token: Token,
                vararg params: EvaluationValue
            ): EvaluationValue {
                if (params.size < 2) return EvaluationValue.of(false, expression.configuration)
                val s1 = params[0].stringValue
                val s2 = params[1].stringValue
                return EvaluationValue.of(s1.startsWith(s2), expression.configuration)
            }
        })
    }

    fun calculate(input: MelanomaInput, rulesJson: String): StagingResult {
        val container = try {
            json.decodeFromString<StagingRulesContainer>(rulesJson)
        } catch (e: Exception) {
            Log.e("StagingEngine", "Errore durante il parsing del JSON delle regole", e)
            StagingRulesContainer()
        }

        val explanationKeysT = mutableListOf<String>()
        val explanationKeysN = mutableListOf<String>()
        val explanationKeysM = mutableListOf<String>()

        // Variabili T, N, M
        val variables = mapOf(
            "breslow" to input.breslowMm,
            "ulcerazione" to input.ulcerazione,
            "linfonodi" to input.linfonodiPositivi,
            "inTransit" to input.metastasiInTransit,
            "metastasiDistanza" to input.metastasiDistanza,
            "rilevazione" to input.rilevazioneLinfonodale.name,
            "sede" to (input.sedeMetastasi?.name ?: ""),
            "ldhElevato" to input.ldhElevato
        )

        // Categoria T
        val (t, tExp) = findMatch(container.tRules, variables)
        val finalT = t ?: "Tx"
        tExp?.let { explanationKeysT.add(it) }

        // Categoria N
        val (n, nExp) = findMatch(container.nRules, variables)
        val finalN = n ?: "Nx"
        nExp?.let { explanationKeysN.add(it) }

        // Categoria M
        val (m, mExp) = findMatch(container.mRules, variables)
        val finalMBase = m ?: "Mx"
        mExp?.let { explanationKeysM.add(it) }

        // Suffisso LDH per M
        val finalM = if (input.metastasiDistanza) {
            val ldhSuffix = if (input.ldhElevato) "(1)" else "(0)"
            if (input.ldhElevato) explanationKeysM.add("exp_m_ldh1") else explanationKeysM.add("exp_m_ldh0")
            "$finalMBase$ldhSuffix"
        } else finalMBase

        // Stadio Complessivo
        val stageContext = mapOf("t" to finalT, "n" to finalN, "m" to finalMBase)
        val (stadio, _) = findMatch(container.stageRules, stageContext)
        val finalStadio = stadio ?: "Indeterminato"

        val stadioKey = if (finalStadio == "Indeterminato") "stage_indeterminate" else null

        val followUpKey = when (finalStadio) {
            "0", "IA" -> "fu_annual"
            "IB", "IIA", "IIB", "IIC" -> "fu_6months"
            "IIIA", "IIIB", "IIIC", "IIID" -> "fu_intensive"
            "IIIA/B" -> "fu_intensive"
            "IV" -> "fu_systemic"
            else -> "fu_multidisciplinary"
        }

        return StagingResult(
            categoriaT = finalT,
            categoriaN = finalN,
            categoriaM = finalM,
            stadioComplessivo = if (stadioKey == null) finalStadio else null,
            stadioComplessivoKey = stadioKey,
            followUpKey = followUpKey,
            explanationKeysT = explanationKeysT,
            explanationKeysN = explanationKeysN,
            explanationKeysM = explanationKeysM
        )
    }

    private fun findMatch(rules: List<StagingRule>, variables: Map<String, Any>): Pair<String?, String?> {
        for (rule in rules) {
            if (evaluate(rule.condition, variables)) return Pair(rule.result, rule.explanation)
        }
        return Pair(null, null)
    }

    private fun evaluate(condition: String, variables: Map<String, Any>): Boolean {
        return try {
            val processed =
                condition.replace(Regex("""(\w+)\.startsWith\((.*?)\)"""), "STARTS_WITH($1, $2)")
                    .replace("'", "\"")

            val expression = Expression(processed, stagingConfig).withValues(variables)

            expression.evaluate().booleanValue
        } catch (e: Exception) {
            Log.e("StagingEngine", "Errore valutazione condizione: $condition", e)
            false
        }
    }
}
