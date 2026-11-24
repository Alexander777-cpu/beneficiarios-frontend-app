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
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.upeu.beneficiarios.domain.model.Sesion
import pe.upeu.beneficiarios.domain.model.TallerAsignado
import pe.upeu.beneficiarios.presentation.theme.AmbarSuave
import pe.upeu.beneficiarios.presentation.theme.AzulMarinoUpeu
import pe.upeu.beneficiarios.presentation.theme.CianAzul
import pe.upeu.beneficiarios.presentation.theme.RojoCarmesi
import pe.upeu.beneficiarios.presentation.theme.VerdeEsmeralda
import pe.upeu.beneficiarios.presentation.viewmodel.AdminViewModel

@Composable
fun TalleresScreen(
    adminViewModel: AdminViewModel,
    sesion: Sesion?,
    filtroProyectoId: Long? = null,
    onNavegarABeneficiarios: (Long?) -> Unit
) {
    val uiState by adminViewModel.uiState.collectAsState()
    var busqueda by remember { mutableStateOf("") }

    var mostrarFormTaller by remember { mutableStateOf(false) }
    var tallerEdicion by remember { mutableStateOf<TallerAsignado?>(null) }
    var mostrarConfirmarVaciar by remember { mutableStateOf(false) }

    val esSuperAdmin = sesion?.esSuperAdmin == true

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
            // ACCIONES SUPERIORES (Excel, PDF, Vaciar Todo, + Nuevo Taller)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { /* Excel */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.TableChart, contentDescription = null, tint = VerdeEsmeralda, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Excel", fontSize = 10.sp, color = VerdeEsmeralda, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }

                OutlinedButton(
                    onClick = { /* PDF */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = RojoCarmesi, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("PDF", fontSize = 10.sp, color = RojoCarmesi, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }

                if (esSuperAdmin) {
                    Button(
                        onClick = { mostrarConfirmarVaciar = true },
                        colors = ButtonDefaults.buttonColors(containerColor = RojoCarmesi),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Vaciar", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }

                    Button(
                        onClick = {
                            tallerEdicion = null
                            mostrarFormTaller = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Nuevo", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // BUSCADOR
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar taller...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.cargando) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AzulMarinoUpeu)
                }
            } else {
                val listaFiltrada = uiState.talleres.filter { tal ->
                    val coincideProyecto = filtroProyectoId == null || tal.proyectoId == filtroProyectoId
                    val coincideBusqueda = busqueda.isBlank() || tal.nombre.contains(busqueda, ignoreCase = true)
                    coincideProyecto && coincideBusqueda
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(listaFiltrada, key = { it.id }) { tal ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // LÍNEA 1: NOMBRE DEL TALLER
                                Text(
                                    text = tal.nombre,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                // LÍNEA 2: PROYECTO
                                Text(
                                    text = "Proyecto: ${tal.proyectoNombre ?: "UPeU"}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                // LÍNEA 3: CHIP FACULTAD
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = "Facultad: ${tal.facultadNombre ?: "UPeU"}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // LÍNEA 4: ACCIONES
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = { onNavegarABeneficiarios(tal.proyectoTallerId) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CianAzul),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (esSuperAdmin) "Beneficiarios" else "Ver Beneficiarios", fontSize = 11.sp, maxLines = 1, softWrap = false)
                                    }

                                    if (esSuperAdmin) {
                                        Spacer(modifier = Modifier.width(6.dp))

                                        Button(
                                            onClick = {
                                                tallerEdicion = tal
                                                mostrarFormTaller = true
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
                                            onClick = { adminViewModel.eliminarTaller(tal.id) },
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

    if (mostrarFormTaller) {
        DialogoTallerForm(
            tallerInicial = tallerEdicion,
            onDismiss = { mostrarFormTaller = false },
            onGuardar = { tal ->
                adminViewModel.guardarTaller(tal)
                mostrarFormTaller = false
            }
        )
    }

    if (mostrarConfirmarVaciar) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmarVaciar = false },
            title = { Text("Vaciar Talleres", fontWeight = FontWeight.Bold, color = RojoCarmesi) },
            text = { Text("¿Desea eliminar todos los talleres del sistema?") },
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
fun DialogoTallerForm(
    tallerInicial: TallerAsignado?,
    onDismiss: () -> Unit,
    onGuardar: (TallerAsignado) -> Unit
) {
    var nombre by remember { mutableStateOf(tallerInicial?.nombre ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (tallerInicial == null) "Nuevo Taller" else "Editar Taller", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
        text = {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del Taller") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onGuardar(
                        TallerAsignado(
                            id = tallerInicial?.id ?: 0L,
                            proyectoTallerId = tallerInicial?.proyectoTallerId ?: 0L,
                            nombre = nombre.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Guardar", maxLines = 1, softWrap = false)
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
