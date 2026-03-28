package it.uninsubria.melanomatnm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import it.uninsubria.melanomatnm.model.*
import it.uninsubria.melanomatnm.ui.theme.MelanomaTNMTheme
import it.uninsubria.melanomatnm.viewmodel.MelanomaViewModel
import it.uninsubria.melanomatnm.viewmodel.Screen
import java.text.SimpleDateFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MelanomaTNMTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MainNavigation()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNavigation(viewModel: MelanomaViewModel = viewModel()) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    
    val successMsgId by viewModel.successMessageResId.collectAsState()
    val errorMsgId by viewModel.errorMessageResId.collectAsState()
    
    // Dialog management
    if (successMsgId != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearSuccess() },
            title = { Text(stringResource(R.string.title_success)) },
            text = { Text(stringResource(successMsgId!!)) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearSuccess() }) {
                    Text(stringResource(R.string.btn_ok))
                }
            }
        )
    }

    if (errorMsgId != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearError() },
            title = { Text(stringResource(R.string.title_error)) },
            text = { Text(stringResource(errorMsgId!!)) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearError() }) {
                    Text(stringResource(R.string.btn_ok))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (currentScreen) {
                            is Screen.Calculator -> stringResource(R.string.app_title)
                            is Screen.PatientsList -> stringResource(R.string.title_patients_list)
                            is Screen.PatientHistory -> stringResource(R.string.title_patient_history, (currentScreen as Screen.PatientHistory).patient.surname)
                        }
                    )
                },
                navigationIcon = {
                    if (currentScreen !is Screen.Calculator) {
                        IconButton(onClick = { 
                            if (currentScreen is Screen.PatientHistory) viewModel.navigateTo(Screen.PatientsList)
                            else viewModel.navigateTo(Screen.Calculator)
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    if (currentScreen is Screen.Calculator) {
                        IconButton(onClick = { viewModel.navigateTo(Screen.PatientsList) }) {
                            Icon(Icons.Default.History, contentDescription = "History")
                        }
                    } else if (currentScreen is Screen.PatientHistory) {
                        var showMenu by remember { mutableStateOf(false) }
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Options")
                            }
                            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.btn_delete)) },
                                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                                    onClick = {
                                        showMenu = false
                                        viewModel.deletePatient((currentScreen as Screen.PatientHistory).patient)
                                    }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (val screen = currentScreen) {
                is Screen.Calculator -> MelanomaCalculatorScreen(viewModel)
                is Screen.PatientsList -> PatientsListScreen(viewModel)
                is Screen.PatientHistory -> PatientHistoryScreen(viewModel, screen.patient)
            }
        }
    }

    BackHandler(enabled = currentScreen !is Screen.Calculator) {
        if (currentScreen is Screen.PatientHistory) viewModel.navigateTo(Screen.PatientsList)
        else viewModel.navigateTo(Screen.Calculator)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MelanomaCalculatorScreen(viewModel: MelanomaViewModel) {
    val breslow by viewModel.breslowInput.collectAsState()
    val ulcerazione by viewModel.ulcerazioneInput.collectAsState()
    val linfonodi by viewModel.linfonodiInput.collectAsState()
    val rilevazione by viewModel.rilevazioneInput.collectAsState()
    val inTransit by viewModel.inTransitInput.collectAsState()
    val metastasiDistanza by viewModel.metastasiDistanzaInput.collectAsState()
    val sedeMetastasi by viewModel.sedeMetastasiInput.collectAsState()
    val ldhElevato by viewModel.ldhElevatoInput.collectAsState()

    val name by viewModel.patientName.collectAsState()
    val surname by viewModel.patientSurname.collectAsState()

    val result by viewModel.stagingResult.collectAsState()
    val errorResId by viewModel.errorMessageResId.collectAsState()
    
    val scrollState = rememberScrollState()
    val chipScrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Patient Info
        Text(stringResource(R.string.title_patient_info), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { viewModel.patientName.value = it },
                label = { Text(stringResource(R.string.label_name)) },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = surname,
                onValueChange = { viewModel.patientSurname.value = it },
                label = { Text(stringResource(R.string.label_surname)) },
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider()

        // T
        Text(stringResource(R.string.title_primary_parameters), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        OutlinedTextField(
            value = breslow,
            onValueChange = { viewModel.breslowInput.value = it },
            label = { Text(stringResource(R.string.label_breslow)) },
            placeholder = { Text(stringResource(R.string.placeholder_breslow)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            isError = errorResId != null && (errorResId == R.string.error_breslow_numeric || errorResId == R.string.error_breslow_negative)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(checked = ulcerazione, onCheckedChange = { viewModel.ulcerazioneInput.value = it })
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.label_ulceration))
        }

        HorizontalDivider()

        // N
        Text(stringResource(R.string.title_nodal_parameters), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        OutlinedTextField(
            value = linfonodi,
            onValueChange = { viewModel.linfonodiInput.value = it },
            label = { Text(stringResource(R.string.label_nodes_count)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            isError = errorResId != null && (errorResId == R.string.error_nodes_numeric || errorResId == R.string.error_nodes_negative)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = rilevazione == RilevazioneLinfonodi.PATOLOGICA, onClick = { viewModel.rilevazioneInput.value = RilevazioneLinfonodi.PATOLOGICA })
            Text(stringResource(R.string.label_pathological))
            Spacer(Modifier.width(16.dp))
            RadioButton(selected = rilevazione == RilevazioneLinfonodi.CLINICA, onClick = { viewModel.rilevazioneInput.value = RilevazioneLinfonodi.CLINICA })
            Text(stringResource(R.string.label_clinical))
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = inTransit, onCheckedChange = { viewModel.inTransitInput.value = it })
            Text(stringResource(R.string.label_in_transit))
        }

        HorizontalDivider()

        // M
        Text(stringResource(R.string.title_distant_metastasis), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(checked = metastasiDistanza, onCheckedChange = { viewModel.metastasiDistanzaInput.value = it })
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.label_distant_metastasis_present))
        }

        if (metastasiDistanza) {
            Text(stringResource(R.string.label_metastasis_site), style = MaterialTheme.typography.bodySmall)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(chipScrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SedeMetastasi.entries.forEach { sede ->
                    FilterChip(
                        selected = sedeMetastasi == sede,
                        onClick = { viewModel.sedeMetastasiInput.value = sede },
                        label = { Text(stringResource(sede.toResId())) }
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = ldhElevato, onCheckedChange = { viewModel.ldhElevatoInput.value = it })
                Text(stringResource(R.string.label_ldh_elevated))
            }
        }

        Button(
            onClick = { viewModel.calcolaStadio() },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text(stringResource(R.string.btn_calculate))
        }

        errorResId?.let { resId ->
            Text(stringResource(resId), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) 
        }

        result?.let { res ->
            ResultDisplay(res)
            
            Button(
                onClick = { viewModel.salvaPaziente() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text(stringResource(R.string.btn_save_patient))
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun PatientsListScreen(viewModel: MelanomaViewModel) {
    val patients by viewModel.patientsList.collectAsState()

    if (patients.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.label_no_patients))
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(patients) { patient ->
                ListItem(
                    headlineContent = { Text("${patient.surname} ${patient.name}") },
                    supportingContent = { Text(stringResource(R.string.label_stage, patient.history.lastOrNull()?.result?.stadioComplessivo ?: "-")) },
                    trailingContent = { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp)) }, // Small arrow or similar
                    modifier = Modifier.clickable { viewModel.navigateTo(Screen.PatientHistory(patient)) }
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun PatientHistoryScreen(viewModel: MelanomaViewModel, patient: Patient) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    if (patient.history.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.label_no_history))
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(patient.history.sortedByDescending { it.timestamp }) { record ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(dateFormat.format(record.timestamp), style = MaterialTheme.typography.labelMedium)
                            IconButton(onClick = { viewModel.deleteRecord(patient, record) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                            }
                        }
                        
                        val stageDisplay = record.result.stadioComplessivoResId?.let { stringResource(it) } ?: record.result.stadioComplessivo ?: "-"
                        Text(
                            stringResource(R.string.label_stage, stageDisplay),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            stringResource(R.string.label_tnm, record.result.categoriaT, record.result.categoriaN, record.result.categoriaM),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.loadRecord(record, patient) },
                            modifier = Modifier.align(Alignment.End),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(stringResource(R.string.btn_load), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ResultDisplay(res: StagingResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(R.string.title_result), style = MaterialTheme.typography.labelLarge)
            Text(
                stringResource(R.string.label_stage, res.stadioComplessivoResId?.let { stringResource(it) } ?: res.stadioComplessivo ?: ""),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.label_tnm, res.categoriaT, res.categoriaN, res.categoriaM),
                style = MaterialTheme.typography.titleMedium
            )
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            
            Text(
                stringResource(R.string.title_explanation),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            
            // Spiegazione
            res.explanationT.forEach { resId ->
                Text("• ${res.categoriaT}: ${stringResource(resId)}", style = MaterialTheme.typography.bodySmall)
            }
            res.explanationN.forEach { resId ->
                Text("• ${res.categoriaN}: ${stringResource(resId)}", style = MaterialTheme.typography.bodySmall)
            }
            res.explanationM.forEach { resId ->
                Text("• ${res.categoriaM}: ${stringResource(resId)}", style = MaterialTheme.typography.bodySmall)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            val followUpText = res.followUpResId?.let { stringResource(it) } ?: ""
            Text(
                stringResource(R.string.label_follow_up, followUpText),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

fun SedeMetastasi.toResId(): Int = when (this) {
    SedeMetastasi.CUTE_LONTANA -> R.string.site_skin
    SedeMetastasi.POLMONE -> R.string.site_lung
    SedeMetastasi.VISCERALE -> R.string.site_visceral
    SedeMetastasi.SNC -> R.string.site_snc
}
