package pe.upeu.beneficiarios.presentation.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.upeu.beneficiarios.domain.model.AsistenciaItem
import pe.upeu.beneficiarios.presentation.theme.AzulMarinoUpeu
import pe.upeu.beneficiarios.presentation.theme.DoradoUpeu
import pe.upeu.beneficiarios.presentation.theme.RojoCarmesi
import pe.upeu.beneficiarios.presentation.theme.VerdeEsmeralda
import pe.upeu.beneficiarios.presentation.viewmodel.AsistenciaViewModel

@Composable
fun AsistenciaScreen(viewModel: AsistenciaViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    var expandirMenuTaller by remember { mutableStateOf(false) }
    var mostrarReporteConsolidado by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (uiState.planilla.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { viewModel.guardarAsistencia() },
                    containerColor = VerdeEsmeralda,
                    contentColor = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Guardar", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            // ACCIONES SUPERIORES (Ver Reporte A ANCHO COMPLETO)
            Button(
                onClick = { mostrarReporteConsolidado = true },
                colors = ButtonDefaults.buttonColors(containerColor = DoradoUpeu),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Assessment, contentDescription = null, tint = AzulMarinoUpeu, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Ver Reporte Consolidado", color = AzulMarinoUpeu, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // CONTROLES DE FECHA Y TALLER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = uiState.fecha,
                    onValueChange = { viewModel.actualizarFecha(it) },
                    label = { Text("Fecha (dd/mm/aaaa)") },
                    leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                Button(
                    onClick = { viewModel.cargarPlanilla() },
                    colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Cargar", fontSize = 11.sp, maxLines = 1, softWrap = false)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Asignación de Proyecto / Taller *:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { expandirMenuTaller = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val t = uiState.tallerSeleccionado
                    val tallerTexto = if (t != null) {
                        "${t.nombre} - ${t.proyectoNombre ?: "Proyecto"} (${t.facultadNombre ?: "Facultad"})"
                    } else "Seleccione Taller..."
                    Text(
                        text = tallerTexto,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                DropdownMenu(
                    expanded = expandirMenuTaller,
                    onDismissRequest = { expandirMenuTaller = false }
                ) {
                    uiState.talleres.forEach { taller ->
                        DropdownMenuItem(
                            text = { Text("${taller.nombre} - ${taller.proyectoNombre ?: "Proyecto"} (${taller.facultadNombre ?: "Facultad"})", fontSize = 12.sp) },
                            onClick = {
                                viewModel.seleccionarTaller(taller)
                                expandirMenuTaller = false
                            }
                        )
                    }
                }
            }

            uiState.mensaje?.let { msg ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = msg, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (uiState.cargando) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AzulMarinoUpeu)
                }
            } else if (uiState.planilla.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay beneficiarios cargados para este taller", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.planilla, key = { it.beneficiarioId }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${item.nombres} ${item.apellidos}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Presencia de Hoy:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Checkbox(
                                            checked = item.asistio,
                                            onCheckedChange = { viewModel.toggleAsistencia(item.beneficiarioId) },
                                            colors = CheckboxDefaults.colors(checkedColor = VerdeEsmeralda)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = "Taller: ${item.tallerNombre ?: "N/A"} | Proyecto: ${item.proyectoNombre ?: "N/A"} (${item.facultadNombre ?: "UPeU"})",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = "Total Asistencias Acumuladas: ${item.totalAsistenciasHistoricas}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VerdeEsmeralda
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarReporteConsolidado) {
        DialogoReporteConsolidadoAsistencia(
            planilla = uiState.planilla,
            onDismiss = { mostrarReporteConsolidado = false }
        )
    }
}

@Composable
fun DialogoReporteConsolidadoAsistencia(
    planilla: List<AsistenciaItem>,
    onDismiss: () -> Unit
) {
    var filtroBusqueda by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reporte Consolidado de Asistencias", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(onClick = { }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.TableChart, contentDescription = null, tint = VerdeEsmeralda, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Excel", fontSize = 10.sp, color = VerdeEsmeralda, maxLines = 1, softWrap = false)
                    }
                    OutlinedButton(onClick = { }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = RojoCarmesi, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("PDF", fontSize = 10.sp, color = RojoCarmesi, maxLines = 1, softWrap = false)
                    }
                    Button(
                        onClick = { filtroBusqueda = "" },
                        colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Limpiar", fontSize = 10.sp, maxLines = 1, softWrap = false)
                    }
                }

                OutlinedTextField(
                    value = filtroBusqueda,
                    onValueChange = { filtroBusqueda = it },
                    label = { Text("Filtrar por participante...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(
                        planilla.filter {
                            filtroBusqueda.isBlank() ||
                                    it.nombres.contains(filtroBusqueda, ignoreCase = true) ||
                                    it.apellidos.contains(filtroBusqueda, ignoreCase = true) ||
                                    (it.tallerNombre?.contains(filtroBusqueda, ignoreCase = true) == true)
                        },
                        key = { it.beneficiarioId }
                    ) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${item.nombres} ${item.apellidos}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Tipo: ${item.tipoBeneficiario} | Taller: ${item.tallerNombre ?: "N/A"}", fontSize = 11.sp)
                                Text("Proyecto: ${item.proyectoNombre ?: "N/A"} (${item.facultadNombre ?: "N/A"})", fontSize = 11.sp)
                                Text("Total Asistencias Acumuladas: ${item.totalAsistenciasHistoricas}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = VerdeEsmeralda)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu)) {
                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Salir", maxLines = 1, softWrap = false)
            }
        }
    )
}
