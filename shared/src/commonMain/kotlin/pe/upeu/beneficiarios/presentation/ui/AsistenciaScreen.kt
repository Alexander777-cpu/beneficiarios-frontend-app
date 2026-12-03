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
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.Surface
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
import pe.upeu.beneficiarios.presentation.theme.VerdeEsmeralda
import pe.upeu.beneficiarios.presentation.viewmodel.AsistenciaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsistenciaScreen(viewModel: AsistenciaViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    var expandirMenuTaller by remember { mutableStateOf(false) }
    var mostrarDatePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()

    fun convertirMillisAFecha(millis: Long): String {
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

    if (mostrarDatePicker) {
        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val fechaStr = convertirMillisAFecha(millis)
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
            isRefreshing = false,
            onRefresh = { viewModel.cargarPlanilla() },
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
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
                        } else "-- Seleccionar Taller --"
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
                            text = { Text("-- Seleccionar Taller --", fontSize = 12.sp) },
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
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = VerdeEsmeralda.copy(alpha = 0.15f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            color = VerdeEsmeralda,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // LISTA DE ASISTENCIAS FILTRADAS POR EL BUSCADOR (SI LO HAY)
                if (uiState.tallerSeleccionado == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Selecciona un taller para cargar los beneficiarios y registrar asistencia", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                    }
                } else if (uiState.planilla.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No hay beneficiarios matriculados en este taller", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    var busquedaPlanilla by remember { mutableStateOf("") }
                    
                    OutlinedTextField(
                        value = busquedaPlanilla,
                        onValueChange = { busquedaPlanilla = it },
                        label = { Text("Buscar por nombre o apellido...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    val planillaFiltrada = uiState.planilla.filter {
                        busquedaPlanilla.isBlank() || 
                        it.nombres.contains(busquedaPlanilla, ignoreCase = true) || 
                        it.apellidos.contains(busquedaPlanilla, ignoreCase = true)
                    }

                    if (planillaFiltrada.isEmpty()) {
                         Box(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No se encontraron resultados en la planilla", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(planillaFiltrada, key = { it.beneficiarioId }) { item ->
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
