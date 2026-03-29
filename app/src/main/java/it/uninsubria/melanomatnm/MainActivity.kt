package it.uninsubria.melanomatnm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import it.uninsubria.melanomatnm.model.*
import it.uninsubria.melanomatnm.ui.theme.*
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
                Box(modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (isDarkMode) {
                            Brush.radialGradient(
                                colors = listOf(BackgroundEnd, BackgroundStart),
                                radius = 2500f
                            )
                        } else {
                            Brush.verticalGradient(listOf(Color(0xFFF0F4F8), Color(0xFFD9E2EC)))
                        }
                    )
                ) {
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
    
    if (successMsgId != null || errorMsgId != null) {
        val isError = errorMsgId != null
        val msgId = successMsgId ?: errorMsgId!!
        
        AlertDialog(
            onDismissRequest = { if(isError) viewModel.clearError() else viewModel.clearSuccess() },
            confirmButton = {
                Button(
                    onClick = { if(isError) viewModel.clearError() else viewModel.clearSuccess() },
                    colors = ButtonDefaults.buttonColors(containerColor = if(isError) ErrorGlow else SuccessGlow)
                ) { Text(stringResource(R.string.btn_ok)) }
            },
            title = { 
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if(isError) Icons.Default.ErrorOutline else Icons.Default.CheckCircle, 
                        contentDescription = null,
                        tint = if(isError) ErrorGlow else SuccessGlow
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(if(isError) R.string.title_error else R.string.title_success))
                }
            },
            text = { Text(stringResource(msgId)) },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp)
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        when (currentScreen) {
                            is Screen.Calculator -> stringResource(R.string.app_title)
                            is Screen.PatientsList -> stringResource(R.string.title_patients_list)
                            is Screen.PatientHistory -> stringResource(R.string.title_patient_history, (currentScreen as Screen.PatientHistory).patient.surname)
                        },
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { 
                        if (currentScreen is Screen.Calculator) viewModel.toggleDarkMode()
                        else if (currentScreen is Screen.PatientHistory) viewModel.navigateTo(Screen.PatientsList)
                        else viewModel.navigateTo(Screen.Calculator)
                    }) {
                        Icon(
                            imageVector = when {
                                currentScreen is Screen.Calculator -> if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode
                                else -> Icons.AutoMirrored.Filled.ArrowBack
                            },
                            contentDescription = null
                        )
                    }
                },
                actions = {
                    if (currentScreen is Screen.Calculator) {
                        IconButton(onClick = { viewModel.navigateTo(Screen.PatientsList) }) {
                            Icon(Icons.Default.History, contentDescription = null)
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
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn() + slideInHorizontally { it } togetherWith fadeOut() + slideOutHorizontally { -it }
                },
                label = "ScreenTransition"
            ) { targetScreen ->
                when (targetScreen) {
                    is Screen.Calculator -> MelanomaCalculatorScreen(viewModel)
                    is Screen.PatientsList -> PatientsListScreen(viewModel)
                    is Screen.PatientHistory -> PatientHistoryScreen(viewModel, targetScreen.patient)
                }
            }
        }
    }

    BackHandler(enabled = currentScreen !is Screen.Calculator) {
        if (currentScreen is Screen.PatientHistory) viewModel.navigateTo(Screen.PatientsList)
        else viewModel.navigateTo(Screen.Calculator)
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.dp, 
                MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), 
                RoundedCornerShape(32.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
        ),
        shape = RoundedCornerShape(32.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            content()
        }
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
    
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp).verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        // Identification
        GlassCard {
            Text("IDENTIFICAZIONE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModernTextField(value = name, onValueChange = { viewModel.patientName.value = it }, label = stringResource(R.string.label_name), modifier = Modifier.weight(1f))
                ModernTextField(value = surname, onValueChange = { viewModel.patientSurname.value = it }, label = stringResource(R.string.label_surname), modifier = Modifier.weight(1f))
            }
        }

        // T Section
        GlassCard {
            SectionHeader(Icons.Default.Info, stringResource(R.string.title_primary_parameters))
            ModernTextField(
                value = breslow, 
                onValueChange = { viewModel.breslowInput.value = it }, 
                label = stringResource(R.string.label_breslow),
                keyboardType = KeyboardType.Decimal
            )
            ModernSwitch(checked = ulcerazione, onCheckedChange = { viewModel.ulcerazioneInput.value = it }, label = stringResource(R.string.label_ulceration))
        }

        // N Section
        GlassCard {
            SectionHeader(Icons.AutoMirrored.Filled.List, stringResource(R.string.title_nodal_parameters))
            ModernTextField(
                value = linfonodi, 
                onValueChange = { viewModel.linfonodiInput.value = it }, 
                label = stringResource(R.string.label_nodes_count),
                keyboardType = KeyboardType.Number
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ModernChip(selected = rilevazione == RilevazioneLinfonodi.PATOLOGICA, onClick = { viewModel.rilevazioneInput.value = RilevazioneLinfonodi.PATOLOGICA }, label = stringResource(R.string.label_pathological), modifier = Modifier.weight(1f))
                ModernChip(selected = rilevazione == RilevazioneLinfonodi.CLINICA, onClick = { viewModel.rilevazioneInput.value = RilevazioneLinfonodi.CLINICA }, label = stringResource(R.string.label_clinical), modifier = Modifier.weight(1f))
            }
            ModernCheckbox(checked = inTransit, onCheckedChange = { viewModel.inTransitInput.value = it }, label = stringResource(R.string.label_in_transit))
        }

        // M Section
        GlassCard {
            SectionHeader(Icons.Default.Public, stringResource(R.string.title_distant_metastasis))
            ModernSwitch(checked = metastasiDistanza, onCheckedChange = { viewModel.metastasiDistanzaInput.value = it }, label = stringResource(R.string.label_distant_metastasis_present))
            
            if (metastasiDistanza) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SedeMetastasi.entries.forEach { sede ->
                        ModernChip(selected = sedeMetastasi == sede, onClick = { viewModel.sedeMetastasiInput.value = sede }, label = stringResource(sede.toResId()))
                    }
                }
                ModernCheckbox(checked = ldhElevato, onCheckedChange = { viewModel.ldhElevatoInput.value = it }, label = stringResource(R.string.label_ldh_elevated))
            }
        }

        // Action
        Button(
            onClick = { viewModel.calcolaStadio() },
            modifier = Modifier.fillMaxWidth().height(70.dp).shadow(12.dp, RoundedCornerShape(35.dp), ambientColor = MaterialTheme.colorScheme.primary, spotColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(35.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(stringResource(R.string.btn_calculate), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
        }

        result?.let { 
            ResultDisplay(it) 
            Button(
                onClick = { viewModel.salvaPaziente() },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
            ) {
                Text(stringResource(R.string.btn_save_patient), color = MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.Bold)
            }
        }
        
        Spacer(Modifier.height(50.dp))
    }
}

@Composable
fun SectionHeader(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun ModernTextField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, keyboardType: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.bodySmall) },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
        ),
        singleLine = true
    )
}

@Composable
fun ModernSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun ModernCheckbox(checked: Boolean, onCheckedChange: (Boolean) -> Unit, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModernChip(selected: Boolean, onClick: () -> Unit, label: String, modifier: Modifier = Modifier) {
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label, 
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant, 
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, 
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}

@Composable
fun ResultDisplay(res: StagingResult) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))),
                RoundedCornerShape(32.dp)
            )
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f), RoundedCornerShape(32.dp))
            .padding(24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("REPORT DI STADIAZIONE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    stringResource(R.string.label_stage, res.stadioComplessivoResId?.let { stringResource(it) } ?: res.stadioComplessivo ?: ""),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                stringResource(R.string.label_tnm, res.categoriaT, res.categoriaN, res.categoriaM),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
            Text(
                stringResource(R.string.label_follow_up, res.followUpResId?.let { stringResource(it) } ?: ""), 
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun PatientsListScreen(viewModel: MelanomaViewModel) {
    val patients by viewModel.patientsList.collectAsState()

    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items(patients) { patient ->
            GlassCard(modifier = Modifier.clickable { viewModel.navigateTo(Screen.PatientHistory(patient)) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape).border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), CircleShape), contentAlignment = Alignment.Center) {
                        Text(patient.surname.take(1), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${patient.surname} ${patient.name}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text(stringResource(R.string.label_stage, patient.history.lastOrNull()?.result?.stadioComplessivo ?: "-"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun PatientHistoryScreen(viewModel: MelanomaViewModel, patient: Patient) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        item {
            Text("STORICO CLINICO", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text("${patient.surname} ${patient.name}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
        }
        items(patient.history.sortedByDescending { it.timestamp }) { record ->
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(dateFormat.format(record.timestamp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    IconButton(onClick = { viewModel.deleteRecord(patient, record) }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                    }
                }
                Text(record.result.stadioComplessivo ?: "-", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                Text("TNM: ${record.result.categoriaT} ${record.result.categoriaN} ${record.result.categoriaM}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(
                    onClick = { viewModel.loadRecord(record, patient) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Text(stringResource(R.string.btn_load), color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

fun SedeMetastasi.toResId(): Int = when (this) {
    SedeMetastasi.CUTE_LONTANA -> R.string.site_skin
    SedeMetastasi.POLMONE -> R.string.site_lung
    SedeMetastasi.VISCERALE -> R.string.site_visceral
    SedeMetastasi.SNC -> R.string.site_snc
}
