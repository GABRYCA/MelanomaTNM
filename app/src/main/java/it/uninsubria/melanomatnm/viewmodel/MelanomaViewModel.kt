package it.uninsubria.melanomatnm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import it.uninsubria.melanomatnm.R
import it.uninsubria.melanomatnm.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date
import java.util.UUID

class MelanomaViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _stagingResult = MutableStateFlow<StagingResult?>(null)
    val stagingResult: StateFlow<StagingResult?> = _stagingResult.asStateFlow()

    private val _errorMessageResId = MutableStateFlow<Int?>(null)
    val errorMessageResId: StateFlow<Int?> = _errorMessageResId.asStateFlow()

    // Informazioni paziente
    val patientName = MutableStateFlow("")
    val patientSurname = MutableStateFlow("")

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
            
            // StagingEngine
            _stagingResult.value = StagingEngine.calculateMelanomaAJCC8(input)
            _errorMessageResId.value = null
        } catch (e: Exception) {
            _errorMessageResId.value = R.string.error_unexpected
            _stagingResult.value = null
        }
    }

    fun salvaPaziente() {
        val currentResult = _stagingResult.value
        val name = patientName.value
        val surname = patientSurname.value

        if (name.isBlank() || surname.isBlank()) {
            _errorMessageResId.value = R.string.error_patient_name
            return
        }

        if (currentResult == null) return

        viewModelScope.launch {
            val patientId = UUID.randomUUID().toString()
            val recordId = UUID.randomUUID().toString()
            
            val record = StagingRecord(
                id = recordId,
                timestamp = Date(),
                input = MelanomaInput(),
                result = currentResult
            )

            val patient = Patient(
                id = patientId,
                name = name,
                surname = surname,
                history = listOf(record)
            )

            db.collection("patients").document(patientId).set(patient)
                .addOnSuccessListener {
                    // TODO: Logica salvataggio/successo e/o popop/toast
                }
                .addOnFailureListener {
                    _errorMessageResId.value = R.string.error_unexpected
                }
        }
    }
}
