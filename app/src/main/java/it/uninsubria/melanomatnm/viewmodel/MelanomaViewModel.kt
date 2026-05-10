package it.uninsubria.melanomatnm.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import it.uninsubria.melanomatnm.R
import it.uninsubria.melanomatnm.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Date
import java.util.UUID

sealed class Screen {
    data object Calculator : Screen()
    data object PatientsList : Screen()
    data class PatientHistory(val patient: Patient) : Screen()
}

class MelanomaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = FirebaseFirestore.getInstance()

    // UI
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Calculator)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Modalità tema scuro
    private val _isDarkMode = MutableStateFlow(
        (application.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES
    )
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Stato (Calcolato)
    private val _stagingResult = MutableStateFlow<StagingResult?>(null)
    val stagingResult: StateFlow<StagingResult?> = _stagingResult.asStateFlow()

    private val _errorMessageResId = MutableStateFlow<Int?>(null)
    val errorMessageResId: StateFlow<Int?> = _errorMessageResId.asStateFlow()

    private val _successMessageResId = MutableStateFlow<Int?>(null)
    val successMessageResId: StateFlow<Int?> = _successMessageResId.asStateFlow()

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
                val snapshot = db.collection("patients").get().await()
                val patients = snapshot.documents.mapNotNull { it.toObject(Patient::class.java) }

                val sortedPatients = patients.map { patient ->
                    patient.copy(history = patient.history.sortedByDescending { it.timestamp })
                }.sortedWith(
                    compareByDescending<Patient> { it.history.firstOrNull()?.timestamp }
                        .thenBy { it.surname }
                        .thenBy { it.name }
                )

                _patientsList.value = sortedPatients
            } catch (_: Exception) {
                _errorMessageResId.value = R.string.error_unexpected
            }
        }
    }

    fun calcolaStadio() {
        try {
            val breslow = breslowInput.value.trim().replace(",", ".").toDoubleOrNull()
            val linfonodi = linfonodiInput.value.trim().toIntOrNull()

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
                breslow, ulcerazioneInput.value, linfonodi, rilevazioneInput.value,
                inTransitInput.value, metastasiDistanzaInput.value,
                if (metastasiDistanzaInput.value) sedeMetastasiInput.value else null,
                ldhElevatoInput.value
            )

            // Caricamento regole da JSON
            val rulesJson =
                getApplication<Application>().resources.openRawResource(R.raw.melanoma_rules)
                    .bufferedReader().use { it.readText() }

            _stagingResult.value = StagingEngine.calculate(input, rulesJson)
            _errorMessageResId.value = null
        } catch (_: Exception) {
            _errorMessageResId.value = R.string.error_unexpected
            _stagingResult.value = null
        }
    }

    fun salvaPaziente() {
        val currentResult = _stagingResult.value
        val name = patientName.value.trim()
        val surname = patientSurname.value.trim()

        if (name.isBlank() || surname.isBlank()) {
            _errorMessageResId.value = R.string.error_patient_name
            return
        }

        if (currentResult == null) return

        viewModelScope.launch {
            try {
                val query = db.collection("patients")
                    .whereEqualTo("name", name)
                    .whereEqualTo("surname", surname)
                    .get().await()

                val breslow = breslowInput.value.trim().replace(",", ".").toDoubleOrNull() ?: 0.0
                val linfonodi = linfonodiInput.value.trim().toIntOrNull() ?: 0

                val record = StagingRecord(
                    id = UUID.randomUUID().toString(),
                    timestamp = Date(),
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

                if (query.isEmpty) {
                    val patientId = UUID.randomUUID().toString()
                    val newPatient = Patient(
                        id = patientId,
                        name = name,
                        surname = surname,
                        history = listOf(record)
                    )
                    db.collection("patients").document(patientId).set(newPatient).await()
                    _successMessageResId.value = R.string.msg_saved_success
                } else {
                    val doc = query.documents.first()
                    val existingPatient = doc.toObject(Patient::class.java)!!
                    val updatedHistory = existingPatient.history + record
                    db.collection("patients").document(existingPatient.id)
                        .update("history", updatedHistory).await()
                    _successMessageResId.value = R.string.msg_updated_success
                }

                fetchPatients()
            } catch (_: Exception) {
                _errorMessageResId.value = R.string.error_unexpected
            }
        }
    }

    /*fun deletePatient(patient: Patient) {
        viewModelScope.launch {
            try {
                db.collection("patients").document(patient.id).delete().await()
                _successMessageResId.value = R.string.msg_deleted_success
                fetchPatients()
                if (_currentScreen.value is Screen.PatientHistory) {
                    navigateTo(Screen.PatientsList)
                }
            } catch (e: Exception) {
                _errorMessageResId.value = R.string.error_delete_failed
            }
        }
    }*/

    fun deleteRecord(patient: Patient, record: StagingRecord) {
        viewModelScope.launch {
            try {
                val updatedHistory = patient.history.filter { it.id != record.id }
                db.collection("patients").document(patient.id)
                    .update("history", updatedHistory).await()

                // Aggiorna stato locale in modo reattivo per coincidere con la UI
                val updatedPatient =
                    patient.copy(history = updatedHistory.sortedByDescending { it.timestamp })
                if (_currentScreen.value is Screen.PatientHistory) {
                    _currentScreen.value = Screen.PatientHistory(updatedPatient)
                }

                _successMessageResId.value = R.string.msg_deleted_success
                fetchPatients()
            } catch (_: Exception) {
                _errorMessageResId.value = R.string.error_delete_failed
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
