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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import org.koin.compose.koinInject
import pe.upeu.beneficiarios.domain.model.Facultad
import pe.upeu.beneficiarios.domain.model.Proyecto
import pe.upeu.beneficiarios.domain.model.Sesion
import pe.upeu.beneficiarios.domain.repository.CompartidorCertificado
import pe.upeu.beneficiarios.presentation.theme.AmbarSuave
import pe.upeu.beneficiarios.presentation.theme.AzulMarinoUpeu
import pe.upeu.beneficiarios.presentation.theme.CianAzul
import pe.upeu.beneficiarios.presentation.theme.RojoCarmesi
import pe.upeu.beneficiarios.presentation.theme.VerdeEsmeralda
import pe.upeu.beneficiarios.presentation.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProyectosScreen(
    adminViewModel: AdminViewModel,
    sesion: Sesion?,
    filtroFacultadId: Long? = null,
    onNavegarATalleres: (Long?) -> Unit
) {
    val uiState by adminViewModel.uiState.collectAsState()
    val compartidor: CompartidorCertificado = koinInject()
    var busqueda by remember { mutableStateOf("") }

    var mostrarFormProyecto by remember { mutableStateOf(false) }
    var proyectoEdicion by remember { mutableStateOf<Proyecto?>(null) }
    var mostrarConfirmarVaciar by remember { mutableStateOf(false) }

    val esSuperAdmin = sesion?.esSuperAdmin == true

    PullToRefreshBox(
        isRefreshing = uiState.cargando,
        onRefresh = { adminViewModel.cargarDashboard() },
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            // ACCIONES SUPERIORES (Excel, PDF, Vaciar Todo, + Nuevo Proyecto)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        val cabeceras = listOf("ID", "Nombre del Proyecto", "Facultad Perteneciente")
                        val filas = uiState.proyectos.map { listOf("${it.id}", it.nombre, it.facultadNombre ?: "UPeU") }
                        compartidor.exportarExcelCsv("Proyectos", cabeceras, filas)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VerdeEsmeralda),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.TableChart, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Excel", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }

                Button(
                    onClick = {
                        val cabeceras = listOf("ID", "Nombre del Proyecto", "Facultad Perteneciente")
                        val filas = uiState.proyectos.map { listOf("${it.id}", it.nombre, it.facultadNombre ?: "UPeU") }
                        compartidor.exportarPdfTabla("Proyectos", cabeceras, filas)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RojoCarmesi),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("PDF", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }

                if (esSuperAdmin) {
                    Button(
                        onClick = { mostrarConfirmarVaciar = true },
                        colors = ButtonDefaults.buttonColors(containerColor = RojoCarmesi),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Vaciar", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }

                    Button(
                        onClick = {
                            proyectoEdicion = null
                            mostrarFormProyecto = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Nuevo", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // BUSCADOR
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar proyecto...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            val listaFiltrada = uiState.proyectos.filter { proy ->
                val coincideFacultad = filtroFacultadId == null || proy.facultadId == filtroFacultadId
                val coincideBusqueda = busqueda.isBlank() || proy.nombre.contains(busqueda, ignoreCase = true)
                coincideFacultad && coincideBusqueda
            }

            if (listaFiltrada.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay proyectos registrados en el sistema",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(listaFiltrada, key = { it.id }) { proy ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = proy.nombre,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = "Facultad: ${proy.facultadNombre ?: "UPeU"}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = { onNavegarATalleres(proy.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CianAzul),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(Icons.Default.Group, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (esSuperAdmin) "Talleres" else "Ver Talleres", fontSize = 11.sp, maxLines = 1, softWrap = false)
                                    }

                                    if (esSuperAdmin) {
                                        Spacer(modifier = Modifier.width(6.dp))

                                        Button(
                                            onClick = {
                                                proyectoEdicion = proy
                                                mostrarFormProyecto = true
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = AmbarSuave),
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Editar", fontSize = 11.sp, maxLines = 1, softWrap = false)
                                        }

                                        Spacer(modifier = Modifier.width(6.dp))

                                        Button(
                                            onClick = { adminViewModel.eliminarProyecto(proy.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = RojoCarmesi),
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Eliminar", fontSize = 11.sp, maxLines = 1, softWrap = false)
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

    if (mostrarFormProyecto) {
        DialogoProyectoForm(
            proyectoInicial = proyectoEdicion,
            facultades = uiState.facultades,
            onDismiss = { mostrarFormProyecto = false },
            onGuardar = { proy ->
                adminViewModel.guardarProyecto(proy)
                mostrarFormProyecto = false
            }
        )
    }

    if (mostrarConfirmarVaciar) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmarVaciar = false },
            title = { Text("Vaciar Proyectos", fontWeight = FontWeight.Bold, color = RojoCarmesi) },
            text = { Text("¿Desea eliminar todos los proyectos del sistema?") },
            confirmButton = {
                Button(
                    onClick = { mostrarConfirmarVaciar = false },
                    colors = ButtonDefaults.buttonColors(containerColor = RojoCarmesi)
                ) {
                    Text("Vaciar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmarVaciar = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun DialogoProyectoForm(
    proyectoInicial: Proyecto?,
    facultades: List<Facultad>,
    onDismiss: () -> Unit,
    onGuardar: (Proyecto) -> Unit
) {
    var nombre by remember { mutableStateOf(proyectoInicial?.nombre ?: "") }
    var facultadSeleccionada by remember {
        mutableStateOf(facultades.find { it.id == proyectoInicial?.facultadId } ?: facultades.firstOrNull())
    }
    var expandirFacultadMenu by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (proyectoInicial == null) "Nuevo Proyecto" else "Editar Proyecto", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del Proyecto *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text("Facultad Perteneciente *:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expandirFacultadMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = facultadSeleccionada?.nombre ?: "Seleccionar Facultad Perteneciente...",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    DropdownMenu(
                        expanded = expandirFacultadMenu,
                        onDismissRequest = { expandirFacultadMenu = false }
                    ) {
                        facultades.forEach { fac ->
                            DropdownMenuItem(
                                text = { Text(fac.nombre, fontSize = 12.sp) },
                                onClick = {
                                    facultadSeleccionada = fac
                                    expandirFacultadMenu = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onGuardar(
                        Proyecto(
                            id = proyectoInicial?.id ?: 0L,
                            nombre = nombre.trim(),
                            facultadId = facultadSeleccionada?.id,
                            facultadNombre = facultadSeleccionada?.nombre
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu),
                enabled = nombre.isNotBlank() && facultadSeleccionada != null
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (proyectoInicial == null) "Guardar" else "Actualizar", maxLines = 1, softWrap = false)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Salir", maxLines = 1, softWrap = false)
            }
        }
    )
}
