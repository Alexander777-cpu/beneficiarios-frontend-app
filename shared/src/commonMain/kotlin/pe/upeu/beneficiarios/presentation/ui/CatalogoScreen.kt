package pe.upeu.beneficiarios.presentation.ui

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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import pe.upeu.beneficiarios.domain.model.Facultad
import pe.upeu.beneficiarios.domain.model.Proyecto
import pe.upeu.beneficiarios.domain.model.Sesion
import pe.upeu.beneficiarios.domain.model.TallerAsignado
import pe.upeu.beneficiarios.presentation.theme.AmbarEdicion
import pe.upeu.beneficiarios.presentation.theme.AzulMarinoUpeu
import pe.upeu.beneficiarios.presentation.theme.DoradoUpeu
import pe.upeu.beneficiarios.presentation.theme.RojoPeligro
import pe.upeu.beneficiarios.presentation.viewmodel.AdminViewModel
import pe.upeu.beneficiarios.presentation.viewmodel.CatalogoViewModel

@Composable
fun CatalogoScreen(
    viewModel: CatalogoViewModel,
    adminViewModel: AdminViewModel? = null,
    sesion: Sesion? = null,
    tabInicial: Int = 0
) {
    val uiState by viewModel.uiState.collectAsState()
    var tabIndex by remember { mutableStateOf(tabInicial) }
    var busqueda by remember { mutableStateOf("") }

    var mostrarFormFacultad by remember { mutableStateOf(false) }
    var facultadEdicion by remember { mutableStateOf<Facultad?>(null) }

    var mostrarFormProyecto by remember { mutableStateOf(false) }
    var proyectoEdicion by remember { mutableStateOf<Proyecto?>(null) }

    var mostrarFormTaller by remember { mutableStateOf(false) }
    var tallerEdicion by remember { mutableStateOf<TallerAsignado?>(null) }

    val esSuperAdmin = sesion?.esSuperAdmin == true

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // HEADER CABECERA
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AzulMarinoUpeu
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalance,
                        contentDescription = null,
                        tint = DoradoUpeu,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Catálogo Institucional",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Facultades, Proyectos y Talleres UPeU",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            TabRow(
                selectedTabIndex = tabIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = AzulMarinoUpeu
            ) {
                if (esSuperAdmin) {
                    Tab(
                        selected = tabIndex == 0,
                        onClick = { tabIndex = 0 },
                        text = { Text("Facultades (${uiState.facultades.size})") }
                    )
                }
                Tab(
                    selected = tabIndex == 1 || (!esSuperAdmin && tabIndex == 0),
                    onClick = { tabIndex = 1 },
                    text = { Text("Proyectos (${uiState.proyectos.size})") }
                )
                Tab(
                    selected = tabIndex == 2,
                    onClick = { tabIndex = 2 },
                    text = { Text("Talleres (${uiState.talleres.size})") }
                )
            }

            // BARRA ACCIONES Y BUSCADOR
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = busqueda,
                        onValueChange = { busqueda = it },
                        label = { Text("Buscar...") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    if (esSuperAdmin) {
                        Button(
                            onClick = {
                                when (tabIndex) {
                                    0 -> { facultadEdicion = null; mostrarFormFacultad = true }
                                    1 -> { proyectoEdicion = null; mostrarFormProyecto = true }
                                    2 -> { tallerEdicion = null; mostrarFormTaller = true }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Nuevo", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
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
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (tabIndex) {
                        0 -> {
                            val facsFiltradas = uiState.facultades.filter { busqueda.isBlank() || it.nombre.contains(busqueda, ignoreCase = true) }
                            items(facsFiltradas, key = { it.id }) { fac ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(fac.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AzulMarinoUpeu)
                                            Surface(shape = RoundedCornerShape(12.dp), color = AzulMarinoUpeu.copy(alpha = 0.12f)) {
                                                Text("FACULTAD", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AzulMarinoUpeu, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                            }
                                        }

                                        if (esSuperAdmin) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                Button(
                                                    onClick = { facultadEdicion = fac; mostrarFormFacultad = true },
                                                    colors = ButtonDefaults.buttonColors(containerColor = AmbarEdicion),
                                                    modifier = Modifier.height(34.dp)
                                                ) {
                                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Editar", fontSize = 11.sp)
                                                }
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Button(
                                                    onClick = { adminViewModel?.eliminarFacultad(fac.id) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = RojoPeligro),
                                                    modifier = Modifier.height(34.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Eliminar", fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        1 -> {
                            val proysFiltrados = uiState.proyectos.filter { busqueda.isBlank() || it.nombre.contains(busqueda, ignoreCase = true) }
                            items(proysFiltrados, key = { it.id }) { proy ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(proy.nombre, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AzulMarinoUpeu, modifier = Modifier.weight(1f))
                                            Surface(shape = RoundedCornerShape(12.dp), color = AzulMarinoUpeu.copy(alpha = 0.12f)) {
                                                Text(proy.facultadNombre ?: "UPeU", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AzulMarinoUpeu, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                            }
                                        }

                                        if (esSuperAdmin) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                Button(
                                                    onClick = { proyectoEdicion = proy; mostrarFormProyecto = true },
                                                    colors = ButtonDefaults.buttonColors(containerColor = AmbarEdicion),
                                                    modifier = Modifier.height(34.dp)
                                                ) {
                                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Editar", fontSize = 11.sp)
                                                }
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Button(
                                                    onClick = { adminViewModel?.eliminarProyecto(proy.id) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = RojoPeligro),
                                                    modifier = Modifier.height(34.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Eliminar", fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        2 -> {
                            val talsFiltrados = uiState.talleres.filter { busqueda.isBlank() || it.nombre.contains(busqueda, ignoreCase = true) }
                            items(talsFiltrados, key = { it.id }) { tal ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(tal.nombre, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AzulMarinoUpeu, modifier = Modifier.weight(1f))
                                            Surface(shape = RoundedCornerShape(12.dp), color = AzulMarinoUpeu.copy(alpha = 0.12f)) {
                                                Text(tal.facultadNombre ?: "UPeU", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AzulMarinoUpeu, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                            }
                                        }
                                        Text("Proyecto: ${tal.proyectoNombre ?: "N/A"}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                        if (esSuperAdmin) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                Button(
                                                    onClick = { tallerEdicion = tal; mostrarFormTaller = true },
                                                    colors = ButtonDefaults.buttonColors(containerColor = AmbarEdicion),
                                                    modifier = Modifier.height(34.dp)
                                                ) {
                                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Editar", fontSize = 11.sp)
                                                }
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Button(
                                                    onClick = { adminViewModel?.eliminarTaller(tal.id) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = RojoPeligro),
                                                    modifier = Modifier.height(34.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Eliminar", fontSize = 11.sp)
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
        }
    }

    if (mostrarFormFacultad) {
        DialogoFacultad(
            facultadInicial = facultadEdicion,
            onDismiss = { mostrarFormFacultad = false },
            onGuardar = { fac ->
                adminViewModel?.guardarFacultad(fac)
                mostrarFormFacultad = false
            }
        )
    }

    if (mostrarFormProyecto) {
        DialogoProyecto(
            proyectoInicial = proyectoEdicion,
            onDismiss = { mostrarFormProyecto = false },
            onGuardar = { proy ->
                adminViewModel?.guardarProyecto(proy)
                mostrarFormProyecto = false
            }
        )
    }

    if (mostrarFormTaller) {
        DialogoTaller(
            tallerInicial = tallerEdicion,
            onDismiss = { mostrarFormTaller = false },
            onGuardar = { tal ->
                adminViewModel?.guardarTaller(tal)
                mostrarFormTaller = false
            }
        )
    }
}

@Composable
fun DialogoFacultad(
    facultadInicial: Facultad?,
    onDismiss: () -> Unit,
    onGuardar: (Facultad) -> Unit
) {
    var nombre by remember { mutableStateOf(facultadInicial?.nombre ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (facultadInicial == null) "Nueva Facultad" else "Editar Facultad", fontWeight = FontWeight.Bold, color = AzulMarinoUpeu) },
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
                    Text("Guardar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Salir")
            }
        }
    )
}

@Composable
fun DialogoProyecto(
    proyectoInicial: Proyecto?,
    onDismiss: () -> Unit,
    onGuardar: (Proyecto) -> Unit
) {
    var nombre by remember { mutableStateOf(proyectoInicial?.nombre ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (proyectoInicial == null) "Nuevo Proyecto" else "Editar Proyecto", fontWeight = FontWeight.Bold, color = AzulMarinoUpeu) },
        text = {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del Proyecto") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        },
        confirmButton = {
            Button(
                onClick = { onGuardar(Proyecto(id = proyectoInicial?.id ?: 0L, nombre = nombre.trim())) },
                colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Guardar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Salir")
            }
        }
    )
}

@Composable
fun DialogoTaller(
    tallerInicial: TallerAsignado?,
    onDismiss: () -> Unit,
    onGuardar: (TallerAsignado) -> Unit
) {
    var nombre by remember { mutableStateOf(tallerInicial?.nombre ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (tallerInicial == null) "Nuevo Taller" else "Editar Taller", fontWeight = FontWeight.Bold, color = AzulMarinoUpeu) },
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
                    Text("Guardar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Salir")
            }
        }
    )
}
