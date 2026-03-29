package it.uninsubria.melanomatnm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
            val viewModel: MelanomaViewModel = viewModel()
            val isDarkMode by viewModel.isDarkMode.collectAsState()
            
            MelanomaTNMTheme(darkTheme = isDarkMode) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MainNavigation(viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNavigation(viewModel: MelanomaViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    
    val successMsgId by viewModel.successMessageResId.collectAsState()
    val errorMsgId by viewModel.errorMessageResId.collectAsState()
    
    // Dialogo/Successo
    if (successMsgId != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearSuccess() },
            title = { Text(stringResource(R.string.title_success), color = MaterialTheme.colorScheme.primary) },
            text = { Text(stringResource(successMsgId!!)) },
            confirmButton = {
                Button(onClick = { viewModel.clearSuccess() }) {
                    Text(stringResource(R.string.btn_ok))
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (errorMsgId != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearError() },
            title = { Text(stringResource(R.string.title_error), color = MaterialTheme.colorScheme.error) },
            text = { Text(stringResource(errorMsgId!!)) },
            confirmButton = {
                Button(onClick = { viewModel.clearError() }) {
                    Text(stringResource(R.string.btn_ok))
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp)
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        when (currentScreen) {
                            is Screen.Calculator -> stringResource(R.string.app_title)
                            is Screen.PatientsList -> stringResource(R.string.title_patients_list)
                            is Screen.PatientHistory -> stringResource(R.string.title_patient_history, (currentScreen as Screen.PatientHistory).patient.surname)
                        },
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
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
                    } else {
                        // Pulsante modalità scura e chiara
                        IconButton(onClick = { viewModel.toggleDarkMode() }) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle Dark Mode",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                actions = {
                    if (currentScreen is Screen.Calculator) {
                        IconButton(onClick = { viewModel.navigateTo(Screen.PatientsList) }) {
                            Icon(Icons.Default.History, contentDescription = "History", tint = MaterialTheme.colorScheme.primary)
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
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Unspecified,
                    navigationIconContentColor = Color.Unspecified,
                    titleContentColor = Color.Unspecified,
                    actionIconContentColor = Color.Unspecified
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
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
            .padding(horizontal = 20.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        
        // Informazioni paziente
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.title_patient_info), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { viewModel.patientName.value = it },
                        label = { Text(stringResource(R.string.label_name)) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    OutlinedTextField(
                        value = surname,
                        onValueChange = { viewModel.patientSurname.value = it },
                        label = { Text(stringResource(R.string.label_surname)) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }
        }

        // Sez. T
        SectionCard(title = stringResource(R.string.title_primary_parameters)) {
            OutlinedTextField(
                value = breslow,
                onValueChange = { viewModel.breslowInput.value = it },
                label = { Text(stringResource(R.string.label_breslow)) },
                placeholder = { Text(stringResource(R.string.placeholder_breslow)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                Switch(checked = ulcerazione, onCheckedChange = { viewModel.ulcerazioneInput.value = it })
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.label_ulceration), style = MaterialTheme.typography.bodyMedium)
            }
        }

        // Sez. N
        SectionCard(title = stringResource(R.string.title_nodal_parameters)) {
            OutlinedTextField(
                value = linfonodi,
                onValueChange = { viewModel.linfonodiInput.value = it },
                label = { Text(stringResource(R.string.label_nodes_count)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
            
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = rilevazione == RilevazioneLinfonodi.PATOLOGICA,
                    onClick = { viewModel.rilevazioneInput.value = RilevazioneLinfonodi.PATOLOGICA },
                    label = { Text(stringResource(R.string.label_pathological)) },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                FilterChip(
                    selected = rilevazione == RilevazioneLinfonodi.CLINICA,
                    onClick = { viewModel.rilevazioneInput.value = RilevazioneLinfonodi.CLINICA },
                    label = { Text(stringResource(R.string.label_clinical)) },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = inTransit, onCheckedChange = { viewModel.inTransitInput.value = it })
                Text(stringResource(R.string.label_in_transit), style = MaterialTheme.typography.bodyMedium)
            }
        }

        // Sez. M
        SectionCard(title = stringResource(R.string.title_distant_metastasis)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = metastasiDistanza, onCheckedChange = { viewModel.metastasiDistanzaInput.value = it })
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.label_distant_metastasis_present))
            }

            if (metastasiDistanza) {
                Spacer(Modifier.height(8.dp))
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
        }

        Button(
            onClick = { viewModel.calcolaStadio() },
            modifier = Modifier.fillMaxWidth().height(64.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
        ) {
            Text(stringResource(R.string.btn_calculate), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        }

        result?.let { res ->
            ResultDisplay(res)
            
            Button(
                onClick = { viewModel.salvaPaziente() },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(stringResource(R.string.btn_save_patient), fontWeight = FontWeight.SemiBold)
            }
        }
        
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}

@Composable
fun PatientsListScreen(viewModel: MelanomaViewModel) {
    val patients by viewModel.patientsList.collectAsState()

    if (patients.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.label_no_patients), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(patients) { patient ->
                Card(
                    onClick = { viewModel.navigateTo(Screen.PatientHistory(patient)) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    ListItem(
                        headlineContent = { Text("${patient.surname} ${patient.name}", fontWeight = FontWeight.Bold) },
                        supportingContent = { Text(stringResource(R.string.label_stage, patient.history.lastOrNull()?.result?.stadioComplessivo ?: "-")) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                    )
                }
            }
        }
    }
}

@Composable
fun PatientHistoryScreen(viewModel: MelanomaViewModel, patient: Patient) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

    if (patient.history.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.label_no_history))
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(patient.history.sortedByDescending { it.timestamp }) { record ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(dateFormat.format(record.timestamp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            IconButton(onClick = { viewModel.deleteRecord(patient, record) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                            }
                        }
                        
                        Spacer(Modifier.height(8.dp))
                        
                        val stageDisplay = record.result.stadioComplessivoResId?.let { stringResource(it) } ?: record.result.stadioComplessivo ?: "-"
                        Text(
                            stringResource(R.string.label_stage, stageDisplay),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Text(
                            stringResource(R.string.label_tnm, record.result.categoriaT, record.result.categoriaN, record.result.categoriaM),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        
                        Spacer(Modifier.height(16.dp))
                        
                        Button(
                            onClick = { viewModel.loadRecord(record, patient) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(stringResource(R.string.btn_load))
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
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(stringResource(R.string.title_result), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
            Text(
                stringResource(R.string.label_stage, res.stadioComplessivoResId?.let { stringResource(it) } ?: res.stadioComplessivo ?: ""),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                stringResource(R.string.label_tnm, res.categoriaT, res.categoriaN, res.categoriaM),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
            )
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
            
            Text(
                stringResource(R.string.title_explanation),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            
            Spacer(Modifier.height(8.dp))
            
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                res.explanationT.forEach { resId ->
                    ExplanationItem(res.categoriaT, stringResource(resId))
                }
                res.explanationN.forEach { resId ->
                    ExplanationItem(res.categoriaN, stringResource(resId))
                }
                res.explanationM.forEach { resId ->
                    ExplanationItem(res.categoriaM, stringResource(resId))
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))

            val followUpText = res.followUpResId?.let { stringResource(it) } ?: ""
            Text(
                stringResource(R.string.label_follow_up, followUpText),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun ExplanationItem(category: String, text: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text("• ", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
        Text(
            text = "$category: $text",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
        )
    }
}

fun SedeMetastasi.toResId(): Int = when (this) {
    SedeMetastasi.CUTE_LONTANA -> R.string.site_skin
    SedeMetastasi.POLMONE -> R.string.site_lung
    SedeMetastasi.VISCERALE -> R.string.site_visceral
    SedeMetastasi.SNC -> R.string.site_snc
}
