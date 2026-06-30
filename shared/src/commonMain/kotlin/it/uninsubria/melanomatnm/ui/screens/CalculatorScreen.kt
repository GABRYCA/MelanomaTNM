package it.uninsubria.melanomatnm.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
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
import it.uninsubria.melanomatnm.model.LatoLinfonodi
import it.uninsubria.melanomatnm.model.ResResolver
import it.uninsubria.melanomatnm.model.RilevazioneLinfonodi
import it.uninsubria.melanomatnm.model.SedeMetastasi
import it.uninsubria.melanomatnm.model.StagingResult
import it.uninsubria.melanomatnm.model.TipoTumore
import it.uninsubria.melanomatnm.ui.components.GlassCard
import it.uninsubria.melanomatnm.ui.components.ModernCheckbox
import it.uninsubria.melanomatnm.ui.components.ModernChip
import it.uninsubria.melanomatnm.ui.components.ModernSwitch
import it.uninsubria.melanomatnm.ui.components.ModernTextField
import it.uninsubria.melanomatnm.ui.components.SectionHeader
import it.uninsubria.melanomatnm.viewmodel.MelanomaViewModel
import melanomatnm.shared.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun CalculatorScreen(viewModel: MelanomaViewModel) {
    // Stati Generali
    val tipoTumore by viewModel.tipoTumoreInput.collectAsState()
    val name by viewModel.patientName.collectAsState()
    val surname by viewModel.patientSurname.collectAsState()

    // Stati Melanoma
    val breslow by viewModel.breslowInput.collectAsState()
    val ulcerazione by viewModel.ulcerazioneInput.collectAsState()
    val inTransit by viewModel.inTransitInput.collectAsState()
    val ldhElevato by viewModel.ldhElevatoInput.collectAsState()

    // Stati cSCC
    val dimensioneScc by viewModel.dimensioneSccInput.collectAsState()
    val invasioneProfonda by viewModel.invasioneProfondaInput.collectAsState()
    val invasionePerineurale by viewModel.invasionePerineuraleInput.collectAsState()
    val erosioneOsseaLieve by viewModel.erosioneOsseaLieveInput.collectAsState()
    val invasioneOsseaCorticale by viewModel.invasioneOsseaCorticaleInput.collectAsState()
    val invasioneBaseCranica by viewModel.invasioneBaseCranicaInput.collectAsState()
    val diametroLinfonodo by viewModel.diametroLinfonodoInput.collectAsState()
    val latoLinfonodi by viewModel.latoLinfonodiInput.collectAsState()
    val estensioneExtracapsulare by viewModel.estensioneExtracapsulareInput.collectAsState()

    // Stati Condivisi N e M
    val linfonodi by viewModel.linfonodiInput.collectAsState()
    val rilevazione by viewModel.rilevazioneInput.collectAsState()
    val metastasiDistanza by viewModel.metastasiDistanzaInput.collectAsState()
    val sedeMetastasi by viewModel.sedeMetastasiInput.collectAsState()

    val result by viewModel.stagingResult.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Selettore Tipo di Tumore
        GlassCard {
            SectionHeader(Icons.Default.Info, stringResource(Res.string.label_tumor_type))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModernChip(
                    selected = tipoTumore == TipoTumore.MELANOMA,
                    onClick = { viewModel.tipoTumoreInput.value = TipoTumore.MELANOMA },
                    label = stringResource(Res.string.label_melanoma),
                    modifier = Modifier.weight(1f)
                )
                ModernChip(
                    selected = tipoTumore == TipoTumore.SCC_TESTA_COLLO,
                    onClick = { viewModel.tipoTumoreInput.value = TipoTumore.SCC_TESTA_COLLO },
                    label = stringResource(Res.string.label_cscc),
                    modifier = Modifier.weight(1.3f)
                )
            }
        }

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

            AnimatedContent(
                targetState = tipoTumore,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(220, delayMillis = 90)) +
                            scaleIn(initialScale = 0.92f, animationSpec = tween(220, delayMillis = 90)))
                        .togetherWith(fadeOut(animationSpec = tween(90)))
                },
                label = "TumorTypeT"
            ) { targetType ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (targetType == TipoTumore.MELANOMA) {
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
                    } else {
                        ModernTextField(
                            value = dimensioneScc,
                            onValueChange = { viewModel.dimensioneSccInput.value = it },
                            label = stringResource(Res.string.label_max_dimension),
                            keyboardType = KeyboardType.Decimal
                        )
                        ModernCheckbox(
                            checked = invasioneProfonda,
                            onCheckedChange = { viewModel.invasioneProfondaInput.value = it },
                            label = stringResource(Res.string.label_deep_invasion)
                        )
                        ModernCheckbox(
                            checked = invasionePerineurale,
                            onCheckedChange = { viewModel.invasionePerineuraleInput.value = it },
                            label = stringResource(Res.string.label_perineural_invasion)
                        )
                        ModernCheckbox(
                            checked = erosioneOsseaLieve,
                            onCheckedChange = { viewModel.erosioneOsseaLieveInput.value = it },
                            label = stringResource(Res.string.label_minor_bone_erosion)
                        )
                        ModernCheckbox(
                            checked = invasioneOsseaCorticale,
                            onCheckedChange = { viewModel.invasioneOsseaCorticaleInput.value = it },
                            label = stringResource(Res.string.label_cortical_invasion)
                        )
                        ModernCheckbox(
                            checked = invasioneBaseCranica,
                            onCheckedChange = { viewModel.invasioneBaseCranicaInput.value = it },
                            label = stringResource(Res.string.label_skull_base_invasion)
                        )
                    }
                }
            }
        }

        // Sezione N
        GlassCard {
            SectionHeader(Icons.AutoMirrored.Filled.List, stringResource(Res.string.title_nodal_parameters))

            ModernTextField(
                value = linfonodi,
                onValueChange = { viewModel.linfonodiInput.value = it },
                label = stringResource(Res.string.label_nodes_count),
                keyboardType = KeyboardType.Number
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModernChip(
                    selected = rilevazione == RilevazioneLinfonodi.PATOLOGICA,
                    onClick = { viewModel.rilevazioneInput.value = RilevazioneLinfonodi.PATOLOGICA },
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

            AnimatedContent(
                targetState = tipoTumore,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(220, delayMillis = 90)) +
                            scaleIn(initialScale = 0.92f, animationSpec = tween(220, delayMillis = 90)))
                        .togetherWith(fadeOut(animationSpec = tween(90)))
                },
                label = "TumorTypeN"
            ) { targetType ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (targetType == TipoTumore.MELANOMA) {
                        ModernCheckbox(
                            checked = inTransit,
                            onCheckedChange = { viewModel.inTransitInput.value = it },
                            label = stringResource(Res.string.label_in_transit)
                        )
                    } else {
                        ModernTextField(
                            value = diametroLinfonodo,
                            onValueChange = { viewModel.diametroLinfonodoInput.value = it },
                            label = stringResource(Res.string.label_nodal_diameter),
                            keyboardType = KeyboardType.Decimal
                        )
                        Text(
                            stringResource(Res.string.label_nodal_side),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ModernChip(
                                selected = latoLinfonodi == LatoLinfonodi.IPSILATERALE,
                                onClick = { viewModel.latoLinfonodiInput.value = LatoLinfonodi.IPSILATERALE },
                                label = stringResource(Res.string.label_ipsilateral),
                                modifier = Modifier.weight(1f)
                            )
                            ModernChip(
                                selected = latoLinfonodi == LatoLinfonodi.BILATERALE_CONTROLATERALE,
                                onClick = {
                                    viewModel.latoLinfonodiInput.value =
                                        LatoLinfonodi.BILATERALE_CONTROLATERALE
                                },
                                label = stringResource(Res.string.label_bilateral_contralateral),
                                modifier = Modifier.weight(1.5f)
                            )
                        }
                        ModernCheckbox(
                            checked = estensioneExtracapsulare,
                            onCheckedChange = { viewModel.estensioneExtracapsulareInput.value = it },
                            label = stringResource(Res.string.label_extracapsular_extension)
                        )
                    }
                }
            }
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

                AnimatedVisibility(
                    visible = metastasiDistanza && tipoTumore == TipoTumore.MELANOMA,
                    enter = fadeIn(tween(200)) + expandVertically(tween(300)),
                    exit = fadeOut(tween(200)) + shrinkVertically(tween(300))
                ) {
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

        // Pulsanti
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

            AnimatedVisibility(
                visible = result != null,
                enter = fadeIn(tween(300)) + expandVertically(tween(400)) + slideInVertically(tween(400)) { it / 2 },
                exit = fadeOut(tween(200)) + shrinkVertically(tween(300))
            ) {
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
                                        listOf(Color(0xFF351C59), Color(0xFF421024))
                                    ),
                                    RoundedCornerShape(30.dp)
                                ),
                            shape = RoundedCornerShape(30.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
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

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(Res.string.title_explanation),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                val explanationKeys = (res.explanationKeysT + res.explanationKeysN + res.explanationKeysM)
                if (explanationKeys.isNotEmpty()) {
                    explanationKeys.forEach { key ->
                        val stringRes = ResResolver.resolve(key)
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

fun SedeMetastasi.toResId(): StringResource = when (this) {
    SedeMetastasi.CUTE_LONTANA -> Res.string.site_skin
    SedeMetastasi.POLMONE -> Res.string.site_lung
    SedeMetastasi.VISCERALE -> Res.string.site_visceral
    SedeMetastasi.SNC -> Res.string.site_snc
}