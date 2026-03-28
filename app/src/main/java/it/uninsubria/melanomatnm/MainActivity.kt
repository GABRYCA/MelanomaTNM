package it.uninsubria.melanomatnm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MelanomaTNMTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MelanomaScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MelanomaScreen(viewModel: MelanomaViewModel = viewModel()) {
    var breslow by remember { mutableStateOf("") }
    var ulcerazione by remember { mutableStateOf(false) }
    var linfonodi by remember { mutableStateOf("0") }
    var rilevazione by remember { mutableStateOf(RilevazioneLinfonodi.PATOLOGICA) }
    var inTransit by remember { mutableStateOf(false) }
    var metastasiDistanza by remember { mutableStateOf(false) }
    var sedeMetastasi by remember { mutableStateOf(SedeMetastasi.CUTE_LONTANA) }
    var ldhElevato by remember { mutableStateOf(false) }

    val name by viewModel.patientName.collectAsState()
    val surname by viewModel.patientSurname.collectAsState()

    val result by viewModel.stagingResult.collectAsState()
    val errorResId by viewModel.errorMessageResId.collectAsState()
    val scrollState = rememberScrollState()
    val chipScrollState = rememberScrollState()

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_title)) }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Informazioni paziente
            Text(
                stringResource(R.string.title_patient_info),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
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

            Text(
                stringResource(R.string.title_primary_parameters),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            OutlinedTextField(
                value = breslow,
                onValueChange = { breslow = it },
                label = { Text(stringResource(R.string.label_breslow)) },
                placeholder = { Text(stringResource(R.string.placeholder_breslow)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                isError = errorResId != null && (errorResId == R.string.error_breslow_numeric || errorResId == R.string.error_breslow_negative)
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = ulcerazione, onCheckedChange = { ulcerazione = it })
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.label_ulceration))
            }

            HorizontalDivider()
            Text(
                stringResource(R.string.title_nodal_parameters),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = linfonodi,
                onValueChange = { linfonodi = it },
                label = { Text(stringResource(R.string.label_nodes_count)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                isError = errorResId != null && (errorResId == R.string.error_nodes_numeric || errorResId == R.string.error_nodes_negative)
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = rilevazione == RilevazioneLinfonodi.PATOLOGICA, onClick = { rilevazione = RilevazioneLinfonodi.PATOLOGICA })
                Text(stringResource(R.string.label_pathological))
                Spacer(Modifier.width(16.dp))
                RadioButton(selected = rilevazione == RilevazioneLinfonodi.CLINICA, onClick = { rilevazione = RilevazioneLinfonodi.CLINICA })
                Text(stringResource(R.string.label_clinical))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = inTransit, onCheckedChange = { inTransit = it })
                Text(stringResource(R.string.label_in_transit))
            }

            HorizontalDivider()
            Text(
                stringResource(R.string.title_distant_metastasis),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = metastasiDistanza, onCheckedChange = { metastasiDistanza = it })
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.label_distant_metastasis_present))
            }

            if (metastasiDistanza) {
                Text(stringResource(R.string.label_metastasis_site), style = MaterialTheme.typography.bodySmall)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(chipScrollState),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SedeMetastasi.entries.forEach { sede ->
                        FilterChip(
                            selected = sedeMetastasi == sede,
                            onClick = { sedeMetastasi = sede },
                            label = { Text(stringResource(sede.toResId())) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = ldhElevato, onCheckedChange = { ldhElevato = it })
                    Text(stringResource(R.string.label_ldh_elevated))
                }
            }

            Button(
                onClick = { 
                    viewModel.calcolaStadio(breslow, ulcerazione, linfonodi, rilevazione, inTransit, metastasiDistanza, sedeMetastasi, ldhElevato) 
                },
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
            Spacer(Modifier.height(8.dp))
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
            
            // T
            res.explanationT.forEach { resId ->
                Text("• ${res.categoriaT}: ${stringResource(resId)}", style = MaterialTheme.typography.bodySmall)
            }
            // N
            res.explanationN.forEach { resId ->
                Text("• ${res.categoriaN}: ${stringResource(resId)}", style = MaterialTheme.typography.bodySmall)
            }
            // M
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
