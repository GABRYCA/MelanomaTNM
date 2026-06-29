package it.uninsubria.melanomatnm.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import it.uninsubria.melanomatnm.model.ResResolver
import it.uninsubria.melanomatnm.model.RilevazioneLinfonodi
import it.uninsubria.melanomatnm.model.SedeMetastasi
import it.uninsubria.melanomatnm.model.StagingResult
import it.uninsubria.melanomatnm.ui.components.GlassCard
import it.uninsubria.melanomatnm.ui.components.ModernCheckbox
import it.uninsubria.melanomatnm.ui.components.ModernChip
import it.uninsubria.melanomatnm.ui.components.ModernSwitch
import it.uninsubria.melanomatnm.ui.components.ModernTextField
import it.uninsubria.melanomatnm.ui.components.SectionHeader
import it.uninsubria.melanomatnm.viewmodel.MelanomaViewModel
import melanomatnm.shared.generated.resources.*
import org.jetbrains.compose.resources.StringResource // IMPORTANTE: Import aggiunto
import org.jetbrains.compose.resources.stringResource

@Composable
fun CalculatorScreen(viewModel: MelanomaViewModel) {
    val name by viewModel.patientName.collectAsState()
    val surname by viewModel.patientSurname.collectAsState()
    val breslow by viewModel.breslowInput.collectAsState()
    val ulcerazione by viewModel.ulcerazioneInput.collectAsState()
    val linfonodi by viewModel.linfonodiInput.collectAsState()
    val rilevazione by viewModel.rilevazioneInput.collectAsState()
    val inTransit by viewModel.inTransitInput.collectAsState()
    val metastasiDistanza by viewModel.metastasiDistanzaInput.collectAsState()
    val sedeMetastasi by viewModel.sedeMetastasiInput.collectAsState()
    val ldhElevato by viewModel.ldhElevatoInput.collectAsState()
    val result by viewModel.stagingResult.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header paziente
        GlassCard {
            SectionHeader(Icons.Default.Person, stringResource(Res.string.title_patient_info))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ModernTextField(
                    value = name,
                    onValueChange = { viewModel.patientName.value = it },
                    label = stringResource(Res.string.label_name),
                    modifier = Modifier.weight(1f)
                )
                ModernTextField(
                    value = surname,
                    onValueChange = { viewModel.patientSurname.value = it },
                    label = stringResource(Res.string.label_surname),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Sezione T
        GlassCard {
            SectionHeader(Icons.Default.Info, stringResource(Res.string.title_primary_parameters))
            ModernTextField(
                value = breslow,
                onValueChange = { viewModel.breslowInput.value = it },
                label = stringResource(Res.string.label_breslow),
                keyboardType = KeyboardType.Decimal
            )
            ModernSwitch(
                checked = ulcerazione,
                onCheckedChange = { viewModel.ulcerazioneInput.value = it },
                label = stringResource(Res.string.label_ulceration)
            )
        }

        // Sezione N
        GlassCard {
            SectionHeader(
                Icons.AutoMirrored.Filled.List,
                stringResource(Res.string.title_nodal_parameters)
            )
            ModernTextField(
                value = linfonodi,
                onValueChange = { viewModel.linfonodiInput.value = it },
                label = stringResource(Res.string.label_nodes_count),
                keyboardType = KeyboardType.Number
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModernChip(
                    selected = rilevazione == RilevazioneLinfonodi.PATOLOGICA,
                    onClick = {
                        viewModel.rilevazioneInput.value = RilevazioneLinfonodi.PATOLOGICA
                    },
                    label = stringResource(Res.string.label_pathological),
                    modifier = Modifier.weight(1f)
                )
                ModernChip(
                    selected = rilevazione == RilevazioneLinfonodi.CLINICA,
                    onClick = { viewModel.rilevazioneInput.value = RilevazioneLinfonodi.CLINICA },
                    label = stringResource(Res.string.label_clinical),
                    modifier = Modifier.weight(1f)
                )
            }
            ModernCheckbox(
                checked = inTransit,
                onCheckedChange = { viewModel.inTransitInput.value = it },
                label = stringResource(Res.string.label_in_transit)
            )
        }

        // Sezione M
        GlassCard {
            SectionHeader(Icons.Default.Public, stringResource(Res.string.title_distant_metastasis))
            Column {
                ModernSwitch(
                    checked = metastasiDistanza,
                    onCheckedChange = { viewModel.metastasiDistanzaInput.value = it },
                    label = stringResource(Res.string.label_distant_metastasis_present)
                )

                AnimatedVisibility(visible = metastasiDistanza) {
                    Column(
                        modifier = Modifier.padding(top = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SedeMetastasi.entries.forEach { sede ->
                                ModernChip(
                                    selected = sedeMetastasi == sede,
                                    onClick = { viewModel.sedeMetastasiInput.value = sede },
                                    label = stringResource(sede.toResId())
                                )
                            }
                        }
                        ModernCheckbox(
                            checked = ldhElevato,
                            onCheckedChange = { viewModel.ldhElevatoInput.value = it },
                            label = stringResource(Res.string.label_ldh_elevated)
                        )
                    }
                }
            }
        }

        // Pulsante (con action)
        Column {
            Button(
                onClick = { viewModel.calcolaStadio() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .shadow(
                        12.dp,
                        RoundedCornerShape(35.dp),
                        ambientColor = MaterialTheme.colorScheme.primary,
                        spotColor = MaterialTheme.colorScheme.primary
                    ),
                shape = RoundedCornerShape(35.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    stringResource(Res.string.btn_calculate),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black
                )
            }

            AnimatedVisibility(visible = result != null) {
                result?.let {
                    Column(
                        modifier = Modifier.padding(top = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        ResultDisplay(it)
                        Button(
                            onClick = { viewModel.salvaPaziente() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFF351C59), // Viola leggermente più scuro della card
                                            Color(0xFF421024)  // Rosa leggermente più scuro della card
                                        )
                                    ),
                                    RoundedCornerShape(30.dp)
                                ),
                            shape = RoundedCornerShape(30.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
                            )
                        ) {
                            Text(
                                stringResource(Res.string.btn_save_patient),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}

@Composable
fun ResultDisplay(res: StagingResult) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                    )
                ),
                RoundedCornerShape(32.dp)
            )
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                RoundedCornerShape(32.dp)
            )
            .padding(24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                stringResource(Res.string.label_staging_report),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )

            // FIX 1: Risolto usando safe call combinato .let per fare lo stringResource
            val stageText = res.stadioComplessivoKey?.let { key ->
                ResResolver.resolve(key)?.let { stringResource(it) }
            } ?: res.stadioComplessivo ?: ""

            Text(
                stringResource(Res.string.label_stage, stageText),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                stringResource(Res.string.label_tnm, res.categoriaT, res.categoriaN, res.categoriaM),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Sezione Spiegazione
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(Res.string.title_explanation),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                val explanationKeys =
                    (res.explanationKeysT + res.explanationKeysN + res.explanationKeysM)
                if (explanationKeys.isNotEmpty()) {
                    explanationKeys.forEach { key ->
                        val stringRes = ResResolver.resolve(key)
                        // FIX 2: Da `!= 0` (nativo Android) a `!= null` (Compose Multiplatform)
                        if (stringRes != null) {
                            Text(
                                stringResource(Res.string.label_bullet_item, stringResource(stringRes)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

            // FIX 3: Risolto usando il safe call
            val followUpText = res.followUpKey?.let { key ->
                ResResolver.resolve(key)?.let { stringResource(it) }
            } ?: ""

            Text(
                stringResource(Res.string.label_follow_up, followUpText),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// FIX 4: Il tipo di ritorno corretto è StringResource, non Int!
fun SedeMetastasi.toResId(): StringResource = when (this) {
    SedeMetastasi.CUTE_LONTANA -> Res.string.site_skin
    SedeMetastasi.POLMONE -> Res.string.site_lung
    SedeMetastasi.VISCERALE -> Res.string.site_visceral
    SedeMetastasi.SNC -> Res.string.site_snc
}