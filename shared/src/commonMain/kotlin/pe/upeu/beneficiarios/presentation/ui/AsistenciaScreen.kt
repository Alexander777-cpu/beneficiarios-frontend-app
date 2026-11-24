package pe.upeu.beneficiarios.presentation.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDatePickerState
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsistenciaScreen(viewModel: AsistenciaViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    var expandirMenuTaller by remember { mutableStateOf(false) }
    var mostrarReporteConsolidado by remember { mutableStateOf(false) }
    var mostrarDatePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()

    if (mostrarDatePicker) {
        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val fechaStr = millisToDateString(millis)
                        viewModel.actualizarFecha(fechaStr)
                    }
                    mostrarDatePicker = false
                }) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PullToRefreshBox(
            isRefreshing = uiState.cargando,
            onRefresh = { viewModel.cargarPlanilla() },
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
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

                // CONTROLES DE FECHA (CON DATEPICKER INTERACTIVO) Y TALLER
                OutlinedTextField(
                    value = uiState.fecha,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Fecha (dd/mm/aaaa) *") },
                    leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { mostrarDatePicker = true }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Elegir Fecha")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { mostrarDatePicker = true },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Asignación de Proyecto / Taller *:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expandirMenuTaller = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val t = uiState.tallerSeleccionado
                        val tallerTexto = if (t != null) {
                            "${t.nombre} - ${t.proyectoNombre ?: "Proyecto"} (${t.facultadNombre ?: "Facultad"})"
                        } else "-- Todos los Talleres --"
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
                        DropdownMenuItem(
                            text = { Text("-- Todos los Talleres --", fontSize = 12.sp) },
                            onClick = {
                                viewModel.seleccionarTaller(null)
                                expandirMenuTaller = false
                            }
                        )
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

                if (uiState.planilla.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No hay beneficiarios matriculados en este taller", color = MaterialTheme.colorScheme.onSurfaceVariant)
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

        if (uiState.planilla.isNotEmpty()) {
            FloatingActionButton(
                onClick = { viewModel.guardarAsistencia() },
                containerColor = VerdeEsmeralda,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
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

    if (mostrarReporteConsolidado) {
        DialogoReporteConsolidadoAsistencia(
            planilla = uiState.planilla,
            onDismiss = { mostrarReporteConsolidado = false }
        )
    }
}

private fun millisToDateString(millis: Long): String {
    val totalSecs = millis / 1000
    val days = (totalSecs / 86400).toInt()
    var year = 1970
    var remainingDays = days
    while (true) {
        val daysInYear = if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 366 else 365
        if (remainingDays >= daysInYear) {
            remainingDays -= daysInYear
            year++
        } else break
    }
    val daysInMonths = if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) {
        intArrayOf(31, 29, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
    } else {
        intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
    }
    var month = 0
    while (month < 12) {
        if (remainingDays >= daysInMonths[month]) {
            remainingDays -= daysInMonths[month]
            month++
        } else break
    }
    month += 1
    val day = remainingDays + 1

    val mStr = if (month < 10) "0$month" else "$month"
    val dStr = if (day < 10) "0$day" else "$day"
    return "$year-$mStr-$dStr"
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
                    Button(
                        onClick = { },
                        colors = ButtonDefaults.buttonColors(containerColor = VerdeEsmeralda),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.TableChart, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Excel", fontSize = 10.sp, color = Color.White, maxLines = 1, softWrap = false)
                    }
                    Button(
                        onClick = { },
                        colors = ButtonDefaults.buttonColors(containerColor = RojoCarmesi),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("PDF", fontSize = 10.sp, color = Color.White, maxLines = 1, softWrap = false)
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
