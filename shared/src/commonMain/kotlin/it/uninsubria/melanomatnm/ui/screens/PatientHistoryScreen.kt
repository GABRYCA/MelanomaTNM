package it.uninsubria.melanomatnm.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.uninsubria.melanomatnm.model.Patient
import it.uninsubria.melanomatnm.model.ResResolver
import it.uninsubria.melanomatnm.model.TipoTumore
import it.uninsubria.melanomatnm.ui.components.GlassCard
import it.uninsubria.melanomatnm.utils.PlatformDateFormatter
import it.uninsubria.melanomatnm.viewmodel.MelanomaViewModel
import melanomatnm.shared.generated.resources.Res
import melanomatnm.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun PatientHistoryScreen(viewModel: MelanomaViewModel, patient: Patient) {

    val pattern = stringResource(Res.string.date_time_format)

    val dateFormatter = remember(pattern) {
        PlatformDateFormatter(pattern)
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Text(
                stringResource(Res.string.label_clinical_history),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "${patient.surname} ${patient.name}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        items(patient.history) { record ->
            GlassCard {
                Box(modifier = Modifier.fillMaxWidth()) {
                    IconButton(
                        onClick = { viewModel.deleteRecord(patient, record) },
                        modifier = Modifier
                            .size(24.dp)
                            .align(Alignment.TopEnd)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Column(modifier = Modifier.padding(top = 0.dp)) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Text(
                                text = if (record.input.tipoTumore == TipoTumore.MELANOMA)
                                    stringResource(Res.string.label_melanoma)
                                else stringResource(Res.string.label_cscc),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }

                        val stageLabel = record.result.stadioComplessivoKey?.let { ResResolver.resolve(it) }?.let { stringResource(it) }
                            ?: record.result.stadioComplessivo
                            ?: stringResource(Res.string.label_not_available)

                        Text(
                            stageLabel,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            stringResource(
                                Res.string.label_tnm,
                                record.result.categoriaT,
                                record.result.categoriaN,
                                record.result.categoriaM
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        dateFormatter.format(record.timestamp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = { viewModel.loadRecord(record, patient) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(
                                alpha = 0.1f
                            )
                        ),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        )
                    ) {
                        Text(
                            stringResource(Res.string.btn_load),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}