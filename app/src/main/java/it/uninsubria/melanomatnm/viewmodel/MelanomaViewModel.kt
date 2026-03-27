package it.uninsubria.melanomatnm.viewmodel

import androidx.lifecycle.ViewModel
import it.uninsubria.melanomatnm.R
import it.uninsubria.melanomatnm.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MelanomaViewModel : ViewModel() {

    private val _stagingResult = MutableStateFlow<StagingResult?>(null)
    val stagingResult: StateFlow<StagingResult?> = _stagingResult.asStateFlow()

    private val _errorMessageResId = MutableStateFlow<Int?>(null)
    val errorMessageResId: StateFlow<Int?> = _errorMessageResId.asStateFlow()

    fun calcolaStadio(
        breslowStr: String,
        ulcerazione: Boolean,
        linfonodiStr: String,
        rilevazione: RilevazioneLinfonodi,
        inTransit: Boolean,
        metastasiDistanza: Boolean,
        sede: SedeMetastasi?,
        ldh: Boolean
    ) {
        try {
            val breslow = breslowStr.trim().replace(",", ".").toDoubleOrNull()
            val linfonodi = linfonodiStr.trim().toIntOrNull()

            if (breslow == null) {
                _errorMessageResId.value = R.string.error_breslow_numeric
                _stagingResult.value = null
                return
            }
            if (breslow < 0) {
                _errorMessageResId.value = R.string.error_breslow_negative
                _stagingResult.value = null
                return
            }

            if (linfonodi == null) {
                _errorMessageResId.value = R.string.error_nodes_numeric
                _stagingResult.value = null
                return
            }
            if (linfonodi < 0) {
                _errorMessageResId.value = R.string.error_nodes_negative
                _stagingResult.value = null
                return
            }

            val input = MelanomaInput(
                breslow, ulcerazione, linfonodi, rilevazione, 
                inTransit, metastasiDistanza, if (metastasiDistanza) sede else null, ldh
            )
            
            _stagingResult.value = calcolaAJCC8(input)
            _errorMessageResId.value = null
        } catch (e: Exception) {
            _errorMessageResId.value = R.string.error_unexpected
            _stagingResult.value = null
        }
    }

    private fun calcolaAJCC8(input: MelanomaInput): StagingResult {
        // --- CATEGORIA T (AJCC 8) ---
        val t = when {
            input.breslowMm == 0.0 -> "Tis"
            input.breslowMm < 0.8 -> if (input.ulcerazione) "T1b" else "T1a"
            input.breslowMm <= 1.0 -> "T1b"
            input.breslowMm <= 2.0 -> if (input.ulcerazione) "T2b" else "T2a"
            input.breslowMm <= 4.0 -> if (input.ulcerazione) "T3b" else "T3a"
            else -> if (input.ulcerazione) "T4b" else "T4a"
        }

        // CATEGORIA N
        val n = when (input.linfonodiPositivi) {
            0 -> if (input.metastasiInTransit) "N1c" else "N0"
            1 -> if (input.metastasiInTransit) "N2c" else (if (input.rilevazioneLinfonodale == RilevazioneLinfonodi.PATOLOGICA) "N1a" else "N1b")
            in 2..3 -> if (input.metastasiInTransit) "N3" else (if (input.rilevazioneLinfonodale == RilevazioneLinfonodi.PATOLOGICA) "N2a" else "N2b")
            else -> "N3"
        }

        // CATEGORIA M
        val m = if (!input.metastasiDistanza) "M0" else {
            val suffix = when (input.sedeMetastasi) {
                SedeMetastasi.CUTE_LONTANA -> "1a"
                SedeMetastasi.POLMONE -> "1b"
                SedeMetastasi.VISCERALE -> "1c"
                SedeMetastasi.SNC -> "1d"
                null -> ""
            }
            val ldhSuffix = if (input.ldhElevato) "(1)" else "(0)"
            "M$suffix$ldhSuffix"
        }

        // STADIO COMPLESSIVO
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
            followUpResId = followUpResId
        )
    }
}
