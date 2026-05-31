package it.uninsubria.melanomatnm.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.uninsubria.melanomatnm.R
import it.uninsubria.melanomatnm.model.Patient
import it.uninsubria.melanomatnm.model.ResResolver
import it.uninsubria.melanomatnm.ui.components.GlassCard
import it.uninsubria.melanomatnm.viewmodel.MelanomaViewModel
import java.text.SimpleDateFormat

@Composable
fun PatientHistoryScreen(viewModel: MelanomaViewModel, patient: Patient) {
    val dateFormat =
        SimpleDateFormat(stringResource(R.string.date_format), LocalLocale.current.platformLocale)
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Text(
                stringResource(R.string.label_clinical_history),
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
                        val stageLabel = record.result.stadioComplessivoKey?.let { ResResolver.resolve(it) }?.let { stringResource(it) }
                            ?: record.result.stadioComplessivo
                            ?: stringResource(R.string.label_not_available)

                        Text(
                            stageLabel,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            stringResource(
                                R.string.label_tnm,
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
                        dateFormat.format(record.timestamp),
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
                            stringResource(R.string.btn_load),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
