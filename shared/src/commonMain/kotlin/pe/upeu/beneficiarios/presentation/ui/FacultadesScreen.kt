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
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.upeu.beneficiarios.domain.model.Facultad
import pe.upeu.beneficiarios.presentation.theme.AmbarSuave
import pe.upeu.beneficiarios.presentation.theme.AzulMarinoUpeu
import pe.upeu.beneficiarios.presentation.theme.CianAzul
import pe.upeu.beneficiarios.presentation.theme.RojoCarmesi
import pe.upeu.beneficiarios.presentation.viewmodel.AdminViewModel

@Composable
fun FacultadesScreen(
    adminViewModel: AdminViewModel,
    onNavegarAProyectos: (Long?) -> Unit
) {
    val uiState by adminViewModel.uiState.collectAsState()
    var busqueda by remember { mutableStateOf("") }

    var mostrarFormFacultad by remember { mutableStateOf(false) }
    var facultadEdicion by remember { mutableStateOf<Facultad?>(null) }
    var mostrarConfirmarVaciar by remember { mutableStateOf(false) }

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
            // ACCIONES SUPERIORES (+ Nueva Facultad, Vaciar Todo)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        facultadEdicion = null
                        mostrarFormFacultad = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+ Nueva Facultad", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }

                Button(
                    onClick = { mostrarConfirmarVaciar = true },
                    colors = ButtonDefaults.buttonColors(containerColor = RojoCarmesi),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Vaciar Todo", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // BUSCADOR
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar facultad...") },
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
                val listaFiltrada = uiState.facultades.filter { busqueda.isBlank() || it.nombre.contains(busqueda, ignoreCase = true) }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(listaFiltrada, key = { it.id }) { fac ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // LÍNEA 1: NOMBRE COMPLETO EN UNA SOLA LÍNEA
                                Text(
                                    text = fac.nombre,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // LÍNEA 2: FILA DE BOTONES
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = { onNavegarAProyectos(fac.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CianAzul),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Assignment, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Proyectos", fontSize = 11.sp, maxLines = 1, softWrap = false)
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    Button(
                                        onClick = {
                                            facultadEdicion = fac
                                            mostrarFormFacultad = true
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
                                        onClick = { adminViewModel.eliminarFacultad(fac.id) },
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

    if (mostrarFormFacultad) {
        DialogoFacultadForm(
            facultadInicial = facultadEdicion,
            onDismiss = { mostrarFormFacultad = false },
            onGuardar = { fac ->
                adminViewModel.guardarFacultad(fac)
                mostrarFormFacultad = false
            }
        )
    }

    if (mostrarConfirmarVaciar) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmarVaciar = false },
            title = { Text("Vaciar Facultades", fontWeight = FontWeight.Bold, color = RojoCarmesi) },
            text = { Text("¿Desea eliminar todas las facultades?") },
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
fun DialogoFacultadForm(
    facultadInicial: Facultad?,
    onDismiss: () -> Unit,
    onGuardar: (Facultad) -> Unit
) {
    var nombre by remember { mutableStateOf(facultadInicial?.nombre ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (facultadInicial == null) "Nueva Facultad" else "Editar Facultad", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
        text = {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre de la Facultad") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        },
        confirmButton = {
            Button(
                onClick = { onGuardar(Facultad(id = facultadInicial?.id ?: 0L, nombre = nombre.trim())) },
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
