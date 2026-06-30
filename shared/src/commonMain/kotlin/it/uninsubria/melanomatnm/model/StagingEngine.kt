package it.uninsubria.melanomatnm.model

import kotlinx.serialization.json.Json

/**
 * Logica AJCC Staging basata su regole configurabili (JSON).
 */
object StagingEngine {

    private val json = Json { ignoreUnknownKeys = true }

    fun calculate(input: MelanomaInput, rulesJson: String): StagingResult {
        val container = try {
            json.decodeFromString<StagingRulesContainer>(rulesJson)
        } catch (e: Exception) {
            // println("StagingEngine: Errore durante il parsing del JSON delle regole: ${e.message}")
            StagingRulesContainer()
        }

        val explanationKeysT = mutableListOf<String>()
        val explanationKeysN = mutableListOf<String>()
        val explanationKeysM = mutableListOf<String>()

        // Variabili T, N, M
        val variables = mapOf(
            "tipoTumore" to input.tipoTumore.name,
            "breslow" to input.breslowMm,
            "ulcerazione" to input.ulcerazione,
            "linfonodi" to input.linfonodiPositivi,
            "inTransit" to input.metastasiInTransit,
            "metastasiDistanza" to input.metastasiDistanza,
            "rilevazione" to input.rilevazioneLinfonodale.name,
            "sede" to (input.sedeMetastasi?.name ?: ""),
            "ldhElevato" to input.ldhElevato,

            // Parametri cSCC
            "dimensioneScc" to input.dimensioneSccMm,
            "invasioneProfonda" to input.invasioneProfonda,
            "invasionePerineurale" to input.invasionePerineurale,
            "erosioneOsseaLieve" to input.erosioneOsseaLieve,
            "invasioneOsseaCorticale" to input.invasioneOsseaCorticale,
            "invasioneBaseCranica" to input.invasioneBaseCranica,
            "diametroLinfonodo" to input.diametroLinfonodoMaxMm,
            "latoLinfonodi" to input.latoLinfonodi.name,
            "ene" to input.estensioneExtracapsulare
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
        val finalM = if (input.metastasiDistanza && input.tipoTumore == TipoTumore.MELANOMA) {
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
            "0", "IA", "I" -> "fu_annual"
            "IB", "IIA", "IIB", "IIC", "II" -> "fu_6months"
            "IIIA", "IIIB", "IIIC", "IIID", "III" -> "fu_intensive"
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
            val processed = condition
                .replace(Regex("""(\w+)\.startsWith\((.*?)\)"""), "STARTS_WITH($1, $2)")
                .replace("'", "\"")

            val tokens = tokenize(processed)
            val evaluator = ExpressionEvaluator(tokens, variables)
            val result = evaluator.parseOr()
            result as? Boolean ?: false
        } catch (e: Exception) {
            println("StagingEngine: Errore valutazione condizione '$condition': ${e.message}")
            false
        }
    }

    /**
     * Semplice dell'espressione valorie operatori.
     */
    private fun tokenize(input: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0
        while (i < input.length) {
            val c = input[i]
            if (c.isWhitespace()) {
                i++
                continue
            }
            if (c == '&' && i + 1 < input.length && input[i + 1] == '&') {
                tokens.add("&&")
                i += 2
                continue
            }
            if (c == '|' && i + 1 < input.length && input[i + 1] == '|') {
                tokens.add("||")
                i += 2
                continue
            }
            if (c == '=' && i + 1 < input.length && input[i + 1] == '=') {
                tokens.add("==")
                i += 2
                continue
            }
            if (c == '!' && i + 1 < input.length && input[i + 1] == '=') {
                tokens.add("!=")
                i += 2
                continue
            }
            if (c == '<' && i + 1 < input.length && input[i + 1] == '=') {
                tokens.add("<=")
                i += 2
                continue
            }
            if (c == '>' && i + 1 < input.length && input[i + 1] == '=') {
                tokens.add(">=")
                i += 2
                continue
            }
            if (c == '(' || c == ')' || c == '!' || c == '<' || c == '>' || c == ',') {
                tokens.add(c.toString())
                i++
                continue
            }
            if (c == '\'' || c == '"') {
                val quote = c
                val sb = StringBuilder()
                i++
                while (i < input.length && input[i] != quote) {
                    sb.append(input[i])
                    i++
                }
                i++
                tokens.add("\"" + sb.toString() + "\"")
                continue
            }
            if (c.isDigit() || c == '.') {
                val sb = StringBuilder()
                while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
                    sb.append(input[i])
                    i++
                }
                tokens.add(sb.toString())
                continue
            }
            if (c.isLetter() || c == '_') {
                val sb = StringBuilder()
                while (i < input.length && (input[i].isLetterOrDigit() || input[i] == '_')) {
                    sb.append(input[i])
                    i++
                }
                tokens.add(sb.toString())
                continue
            }
            i++
        }
        return tokens
    }
}

/**
 * Parser per valutare le espressioni.
 */
private class ExpressionEvaluator(private val tokens: List<String>, private val variables: Map<String, Any>) {
    private var index = 0

    private fun peek(): String? = if (index < tokens.size) tokens[index] else null
    private fun consume(): String = tokens[index++]

    fun parseOr(): Any {
        var left = parseAnd()
        while (peek() == "||") {
            consume()
            val right = parseAnd()
            left = toBool(left) || toBool(right)
        }
        return left
    }

    private fun parseAnd(): Any {
        var left = parseEquality()
        while (peek() == "&&") {
            consume()
            val right = parseEquality()
            left = toBool(left) && toBool(right)
        }
        return left
    }

    private fun parseEquality(): Any {
        var left = parseComparison()
        while (peek() == "==" || peek() == "!=") {
            val op = consume()
            val right = parseComparison()
            left = if (op == "==") {
                compareEquals(left, right)
            } else {
                !compareEquals(left, right)
            }
        }
        return left
    }

    private fun parseComparison(): Any {
        var left = parsePrimary()
        while (peek() == "<" || peek() == ">" || peek() == "<=" || peek() == ">=") {
            val op = consume()
            val right = parsePrimary()
            left = compareOrdered(left, op, right)
        }
        return left
    }

    private fun parsePrimary(): Any {
        val token = peek() ?: throw Exception("Espressione incompleta o troncata")
        if (token == "!") {
            consume()
            val expr = parsePrimary()
            return !toBool(expr)
        }
        if (token == "(") {
            consume()
            val expr = parseOr()
            if (peek() == ")") consume()
            return expr
        }
        if (token == "STARTS_WITH") {
            consume()
            if (peek() == "(") consume()
            val s1 = parseOr().toString()
            if (peek() == ",") consume()
            val s2 = parseOr().toString()
            if (peek() == ")") consume()
            return s1.startsWith(s2)
        }

        consume()

        if (token.startsWith("\"") && token.endsWith("\"")) {
            return token.substring(1, token.length - 1)
        }
        if (token == "true") return true
        if (token == "false") return false

        val doubleVal = token.toDoubleOrNull()
        if (doubleVal != null) return doubleVal

        return variables[token] ?: throw Exception("Variabile sconosciuta: $token")
    }

    private fun toBool(value: Any?): Boolean {
        return when (value) {
            null -> false
            is Boolean -> value
            is Number -> value.toDouble() != 0.0
            else -> value.toString().isNotEmpty()
        }
    }

    private fun compareEquals(left: Any?, right: Any?): Boolean {
        if (left == null || right == null) return left == right
        val leftNum = left as? Number ?: left.toString().toDoubleOrNull()
        val rightNum = right as? Number ?: right.toString().toDoubleOrNull()
        if (leftNum != null && rightNum != null) {
            return leftNum.toDouble() == rightNum.toDouble()
        }
        return left.toString() == right.toString()
    }

    private fun compareOrdered(left: Any?, op: String, right: Any?): Boolean {
        val l = when (left) {
            is Number -> left.toDouble()
            else -> left?.toString()?.toDoubleOrNull() ?: 0.0
        }
        val r = when (right) {
            is Number -> right.toDouble()
            else -> right?.toString()?.toDoubleOrNull() ?: 0.0
        }
        return when (op) {
            "<" -> l < r
            ">" -> l > r
            "<=" -> l <= r
            ">=" -> l >= r
            else -> false
        }
    }
}