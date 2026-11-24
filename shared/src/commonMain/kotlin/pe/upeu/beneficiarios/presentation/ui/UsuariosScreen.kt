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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.upeu.beneficiarios.domain.model.Facultad
import pe.upeu.beneficiarios.domain.model.Proyecto
import pe.upeu.beneficiarios.domain.model.UsuarioItem
import pe.upeu.beneficiarios.presentation.theme.AmbarSuave
import pe.upeu.beneficiarios.presentation.theme.AzulMarinoUpeu
import pe.upeu.beneficiarios.presentation.theme.DoradoUpeu
import pe.upeu.beneficiarios.presentation.theme.RojoCarmesi
import pe.upeu.beneficiarios.presentation.theme.VerdeEsmeralda
import pe.upeu.beneficiarios.presentation.viewmodel.AdminViewModel

@Composable
fun UsuariosScreen(adminViewModel: AdminViewModel) {
    val uiState by adminViewModel.uiState.collectAsState()
    var mostrarFormulario by remember { mutableStateOf(false) }
    var usuarioEdicion by remember { mutableStateOf<UsuarioItem?>(null) }

    LaunchedEffect(Unit) {
        adminViewModel.cargarUsuarios()
        adminViewModel.cargarCatalogo()
    }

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
            // ACCIONES SUPERIORES (+ Nuevo Usuario)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        usuarioEdicion = null
                        mostrarFormulario = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DoradoUpeu)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = AzulMarinoUpeu, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+ Nuevo Usuario", color = AzulMarinoUpeu, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                }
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
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.usuarios, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.nombreCompleto,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "@${item.username}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    val colorRol = when (item.rol) {
                                        "SUPER_ADMIN" -> VerdeEsmeralda
                                        "PROGRAMADOR" -> Color(0xFF0284C7) // Azul cian
                                        "LIDER_DOCENTE" -> Color(0xFF8B5CF6) // Morado
                                        else -> Color(0xFFF97316) // Naranja
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = colorRol.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = item.rol,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorRol,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (item.activo) VerdeEsmeralda.copy(alpha = 0.12f) else RojoCarmesi.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = if (item.activo) "ACTIVO" else "INACTIVO",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (item.activo) VerdeEsmeralda else RojoCarmesi,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Sede / Alcance: ${item.facultadNombre ?: item.proyectoNombre ?: "Acceso Global"}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(
                                        onClick = {
                                            usuarioEdicion = item
                                            mostrarFormulario = true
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
                                        onClick = { adminViewModel.eliminarUsuario(item.id) },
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

    if (mostrarFormulario) {
        DialogoUsuarioForm(
            usuarioInicial = usuarioEdicion,
            facultades = uiState.facultades,
            proyectos = uiState.proyectos,
            onDismiss = { mostrarFormulario = false },
            onGuardar = { usr ->
                adminViewModel.guardarUsuario(usr)
                mostrarFormulario = false
            }
        )
    }
}

@Composable
fun DialogoUsuarioForm(
    usuarioInicial: UsuarioItem?,
    facultades: List<Facultad>,
    proyectos: List<Proyecto>,
    onDismiss: () -> Unit,
    onGuardar: (UsuarioItem) -> Unit
) {
    var username by remember { mutableStateOf(usuarioInicial?.username ?: "") }
    var nombreCompleto by remember { mutableStateOf(usuarioInicial?.nombreCompleto ?: "") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var activo by remember { mutableStateOf(usuarioInicial?.activo ?: true) }

    // ROLES EXACTOS WEB
    val listaRoles = listOf(
        "SUPER_ADMIN (Acceso Total)",
        "PROGRAMADOR (Soporte TI)",
        "LIDER_DOCENTE (A cargo de Facultad)",
        "LIDER_ESTUDIANTE (A cargo de Proyecto)"
    )

    var rolSeleccionadoText by remember {
        mutableStateOf(
            when (usuarioInicial?.rol) {
                "PROGRAMADOR" -> "PROGRAMADOR (Soporte TI)"
                "LIDER_DOCENTE" -> "LIDER_DOCENTE (A cargo de Facultad)"
                "LIDER_ESTUDIANTE" -> "LIDER_ESTUDIANTE (A cargo de Proyecto)"
                else -> "SUPER_ADMIN (Acceso Total)"
            }
        )
    }

    var expandirRolMenu by remember { mutableStateOf(false) }

    var facultadSeleccionada by remember {
        mutableStateOf(facultades.find { it.id == usuarioInicial?.facultadId } ?: facultades.firstOrNull())
    }
    var expandirFacultadMenu by remember { mutableStateOf(false) }

    var proyectoSeleccionado by remember {
        mutableStateOf(proyectos.find { it.id == usuarioInicial?.proyectoId } ?: proyectos.firstOrNull())
    }
    var expandirProyectoMenu by remember { mutableStateOf(false) }

    var mostrarBannerError by remember { mutableStateOf(false) }

    val rolCodigo = when {
        rolSeleccionadoText.startsWith("PROGRAMADOR") -> "PROGRAMADOR"
        rolSeleccionadoText.startsWith("LIDER_DOCENTE") -> "LIDER_DOCENTE"
        rolSeleccionadoText.startsWith("LIDER_ESTUDIANTE") -> "LIDER_ESTUDIANTE"
        else -> "SUPER_ADMIN"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AzulMarinoUpeu,
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (usuarioInicial == null) "Nuevo Usuario" else "Editar Usuario",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 16.sp
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White)
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // BANNER DE VALIDACIÓN AMARILLO/ÁMBAR REQUERIDO
                if (mostrarBannerError) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFFFEF3C7),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFFF59E0B))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFF92400E), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Faltan campos por completar o hay errores marcados en rojo.",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E)
                            )
                        }
                    }
                }

                // NOMBRE Y APELLIDOS COMPLETO
                OutlinedTextField(
                    value = nombreCompleto,
                    onValueChange = {
                        nombreCompleto = it
                        mostrarBannerError = false
                    },
                    label = { Text("Nombre Completo *") },
                    isError = mostrarBannerError && nombreCompleto.isBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // USUARIO + SWITCH ACTIVO
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = username,
                        onValueChange = {
                            username = it
                            mostrarBannerError = false
                        },
                        label = { Text("Usuario (username) *") },
                        isError = mostrarBannerError && username.isBlank(),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Activo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Switch(checked = activo, onCheckedChange = { activo = it })
                    }
                }

                // CONTRASEÑA CON TOGGLE VISIBILIDAD
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        mostrarBannerError = false
                    },
                    label = { Text(if (usuarioInicial == null) "Contraseña *" else "Nueva Contraseña (opcional)") },
                    isError = mostrarBannerError && usuarioInicial == null && password.isBlank(),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Mostrar Contraseña"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // ROL EN EL SISTEMA
                Text("Rol en el Sistema *:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expandirRolMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(rolSeleccionadoText, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false)
                    }

                    DropdownMenu(
                        expanded = expandirRolMenu,
                        onDismissRequest = { expandirRolMenu = false }
                    ) {
                        listaRoles.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option, fontSize = 12.sp) },
                                onClick = {
                                    rolSeleccionadoText = option
                                    expandirRolMenu = false
                                }
                            )
                        }
                    }
                }

                // CONDICIONAL DINÁMICO SEGÚN EL ROL ELEGIDO
                if (rolCodigo == "LIDER_DOCENTE") {
                    Text("Facultad a Cargo *:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { expandirFacultadMenu = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = facultadSeleccionada?.nombre ?: "Seleccionar Facultad",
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
                } else if (rolCodigo == "LIDER_ESTUDIANTE") {
                    Text("Proyecto a Cargo *:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { expandirProyectoMenu = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = proyectoSeleccionado?.let { "${it.nombre} (${it.facultadNombre ?: "UPeU"})" } ?: "Seleccionar Proyecto",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        DropdownMenu(
                            expanded = expandirProyectoMenu,
                            onDismissRequest = { expandirProyectoMenu = false }
                        ) {
                            proyectos.forEach { proy ->
                                DropdownMenuItem(
                                    text = { Text("${proy.nombre} (${proy.facultadNombre ?: "UPeU"})", fontSize = 12.sp) },
                                    onClick = {
                                        proyectoSeleccionado = proy
                                        expandirProyectoMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val esValido = nombreCompleto.isNotBlank() && username.isNotBlank() &&
                            (usuarioInicial != null || password.isNotBlank()) &&
                            (rolCodigo != "LIDER_DOCENTE" || facultadSeleccionada != null) &&
                            (rolCodigo != "LIDER_ESTUDIANTE" || proyectoSeleccionado != null)

                    if (!esValido) {
                        mostrarBannerError = true
                    } else {
                        val usr = UsuarioItem(
                            id = usuarioInicial?.id ?: 0L,
                            username = username.trim(),
                            nombreCompleto = nombreCompleto.trim(),
                            rol = rolCodigo,
                            activo = activo,
                            facultadId = if (rolCodigo == "LIDER_DOCENTE") facultadSeleccionada?.id else null,
                            facultadNombre = if (rolCodigo == "LIDER_DOCENTE") facultadSeleccionada?.nombre else null,
                            proyectoId = if (rolCodigo == "LIDER_ESTUDIANTE") proyectoSeleccionado?.id else null,
                            proyectoNombre = if (rolCodigo == "LIDER_ESTUDIANTE") proyectoSeleccionado?.nombre else null
                        )
                        onGuardar(usr)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Guardar", maxLines = 1, softWrap = false)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", maxLines = 1, softWrap = false)
            }
        }
    )
}
