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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import pe.upeu.beneficiarios.domain.model.BeneficiarioCertificado
import pe.upeu.beneficiarios.presentation.theme.AmbarSuave
import pe.upeu.beneficiarios.presentation.theme.AzulMarinoUpeu
import pe.upeu.beneficiarios.presentation.theme.RojoCarmesi
import pe.upeu.beneficiarios.presentation.theme.VerdeEsmeralda
import pe.upeu.beneficiarios.presentation.viewmodel.CertificadosViewModel

@Composable
fun CertificadosScreen(viewModel: CertificadosViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    var busqueda by remember { mutableStateOf("") }
    var filtroFacultad by remember { mutableStateOf("Todas las Facultades") }
    var filtroEstado by remember { mutableStateOf("Todos") }
    var plantillaSeleccionada by remember { mutableStateOf("Plantilla 1 - Reconocimiento UPeU") }

    var expandirFacultadesMenu by remember { mutableStateOf(false) }
    var expandirEstadosMenu by remember { mutableStateOf(false) }
    var expandirPlantillaMenu by remember { mutableStateOf(false) }
    var alertaRestriccion by remember { mutableStateOf<BeneficiarioCertificado?>(null) }

    val total = uiState.certificados.size
    val aptos = uiState.certificados.count { it.aptoCertificado }
    val incompletos = total - aptos

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            // INDICADORES KPI SUPERIORES CON ALTO CONTRASTE EN AMBOS TEMAS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Total Registrados", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$total", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = VerdeEsmeralda.copy(alpha = 0.15f)),
                    border = BorderStroke(1.dp, VerdeEsmeralda.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Aptos (≥ 5 asist.)", fontSize = 11.sp, color = VerdeEsmeralda, fontWeight = FontWeight.Bold)
                        Text("$aptos", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = VerdeEsmeralda)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = RojoCarmesi.copy(alpha = 0.15f)),
                    border = BorderStroke(1.dp, RojoCarmesi.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Incompletos (< 5)", fontSize = 11.sp, color = RojoCarmesi, fontWeight = FontWeight.Bold)
                        Text("$incompletos", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = RojoCarmesi)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // CONTROLES DE FILTROS Y PLANTILLA
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Plantilla de Certificado:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expandirPlantillaMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(plantillaSeleccionada, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false)
                    }
                    DropdownMenu(
                        expanded = expandirPlantillaMenu,
                        onDismissRequest = { expandirPlantillaMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Plantilla 1 - Reconocimiento UPeU") },
                            onClick = {
                                plantillaSeleccionada = "Plantilla 1 - Reconocimiento UPeU"
                                expandirPlantillaMenu = false
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    label = { Text("Nombres, apellidos, taller...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { expandirFacultadesMenu = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(filtroFacultad, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false)
                        }
                        DropdownMenu(
                            expanded = expandirFacultadesMenu,
                            onDismissRequest = { expandirFacultadesMenu = false }
                        ) {
                            listOf("Todas las Facultades", "FCS", "FIA", "FACIHED").forEach { f ->
                                DropdownMenuItem(
                                    text = { Text(f) },
                                    onClick = {
                                        filtroFacultad = f
                                        expandirFacultadesMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { expandirEstadosMenu = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(filtroEstado, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false)
                        }
                        DropdownMenu(
                            expanded = expandirEstadosMenu,
                            onDismissRequest = { expandirEstadosMenu = false }
                        ) {
                            listOf("Todos", "Aptos", "Bloqueados").forEach { e ->
                                DropdownMenuItem(
                                    text = { Text(e) },
                                    onClick = {
                                        filtroEstado = e
                                        expandirEstadosMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            busqueda = ""
                            filtroFacultad = "Todas las Facultades"
                            filtroEstado = "Todos"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Limpiar", fontSize = 10.sp, maxLines = 1, softWrap = false)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            uiState.errorMensaje?.let { err ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(10.dp),
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (uiState.cargando) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AzulMarinoUpeu)
                }
            } else if (uiState.certificados.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No se encontraron registros para emisión de certificados", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                val listaFiltrada = uiState.certificados.filter { item ->
                    val coincideBusqueda = busqueda.isBlank() ||
                            item.nombres.contains(busqueda, ignoreCase = true) ||
                            item.apellidoPaterno.contains(busqueda, ignoreCase = true) ||
                            item.apellidoMaterno.contains(busqueda, ignoreCase = true) ||
                            (item.tallerNombre?.contains(busqueda, ignoreCase = true) == true)

                    val coincideFacultad = filtroFacultad == "Todas las Facultades" ||
                            (item.facultadNombre?.equals(filtroFacultad, ignoreCase = true) == true)

                    val coincideEstado = when (filtroEstado) {
                        "Aptos" -> item.aptoCertificado
                        "Bloqueados" -> !item.aptoCertificado
                        else -> true
                    }

                    coincideBusqueda && coincideFacultad && coincideEstado
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(listaFiltrada, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // LÍNEA 1: NOMBRE COMPLETO EN COLOR PRIMARIO
                                Text(
                                    text = "${item.nombres} ${item.apellidoPaterno} ${item.apellidoMaterno}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                // LÍNEA 2: TALLER Y PROYECTO
                                Text(
                                    text = "Taller: ${item.tallerNombre ?: "Asignado"} | Proyecto: ${item.proyectoNombre ?: "UPeU"}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                // LÍNEA 3: BADGE FACULTAD Y CONTADOR ASISTENCIAS
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    item.facultadNombre?.let { fac ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                        ) {
                                            Text(
                                                text = fac,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Asistencias: ", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                        Text(
                                            text = "${item.totalAsistencias} / 5",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (item.aptoCertificado) VerdeEsmeralda else RojoCarmesi
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // LÍNEA 4: ACCIÓN EMITIR O BLOQUEADO
                                if (item.aptoCertificado) {
                                    Button(
                                        onClick = { viewModel.emitirCertificado(item.id) },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = VerdeEsmeralda)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Emitir Certificado", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = { alertaRestriccion = item },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray.copy(alpha = 0.3f))
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Bloqueado (${item.totalAsistencias}/5)", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    uiState.certificadoEmitido?.let { cert ->
        AlertDialog(
            onDismissRequest = { viewModel.limpiarEmitido() },
            icon = { Icon(Icons.Default.Verified, contentDescription = null, tint = VerdeEsmeralda, modifier = Modifier.size(48.dp)) },
            title = { Text("Certificado Emitido con Éxito", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
            text = {
                Column {
                    Text("Se ha generado la constancia A4 para:")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${cert.nombres} ${cert.apellidoPaterno} ${cert.apellidoMaterno}", fontWeight = FontWeight.Bold)
                    Text("Taller: ${cert.tallerNombre ?: "Asignado"}")
                    Text("Asistencias acumuladas: ${cert.totalAsistencias}")
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.compartirCertificado(cert) },
                    colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Compartir", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.limpiarEmitido() }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Salir", maxLines = 1, softWrap = false)
                    }
                }
            }
        )
    }

    // ALERTA RESTRICCIÓN BARRERA MINIMA 5 ASISTENCIAS
    alertaRestriccion?.let { cert ->
        AlertDialog(
            onDismissRequest = { alertaRestriccion = null },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = AmbarSuave, modifier = Modifier.size(40.dp)) },
            title = { Text("Requisito de Asistencias", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
            text = {
                Text(
                    text = "El participante ${cert.nombres} ${cert.apellidoPaterno} tiene ${cert.totalAsistencias}/5 asistencias. Requiere un mínimo de 5 asistencias para emitir el certificado.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = { alertaRestriccion = null },
                    colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu)
                ) {
                    Text("Entendido", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
