package it.uninsubria.melanomatnm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import it.uninsubria.melanomatnm.model.MelanomaInput
import it.uninsubria.melanomatnm.model.Patient
import it.uninsubria.melanomatnm.model.RilevazioneLinfonodi
import it.uninsubria.melanomatnm.model.SedeMetastasi
import it.uninsubria.melanomatnm.model.StagingEngine
import it.uninsubria.melanomatnm.model.StagingRecord
import it.uninsubria.melanomatnm.model.StagingResult
import kotlin.uuid.Uuid
import kotlin.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import melanomatnm.shared.generated.resources.Res
import melanomatnm.shared.generated.resources.*
import org.jetbrains.compose.resources.StringResource

sealed class Screen {
    data object Calculator : Screen()
    data object PatientsList : Screen()
    data class PatientHistory(val patient: Patient) : Screen()
}

class MelanomaViewModel : ViewModel() {

    // GitLive KMP Firestore entry point
    private val db = Firebase.firestore

    // UI
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Calculator)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Theme Mode (Now Platform-agnostic)
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Stato (Calcolato)
    private val _stagingResult = MutableStateFlow<StagingResult?>(null)
    val stagingResult: StateFlow<StagingResult?> = _stagingResult.asStateFlow()

    private val _errorMessageResId = MutableStateFlow<StringResource?>(null)
    val errorMessageResId: StateFlow<StringResource?> = _errorMessageResId

    private val _successMessageResId = MutableStateFlow<StringResource?>(null)
    val successMessageResId: StateFlow<StringResource?> = _successMessageResId

    // Informazioni di input del paziente
    val patientName = MutableStateFlow("")
    val patientSurname = MutableStateFlow("")
    val breslowInput = MutableStateFlow("")
    val ulcerazioneInput = MutableStateFlow(false)
    val linfonodiInput = MutableStateFlow("0")
    val rilevazioneInput = MutableStateFlow(RilevazioneLinfonodi.PATOLOGICA)
    val inTransitInput = MutableStateFlow(false)
    val metastasiDistanzaInput = MutableStateFlow(false)
    val sedeMetastasiInput = MutableStateFlow(SedeMetastasi.CUTE_LONTANA)
    val ldhElevatoInput = MutableStateFlow(false)

    // Liste
    private val _patientsList = MutableStateFlow<List<Patient>>(emptyList())
    val patientsList: StateFlow<List<Patient>> = _patientsList.asStateFlow()

    init {
        fetchPatients()
    }

    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
        if (screen is Screen.PatientsList) {
            fetchPatients()
        }
    }

    fun fetchPatients() {
        viewModelScope.launch {
            try {
                // get() is a suspending function; .await() is no longer needed
                val snapshot = db.collection("patients").get()

                // Safe deserialization using kotlinx-serialization
                val patients = snapshot.documents.mapNotNull { doc ->
                    try {
                        doc.data<Patient>()
                    } catch (_: Exception) {
                        null // Filters out documents matching legacy structure
                    }
                }

                val sortedPatients = patients.map { patient ->
                    patient.copy(history = patient.history.sortedByDescending { it.timestamp })
                }.sortedWith(
                    compareByDescending<Patient> { it.history.firstOrNull()?.timestamp }
                        .thenBy { it.surname }
                        .thenBy { it.name }
                )

                _patientsList.value = sortedPatients
            } catch (_: Exception) {
                _errorMessageResId.value = Res.string.error_unexpected
            }
        }
    }

    fun calcolaStadio() {
        viewModelScope.launch {
            try {
                val breslow = breslowInput.value.trim().replace(",", ".").toDoubleOrNull()
                val linfonodi = linfonodiInput.value.trim().toIntOrNull()

                if (breslow == null) {
                    _errorMessageResId.value = Res.string.error_breslow_numeric
                    _stagingResult.value = null
                    return@launch
                }
                if (breslow < 0) {
                    _errorMessageResId.value = Res.string.error_breslow_negative
                    _stagingResult.value = null
                    return@launch
                }

                if (linfonodi == null) {
                    _errorMessageResId.value = Res.string.error_nodes_numeric
                    _stagingResult.value = null
                    return@launch
                }
                if (linfonodi < 0) {
                    _errorMessageResId.value = Res.string.error_nodes_negative
                    _stagingResult.value = null
                    return@launch
                }

                val input = MelanomaInput(
                    breslow, ulcerazioneInput.value, linfonodi, rilevazioneInput.value,
                    inTransitInput.value, metastasiDistanzaInput.value,
                    if (metastasiDistanzaInput.value) sedeMetastasiInput.value else null,
                    ldhElevatoInput.value
                )

                val rulesJson = Res.readBytes("files/melanoma_rules.json").decodeToString()

                _stagingResult.value = StagingEngine.calculate(input, rulesJson)
                _errorMessageResId.value = null
            } catch (_: Exception) {
                _errorMessageResId.value = Res.string.error_unexpected
                _stagingResult.value = null
            }
        }
    }

    fun salvaPaziente() {
        val currentResult = _stagingResult.value
        val name = patientName.value.trim()
        val surname = patientSurname.value.trim()

        if (name.isBlank() || surname.isBlank()) {
            _errorMessageResId.value = Res.string.error_patient_name
            return
        }

        if (currentResult == null) return

        viewModelScope.launch {
            try {
                // In GitLive, the future-proof DSL syntax is 'where { "field" equalTo value }'
                val query = db.collection("patients")
                    .where { "name" equalTo name }
                    .where { "surname" equalTo surname }
                    .get()

                val breslow = breslowInput.value.trim().replace(",", ".").toDoubleOrNull() ?: 0.0
                val linfonodi = linfonodiInput.value.trim().toIntOrNull() ?: 0

                val record = StagingRecord(
                    id = Uuid.random().toString(),
                    timestamp = Clock.System.now(),
                    input = MelanomaInput(
                        breslowMm = breslow,
                        ulcerazione = ulcerazioneInput.value,
                        linfonodiPositivi = linfonodi,
                        rilevazioneLinfonodale = rilevazioneInput.value,
                        metastasiInTransit = inTransitInput.value,
                        metastasiDistanza = metastasiDistanzaInput.value,
                        sedeMetastasi = if (metastasiDistanzaInput.value) sedeMetastasiInput.value else null,
                        ldhElevato = ldhElevatoInput.value
                    ),
                    result = currentResult
                )

                // QuerySnapshot has no .isEmpty property; use `.documents.isEmpty()`
                if (query.documents.isEmpty()) {
                    val patientId = Uuid.random().toString()
                    val newPatient = Patient(
                        id = patientId,
                        name = name,
                        surname = surname,
                        history = listOf(record)
                    )
                    // set() is a suspending function; no .await() is needed
                    db.collection("patients").document(patientId).set(newPatient)
                    _successMessageResId.value = Res.string.msg_saved_success
                } else {
                    val doc = query.documents.first()
                    val existingPatient = doc.data<Patient>()
                    val updatedHistory = existingPatient.history + record

                    // updateFields DSL is the KMP-recommended way to apply partial updates
                    db.collection("patients").document(existingPatient.id)
                        .updateFields { "history" to updatedHistory }

                    _successMessageResId.value = Res.string.msg_updated_success
                }

                fetchPatients()
            } catch (_: Exception) {
                _errorMessageResId.value = Res.string.error_unexpected
            }
        }
    }

    fun deletePatient(patient: Patient) {
        viewModelScope.launch {
            try {
                db.collection("patients").document(patient.id).delete()
                _successMessageResId.value = Res.string.msg_deleted_success
                fetchPatients()
                if (_currentScreen.value is Screen.PatientHistory) {
                    navigateTo(Screen.PatientsList)
                }
            } catch (_: Exception) {
                _errorMessageResId.value = Res.string.error_delete_failed
            }
        }
    }

    fun deleteRecord(patient: Patient, record: StagingRecord) {
        viewModelScope.launch {
            try {
                val updatedHistory = patient.history.filter { it.id != record.id }
                db.collection("patients").document(patient.id)
                    .updateFields { "history" to updatedHistory }

                val updatedPatient =
                    patient.copy(history = updatedHistory.sortedByDescending { it.timestamp })
                if (_currentScreen.value is Screen.PatientHistory) {
                    _currentScreen.value = Screen.PatientHistory(updatedPatient)
                }

                _successMessageResId.value = Res.string.msg_deleted_success
                fetchPatients()
            } catch (_: Exception) {
                _errorMessageResId.value = Res.string.error_delete_failed
            }
        }
    }

    fun loadRecord(record: StagingRecord, patient: Patient) {
        patientName.value = patient.name
        patientSurname.value = patient.surname
        breslowInput.value = record.input.breslowMm.toString()
        ulcerazioneInput.value = record.input.ulcerazione
        linfonodiInput.value = record.input.linfonodiPositivi.toString()
        rilevazioneInput.value = record.input.rilevazioneLinfonodale
        inTransitInput.value = record.input.metastasiInTransit
        metastasiDistanzaInput.value = record.input.metastasiDistanza
        sedeMetastasiInput.value = record.input.sedeMetastasi ?: SedeMetastasi.CUTE_LONTANA
        ldhElevatoInput.value = record.input.ldhElevato

        _stagingResult.value = record.result
        navigateTo(Screen.Calculator)
    }

    fun clearError() {
        _errorMessageResId.value = null
    }

    fun clearSuccess() {
        _successMessageResId.value = null
    }
}