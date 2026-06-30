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
import it.uninsubria.melanomatnm.model.TipoTumore
import it.uninsubria.melanomatnm.model.LatoLinfonodi

sealed class Screen {
    data object Calculator : Screen()
    data object PatientsList : Screen()
    data class PatientHistory(val patient: Patient) : Screen()
}

class MelanomaViewModel : ViewModel() {

    // GitLive KMP Firestore
    private val db = Firebase.firestore

    // UI
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Calculator)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Theme Mode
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
    val tipoTumoreInput = MutableStateFlow(TipoTumore.MELANOMA)

    // cSCC (T)
    val dimensioneSccInput = MutableStateFlow("")
    val invasioneProfondaInput = MutableStateFlow(false)
    val invasionePerineuraleInput = MutableStateFlow(false)
    val erosioneOsseaLieveInput = MutableStateFlow(false)
    val invasioneOsseaCorticaleInput = MutableStateFlow(false)
    val invasioneBaseCranicaInput = MutableStateFlow(false)

    // cSCC (N)
    val diametroLinfonodoInput = MutableStateFlow("")
    val latoLinfonodiInput = MutableStateFlow(LatoLinfonodi.IPSILATERALE)
    val estensioneExtracapsulareInput = MutableStateFlow(false)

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
                val snapshot = db.collection("patients").get()

                val patients = snapshot.documents.mapNotNull { doc ->
                    try {
                        doc.data<Patient>()
                    } catch (_: Exception) {
                        null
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
                val input = validateAndParseInputs() ?: run {
                    _stagingResult.value = null
                    return@launch
                }

                // Caricamento JSON per tipo
                val fileName = if (input.tipoTumore == TipoTumore.MELANOMA) {
                    "files/melanoma_rules.json"
                } else {
                    "files/scc_rules.json"
                }

                val rulesJson = Res.readBytes(fileName).decodeToString()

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
                val input = validateAndParseInputs() ?: return@launch

                val query = db.collection("patients")
                    .where { "name" equalTo name }
                    .where { "surname" equalTo surname }
                    .get()

                val record = StagingRecord(
                    id = Uuid.random().toString(),
                    timestamp = Clock.System.now(),
                    input = input,
                    result = currentResult
                )

                if (query.documents.isEmpty()) {
                    val patientId = Uuid.random().toString()
                    val newPatient = Patient(
                        id = patientId,
                        name = name,
                        surname = surname,
                        history = listOf(record)
                    )
                    db.collection("patients").document(patientId).set(newPatient)
                    _successMessageResId.value = Res.string.msg_saved_success
                } else {
                    val doc = query.documents.first()
                    val existingPatient = doc.data<Patient>()
                    val updatedHistory = existingPatient.history + record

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

        tipoTumoreInput.value = record.input.tipoTumore

        breslowInput.value = record.input.breslowMm.toString()
        ulcerazioneInput.value = record.input.ulcerazione
        linfonodiInput.value = record.input.linfonodiPositivi.toString()
        rilevazioneInput.value = record.input.rilevazioneLinfonodale
        inTransitInput.value = record.input.metastasiInTransit
        metastasiDistanzaInput.value = record.input.metastasiDistanza
        sedeMetastasiInput.value = record.input.sedeMetastasi ?: SedeMetastasi.CUTE_LONTANA
        ldhElevatoInput.value = record.input.ldhElevato

        dimensioneSccInput.value = record.input.dimensioneSccMm.toString()
        invasioneProfondaInput.value = record.input.invasioneProfonda
        invasionePerineuraleInput.value = record.input.invasionePerineurale
        erosioneOsseaLieveInput.value = record.input.erosioneOsseaLieve
        invasioneOsseaCorticaleInput.value = record.input.invasioneOsseaCorticale
        invasioneBaseCranicaInput.value = record.input.invasioneBaseCranica
        diametroLinfonodoInput.value = record.input.diametroLinfonodoMaxMm.toString()
        latoLinfonodiInput.value = record.input.latoLinfonodi
        estensioneExtracapsulareInput.value = record.input.estensioneExtracapsulare

        _stagingResult.value = record.result
        navigateTo(Screen.Calculator)
    }

    private fun validateAndParseInputs(): MelanomaInput? {
        val tipoTumore = tipoTumoreInput.value

        // Parsing Helpers
        fun String.toDoubleSafe() = trim().replace(",", ".").toDoubleOrNull()
        fun String.toIntSafe() = trim().toIntOrNull()

        val breslowRaw = if (breslowInput.value.isBlank()) 0.0 else breslowInput.value.toDoubleSafe()
        val nodesRaw = if (linfonodiInput.value.isBlank()) 0 else linfonodiInput.value.toIntSafe()
        val sccDimRaw = if (dimensioneSccInput.value.isBlank()) 0.0 else dimensioneSccInput.value.toDoubleSafe()
        val nodeDimRaw = if (diametroLinfonodoInput.value.isBlank()) 0.0 else diametroLinfonodoInput.value.toDoubleSafe()

        // Validation
        if (tipoTumore == TipoTumore.MELANOMA) {
            if (breslowRaw == null) {
                _errorMessageResId.value = Res.string.error_breslow_numeric
                return null
            }
            if (breslowRaw < 0) {
                _errorMessageResId.value = Res.string.error_breslow_negative
                return null
            }
        } else {
            if (sccDimRaw == null) {
                _errorMessageResId.value = Res.string.error_scc_dim_numeric
                return null
            }
            if (sccDimRaw < 0) {
                _errorMessageResId.value = Res.string.error_scc_dim_negative
                return null
            }
            if (nodeDimRaw == null) {
                _errorMessageResId.value = Res.string.error_scc_node_dim_numeric
                return null
            }
            if (nodeDimRaw < 0) {
                _errorMessageResId.value = Res.string.error_scc_node_dim_negative
                return null
            }
        }

        if (nodesRaw == null) {
            _errorMessageResId.value = Res.string.error_nodes_numeric
            return null
        }
        if (nodesRaw < 0) {
            _errorMessageResId.value = Res.string.error_nodes_negative
            return null
        }

        return MelanomaInput(
            tipoTumore = tipoTumore,
            breslowMm = breslowRaw ?: 0.0,
            ulcerazione = ulcerazioneInput.value,
            linfonodiPositivi = nodesRaw ?: 0,
            rilevazioneLinfonodale = rilevazioneInput.value,
            metastasiInTransit = inTransitInput.value,
            metastasiDistanza = metastasiDistanzaInput.value,
            sedeMetastasi = if (metastasiDistanzaInput.value) sedeMetastasiInput.value else null,
            ldhElevato = ldhElevatoInput.value,
            dimensioneSccMm = sccDimRaw ?: 0.0,
            invasioneProfonda = invasioneProfondaInput.value,
            invasionePerineurale = invasionePerineuraleInput.value,
            erosioneOsseaLieve = erosioneOsseaLieveInput.value,
            invasioneOsseaCorticale = invasioneOsseaCorticaleInput.value,
            invasioneBaseCranica = invasioneBaseCranicaInput.value,
            diametroLinfonodoMaxMm = nodeDimRaw ?: 0.0,
            latoLinfonodi = latoLinfonodiInput.value,
            estensioneExtracapsulare = estensioneExtracapsulareInput.value
        )
    }

    fun clearError() {
        _errorMessageResId.value = null
    }

    fun clearSuccess() {
        _successMessageResId.value = null
    }
}