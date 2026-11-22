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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.upeu.beneficiarios.domain.model.UsuarioItem
import pe.upeu.beneficiarios.presentation.theme.AzulMarinoUpeu
import pe.upeu.beneficiarios.presentation.theme.DoradoUpeu
import pe.upeu.beneficiarios.presentation.theme.VerdeExito
import pe.upeu.beneficiarios.presentation.viewmodel.AdminViewModel

@Composable
fun UsuariosScreen(adminViewModel: AdminViewModel) {
    val uiState by adminViewModel.uiState.collectAsState()
    var mostrarFormulario by remember { mutableStateOf(false) }
    var usuarioEdicion by remember { mutableStateOf<UsuarioItem?>(null) }

    LaunchedEffect(Unit) {
        adminViewModel.cargarUsuarios()
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    usuarioEdicion = null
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
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AzulMarinoUpeu
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = DoradoUpeu,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Gestión de Usuarios",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Roles y Sedes / Alcances de Acceso",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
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
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.usuarios, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                                            color = AzulMarinoUpeu
                                        )
                                        Text(
                                            text = "@${item.username}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = VerdeExito.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = item.rol,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = VerdeExito,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = "Alcance / Facultad: ${item.facultadNombre ?: "Global"} | Proyecto: ${item.proyectoNombre ?: "Global"}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(onClick = {
                                        usuarioEdicion = item
                                        mostrarFormulario = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = AzulMarinoUpeu)
                                    }
                                    IconButton(onClick = { adminViewModel.eliminarUsuario(item.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color(0xFFDC3545))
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
        DialogoUsuario(
            usuarioInicial = usuarioEdicion,
            onDismiss = { mostrarFormulario = false },
            onGuardar = { usr ->
                adminViewModel.guardarUsuario(usr)
                mostrarFormulario = false
            }
        )
    }
}

@Composable
fun DialogoUsuario(
    usuarioInicial: UsuarioItem?,
    onDismiss: () -> Unit,
    onGuardar: (UsuarioItem) -> Unit
) {
    var username by remember { mutableStateOf(usuarioInicial?.username ?: "") }
    var nombreCompleto by remember { mutableStateOf(usuarioInicial?.nombreCompleto ?: "") }
    var rol by remember { mutableStateOf(usuarioInicial?.rol ?: "SUPER_ADMIN") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (usuarioInicial == null) "Nuevo Usuario" else "Editar Usuario", fontWeight = FontWeight.Bold, color = AzulMarinoUpeu) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Usuario") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = nombreCompleto,
                    onValueChange = { nombreCompleto = it },
                    label = { Text("Nombre Completo") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Text("Rol:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("SUPER_ADMIN", "LIDER_DOCENTE", "LIDER_ESTUDIANTE").forEach { r ->
                        Button(
                            onClick = { rol = r },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (rol == r) AzulMarinoUpeu else Color.LightGray
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(r, fontSize = 9.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val u = UsuarioItem(
                        id = usuarioInicial?.id ?: 0L,
                        username = username,
                        nombreCompleto = nombreCompleto,
                        rol = rol
                    )
                    onGuardar(u)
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
