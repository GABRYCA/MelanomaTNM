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

        val explanationT = mutableListOf<Int>()
        val explanationN = mutableListOf<Int>()
        val explanationM = mutableListOf<Int>()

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
        val t = findMatch(container.tRules, variables) ?: "Tx"
        getExplanationResId(container.tRules, t)?.let { explanationT.add(it) }

        // Categoria N
        val n = findMatch(container.nRules, variables) ?: "Nx"
        getExplanationResId(container.nRules, n)?.let { explanationN.add(it) }

        // Categoria M
        val m = findMatch(container.mRules, variables) ?: "Mx"
        getExplanationResId(container.mRules, m)?.let { explanationM.add(it) }
        
        // Suffisso LDH per M
        val finalM = if (input.metastasiDistanza) {
            val ldhSuffix = if (input.ldhElevato) "(1)" else "(0)"
            if (input.ldhElevato) explanationM.add(R.string.exp_m_ldh1) else explanationM.add(R.string.exp_m_ldh0)
            "$m$ldhSuffix"
        } else m

        // Stadio Complessivo
        val stageContext = mapOf("t" to t, "n" to n, "m" to m)
        val stadio = findMatch(container.stageRules, stageContext) ?: "Indeterminato"

        val stadioResId = if (stadio == "Indeterminato") R.string.stage_indeterminate else null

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
            stadioComplessivo = if (stadioResId == null) stadio else null,
            stadioComplessivoResId = stadioResId,
            followUpResId = followUpResId,
            explanationT = explanationT,
            explanationN = explanationN,
            explanationM = explanationM
        )
    }

    private fun findMatch(rules: List<StagingRule>, variables: Map<String, Any>): String? {
        for (rule in rules) {
            if (evaluate(rule.condition, variables)) return rule.result
        }
        return null
    }

    private fun evaluate(condition: String, variables: Map<String, Any>): Boolean {
        return try {
            val processed = condition.replace(Regex("""(\w+)\.startsWith\((.*?)\)"""), "STARTS_WITH($1, $2)")
                .replace("'", "\"")
            
            val expression = Expression(processed, stagingConfig).withValues(variables)
            
            expression.evaluate().booleanValue
        } catch (e: Exception) {
            Log.e("StagingEngine", "Errore valutazione condizione: $condition", e)
            false
        }
    }

    private fun getExplanationResId(rules: List<StagingRule>, result: String): Int? {
        val key = rules.find { it.result == result }?.explanation ?: return null
        return try {
            R.string::class.java.getField(key).getInt(null)
        } catch (_: Exception) {
            null
        }
    }
}
