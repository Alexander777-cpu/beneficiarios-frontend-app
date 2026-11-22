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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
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
import pe.upeu.beneficiarios.domain.model.Beneficiario
import pe.upeu.beneficiarios.domain.model.Sesion
import pe.upeu.beneficiarios.domain.model.TallerAsignado
import pe.upeu.beneficiarios.presentation.theme.AzulMarinoUpeu
import pe.upeu.beneficiarios.presentation.theme.AzulSuaveUpeu
import pe.upeu.beneficiarios.presentation.theme.DoradoUpeu
import pe.upeu.beneficiarios.presentation.theme.VerdeExito
import pe.upeu.beneficiarios.presentation.viewmodel.BeneficiariosViewModel

@Composable
fun BeneficiariosScreen(
    viewModel: BeneficiariosViewModel,
    sesion: Sesion?
) {
    val uiState by viewModel.uiState.collectAsState()

    var mostrarFormulario by remember { mutableStateOf(false) }
    var beneficiarioEdicion by remember { mutableStateOf<Beneficiario?>(null) }
    var expandirDropdownTaller by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    beneficiarioEdicion = null
                    mostrarFormulario = true
                },
                containerColor = AzulMarinoUpeu,
                contentColor = Color.White
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nuevo", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // BANNER COMPACTO DE SINCRONIZACION OFFLINE
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AzulMarinoUpeu
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (uiState.estadoSync.pendientes > 0)
                                "${uiState.estadoSync.pendientes} registro(s) pendientes de envío"
                            else "Todos los registros sincronizados",
                            color = if (uiState.estadoSync.pendientes > 0) DoradoUpeu else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Última sync: ${uiState.estadoSync.ultimoSync ?: "Nunca"}",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp
                        )
                    }

                    Button(
                        onClick = { viewModel.sincronizar() },
                        enabled = !uiState.estadoSync.sincronizando,
                        colors = ButtonDefaults.buttonColors(containerColor = DoradoUpeu)
                    ) {
                        if (uiState.estadoSync.sincronizando) {
                            CircularProgressIndicator(color = AzulMarinoUpeu, modifier = Modifier.size(16.dp))
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Sync, contentDescription = null, tint = AzulMarinoUpeu, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sincronizar", color = AzulMarinoUpeu, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // BARRA DE FILTROS Y BÚSQUEDA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = uiState.busqueda,
                    onValueChange = { viewModel.actualizarBusqueda(it) },
                    label = { Text("Buscar beneficiario...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expandirDropdownTaller = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uiState.tallerSeleccionado?.nombre ?: "Filtrar por Taller (Todos)",
                            color = AzulMarinoUpeu
                        )
                    }

                    DropdownMenu(
                        expanded = expandirDropdownTaller,
                        onDismissRequest = { expandirDropdownTaller = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Todos los talleres") },
                            onClick = {
                                viewModel.seleccionarTaller(null)
                                expandirDropdownTaller = false
                            }
                        )
                        uiState.talleres.forEach { taller ->
                            DropdownMenuItem(
                                text = { Text(taller.nombre) },
                                onClick = {
                                    viewModel.seleccionarTaller(taller)
                                    expandirDropdownTaller = false
                                }
                            )
                        }
                    }
                }
            }

            // LISTA EN TARJETAS LIMPIAS
            if (uiState.beneficiarios.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay beneficiarios registrados",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.beneficiarios, key = { it.id }) { beneficiario ->
                        TarjetaBeneficiario(
                            beneficiario = beneficiario,
                            esLiderDocente = sesion?.esLiderDocente == true,
                            onEditar = {
                                beneficiarioEdicion = beneficiario
                                mostrarFormulario = true
                            },
                            onEliminar = {
                                viewModel.eliminarBeneficiario(beneficiario.id)
                            }
                        )
                    }
                }
            }
        }
    }

    if (mostrarFormulario) {
        DialogoFormularioBeneficiario(
            beneficiarioInicial = beneficiarioEdicion,
            talleres = uiState.talleres,
            tallerPredeterminado = uiState.tallerSeleccionado,
            errores = uiState.erroresValidacion,
            cargando = uiState.cargando,
            onDismiss = {
                mostrarFormulario = false
                viewModel.limpiarMensaje()
            },
            onGuardar = { b ->
                viewModel.guardarBeneficiario(b)
                mostrarFormulario = false
            }
        )
    }
}

@Composable
fun TarjetaBeneficiario(
    beneficiario: Beneficiario,
    esLiderDocente: Boolean,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${beneficiario.nombres} ${beneficiario.apellidoPaterno} ${beneficiario.apellidoMaterno}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = AzulMarinoUpeu,
                    modifier = Modifier.weight(1f)
                )

                // SYNC BADGE
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (beneficiario.pendiente) Color(0xFFFF9800).copy(alpha = 0.15f) else VerdeExito.copy(alpha = 0.15f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (beneficiario.pendiente) Icons.Default.Schedule else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (beneficiario.pendiente) Color(0xFFE65100) else VerdeExito,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (beneficiario.pendiente) "Pendiente" else "En Servidor",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (beneficiario.pendiente) Color(0xFFE65100) else VerdeExito
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Tipo: ${beneficiario.tipoBeneficiario} | Edad: ${beneficiario.edad ?: "N/E"} | Tel: ${beneficiario.telefono ?: "N/R"}",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            beneficiario.tallerNombre?.let { taller ->
                Text(
                    text = "Taller: $taller",
                    fontSize = 12.sp,
                    color = AzulMarinoUpeu,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onEditar,
                    colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Editar", fontSize = 12.sp)
                }

                if (!esLiderDocente) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onEliminar,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC3545)),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Eliminar", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun DialogoFormularioBeneficiario(
    beneficiarioInicial: Beneficiario?,
    talleres: List<TallerAsignado>,
    tallerPredeterminado: TallerAsignado?,
    errores: Map<String, String>,
    cargando: Boolean,
    onDismiss: () -> Unit,
    onGuardar: (Beneficiario) -> Unit
) {
    var tipo by remember { mutableStateOf(beneficiarioInicial?.tipoBeneficiario ?: "NINO") }
    var nombres by remember { mutableStateOf(beneficiarioInicial?.nombres ?: "") }
    var apellidoPaterno by remember { mutableStateOf(beneficiarioInicial?.apellidoPaterno ?: "") }
    var apellidoMaterno by remember { mutableStateOf(beneficiarioInicial?.apellidoMaterno ?: "") }
    var telefono by remember { mutableStateOf(beneficiarioInicial?.telefono ?: "") }
    var edadTexto by remember { mutableStateOf(beneficiarioInicial?.edad?.toString() ?: "") }
    var gradoEstudios by remember { mutableStateOf(beneficiarioInicial?.gradoEstudios ?: "") }
    var estadoCivil by remember { mutableStateOf(beneficiarioInicial?.estadoCivil ?: "") }
    var tutorNombre by remember { mutableStateOf(beneficiarioInicial?.tutorNombre ?: "") }
    var tallaPolo by remember { mutableStateOf(beneficiarioInicial?.tallaPolo ?: "") }
    var tallaPantalon by remember { mutableStateOf(beneficiarioInicial?.tallaPantalon ?: "") }
    var tallaCalzadoTexto by remember { mutableStateOf(beneficiarioInicial?.tallaCalzado?.toString() ?: "") }

    var tallerSeleccionado by remember {
        mutableStateOf(
            talleres.find { it.proyectoTallerId == beneficiarioInicial?.proyectoTallerId }
                ?: tallerPredeterminado
                ?: talleres.firstOrNull()
        )
    }

    var expandirTallerMenu by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (beneficiarioInicial == null) "Nuevo Beneficiario" else "Editar Beneficiario",
                fontWeight = FontWeight.Bold,
                color = AzulMarinoUpeu
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Tipo de Beneficiario:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("NINO", "ADOLESCENTE", "ADULTO").forEach { t ->
                        Button(
                            onClick = { tipo = t },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (tipo == t) AzulMarinoUpeu else AzulSuaveUpeu
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = t,
                                fontSize = 10.sp,
                                color = if (tipo == t) Color.White else AzulMarinoUpeu
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = nombres,
                    onValueChange = { nombres = it },
                    label = { Text("Nombres *") },
                    isError = "nombres" in errores,
                    supportingText = errores["nombres"]?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = apellidoPaterno,
                    onValueChange = { apellidoPaterno = it },
                    label = { Text("Apellido Paterno *") },
                    isError = "apellidoPaterno" in errores,
                    supportingText = errores["apellidoPaterno"]?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = apellidoMaterno,
                    onValueChange = { apellidoMaterno = it },
                    label = { Text("Apellido Materno *") },
                    isError = "apellidoMaterno" in errores,
                    supportingText = errores["apellidoMaterno"]?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = telefono,
                    onValueChange = { telefono = it },
                    label = { Text("Teléfono (9 dígitos)") },
                    isError = "telefono" in errores,
                    supportingText = errores["telefono"]?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = edadTexto,
                    onValueChange = { edadTexto = it },
                    label = { Text("Edad (0..120)") },
                    isError = "edad" in errores,
                    supportingText = errores["edad"]?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text("Taller Asignado *:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expandirTallerMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(tallerSeleccionado?.nombre ?: "Seleccionar Taller")
                    }

                    DropdownMenu(
                        expanded = expandirTallerMenu,
                        onDismissRequest = { expandirTallerMenu = false }
                    ) {
                        talleres.forEach { taller ->
                            DropdownMenuItem(
                                text = { Text(taller.nombre) },
                                onClick = {
                                    tallerSeleccionado = taller
                                    expandirTallerMenu = false
                                }
                            )
                        }
                    }
                }
                errores["proyectoTallerId"]?.let { err ->
                    Text(err, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }

                OutlinedTextField(
                    value = gradoEstudios,
                    onValueChange = { gradoEstudios = it },
                    label = { Text("Grado de Estudios") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = tutorNombre,
                    onValueChange = { tutorNombre = it },
                    label = { Text("Nombre del Tutor") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tallaPolo,
                        onValueChange = { tallaPolo = it },
                        label = { Text("Talla Polo") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = tallaCalzadoTexto,
                        onValueChange = { tallaCalzadoTexto = it },
                        label = { Text("Calzado (15..55)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val nuevoBeneficiario = Beneficiario(
                        id = beneficiarioInicial?.id ?: 0L,
                        tipoBeneficiario = tipo,
                        nombres = nombres.trim(),
                        apellidoPaterno = apellidoPaterno.trim(),
                        apellidoMaterno = apellidoMaterno.trim(),
                        telefono = telefono.ifBlank { null },
                        edad = edadTexto.toIntOrNull(),
                        gradoEstudios = gradoEstudios.ifBlank { null },
                        estadoCivil = estadoCivil.ifBlank { null },
                        tutorNombre = tutorNombre.ifBlank { null },
                        tallaPolo = tallaPolo.ifBlank { null },
                        tallaPantalon = tallaPantalon.ifBlank { null },
                        tallaCalzado = tallaCalzadoTexto.toIntOrNull(),
                        proyectoTallerId = tallerSeleccionado?.proyectoTallerId ?: 0L,
                        tallerNombre = tallerSeleccionado?.nombre
                    )
                    onGuardar(nuevoBeneficiario)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu),
                enabled = !cargando
            ) {
                if (cargando) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Guardar")
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Salir")
                }
            }
        }
    )
}
