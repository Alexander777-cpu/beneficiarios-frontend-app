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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import pe.upeu.beneficiarios.domain.model.Beneficiario
import pe.upeu.beneficiarios.domain.model.Sesion
import pe.upeu.beneficiarios.domain.model.TallerAsignado
import pe.upeu.beneficiarios.domain.repository.CompartidorCertificado
import pe.upeu.beneficiarios.presentation.theme.AmbarSuave
import pe.upeu.beneficiarios.presentation.theme.AzulMarinoUpeu
import pe.upeu.beneficiarios.presentation.theme.AzulSuaveUpeu
import pe.upeu.beneficiarios.presentation.theme.DoradoUpeu
import pe.upeu.beneficiarios.presentation.theme.RojoCarmesi
import pe.upeu.beneficiarios.presentation.theme.VerdeEsmeralda
import pe.upeu.beneficiarios.presentation.viewmodel.BeneficiariosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeneficiariosScreen(
    viewModel: BeneficiariosViewModel,
    sesion: Sesion?
) {
    val uiState by viewModel.uiState.collectAsState()
    val compartidor: CompartidorCertificado = koinInject()

    var mostrarFormulario by remember { mutableStateOf(false) }
    var beneficiarioEdicion by remember { mutableStateOf<Beneficiario?>(null) }
    var expandirDropdownTaller by remember { mutableStateOf(false) }
    var mostrarConfirmarVaciar by remember { mutableStateOf(false) }
    var beneficiarioAEliminar by remember { mutableStateOf<Beneficiario?>(null) }

    PullToRefreshBox(
        isRefreshing = uiState.estadoSync.sincronizando,
        onRefresh = { viewModel.sincronizar() },
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // BANNER COMPACTO OFFLINE-FIRST PEGADO INMEDIATAMENTE ABAJO DEL TITULO
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AzulMarinoUpeu
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (uiState.estadoSync.pendientes > 0)
                                "${uiState.estadoSync.pendientes} registro(s) por sincronizar"
                            else "Todos los registros sincronizados",
                            color = if (uiState.estadoSync.pendientes > 0) DoradoUpeu else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Última sync: ${uiState.estadoSync.ultimoSync ?: "Nunca"}",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 10.sp
                        )
                    }

                    Button(
                        onClick = { viewModel.sincronizar() },
                        enabled = !uiState.estadoSync.sincronizando,
                        colors = ButtonDefaults.buttonColors(containerColor = DoradoUpeu)
                    ) {
                        if (uiState.estadoSync.sincronizando) {
                            CircularProgressIndicator(color = AzulMarinoUpeu, modifier = Modifier.size(14.dp))
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Sync, contentDescription = null, tint = AzulMarinoUpeu, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sincronizar", color = AzulMarinoUpeu, fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }

            // ACCIONES SUPERIORES (Excel, PDF, Vaciar Todo, + Nuevo Beneficiario) CON COLORES RESALTANTE
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        val cabeceras = listOf("ID", "Nombre Completo", "Tipo", "Teléfono", "Grado", "Estado Civil", "Taller", "Proyecto")
                        val filas = uiState.beneficiarios.map { b ->
                            listOf("${b.id}", "${b.nombres} ${b.apellidoPaterno} ${b.apellidoMaterno}", b.tipoBeneficiario, b.telefono ?: "-", b.gradoEstudios ?: "-", b.estadoCivil ?: "-", b.tallerNombre ?: "-", b.proyectoNombre ?: "-")
                        }
                        compartidor.exportarExcelCsv("Beneficiarios", cabeceras, filas)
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
                        val cabeceras = listOf("ID", "Nombre Completo", "Tipo", "Teléfono", "Taller")
                        val filas = uiState.beneficiarios.map { b ->
                            listOf("${b.id}", "${b.nombres} ${b.apellidoPaterno} ${b.apellidoMaterno}", b.tipoBeneficiario, b.telefono ?: "-", b.tallerNombre ?: "-")
                        }
                        compartidor.exportarPdfTabla("Beneficiarios", cabeceras, filas)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RojoCarmesi),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("PDF", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }

                if (sesion?.esSuperAdmin == true) {
                    Button(
                        onClick = { mostrarConfirmarVaciar = true },
                        colors = ButtonDefaults.buttonColors(containerColor = RojoCarmesi),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Vaciar", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }

                Button(
                    onClick = {
                        beneficiarioEdicion = null
                        mostrarFormulario = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Nuevo", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            }

            // BUSCADOR ÚNICO EN TIEMPO REAL A ANCHO COMPLETO
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = uiState.busqueda,
                    onValueChange = { viewModel.actualizarBusqueda(it) },
                    label = { Text("Buscar por nombre o apellido...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expandirDropdownTaller = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uiState.tallerSeleccionado?.nombre ?: "Seleccionar Taller a buscar...",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    DropdownMenu(
                        expanded = expandirDropdownTaller,
                        onDismissRequest = { expandirDropdownTaller = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("-- Todos los Talleres --") },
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

            Spacer(modifier = Modifier.height(6.dp))

            // LISTA EN TARJETAS CON DISEÑO LINEAL VERTICAL (SIN CORTAR NOMBRES)
            if (uiState.beneficiarios.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay beneficiarios registrados en el sistema",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = uiState.beneficiarios,
                        key = { it.id }
                    ) { beneficiario ->
                        TarjetaBeneficiario(
                            beneficiario = beneficiario,
                            onEditar = {
                                beneficiarioEdicion = beneficiario
                                mostrarFormulario = true
                            },
                            onEliminar = {
                                beneficiarioAEliminar = beneficiario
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

    if (mostrarConfirmarVaciar) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmarVaciar = false },
            title = { Text("Vaciar Todos los Beneficiarios", fontWeight = FontWeight.Bold, color = RojoCarmesi) },
            text = { Text("¿Está seguro de eliminar TODOS los beneficiarios del sistema?") },
            confirmButton = {
                Button(
                    onClick = { mostrarConfirmarVaciar = false },
                    colors = ButtonDefaults.buttonColors(containerColor = RojoCarmesi)
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Vaciar", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmarVaciar = false }) {
                    Text("Cancelar", maxLines = 1, softWrap = false)
                }
            }
        )
    }

    beneficiarioAEliminar?.let { b ->
        AlertDialog(
            onDismissRequest = { beneficiarioAEliminar = null },
            title = { Text("Eliminar Beneficiario", fontWeight = FontWeight.Bold, color = RojoCarmesi) },
            text = { Text("¿Desea eliminar a ${b.nombres} ${b.apellidoPaterno}?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarBeneficiario(b.id)
                        beneficiarioAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RojoCarmesi)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Eliminar", maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                TextButton(onClick = { beneficiarioAEliminar = null }) {
                    Text("Cancelar", maxLines = 1, softWrap = false)
                }
            }
        )
    }
}

@Composable
fun TarjetaBeneficiario(
    beneficiario: Beneficiario,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // LÍNEA 1: NOMBRE Y APELLIDOS COMPLETOS A ANCHO COMPLETO (SÍN APLASTAR)
            Text(
                text = "${beneficiario.nombres} ${beneficiario.apellidoPaterno} ${beneficiario.apellidoMaterno}",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            // LÍNEA 2: FILA SEPARADA DE CHIPS (AGREGADO Y FACULTAD)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (beneficiario.pendiente) AmbarSuave.copy(alpha = 0.15f) else VerdeEsmeralda.copy(alpha = 0.15f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (beneficiario.pendiente) Icons.Default.Schedule else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (beneficiario.pendiente) AmbarSuave else VerdeEsmeralda,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (beneficiario.pendiente) "Por sincronizar" else "Agregado",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (beneficiario.pendiente) AmbarSuave else VerdeEsmeralda,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                beneficiario.facultadNombre?.let { fac ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = fac,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // LÍNEA 3: TIPO, GRADO, ESTADO CIVIL
            Text(
                text = "Tipo: ${beneficiario.tipoBeneficiario} | Grado: ${beneficiario.gradoEstudios ?: "N/E"} | Est. Civil: ${beneficiario.estadoCivil ?: "N/E"}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // LÍNEA 4: TELÉFONO Y TUTOR
            Text(
                text = "Tel: ${beneficiario.telefono ?: "N/R"} | Tutor: ${beneficiario.tutorNombre ?: "N/A"}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // LÍNEA 5: TALLAS REALES VISIBLES
            val tallaPoloStr = beneficiario.tallaPolo?.ifBlank { null } ?: "-"
            val tallaPantalonStr = beneficiario.tallaPantalon?.ifBlank { null } ?: "-"
            val tallaCalzadoStr = beneficiario.tallaCalzado?.toString() ?: "-"
            Text(
                text = "Tallas (Polo / Pantalón / Calzado): $tallaPoloStr / $tallaPantalonStr / $tallaCalzadoStr",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // LÍNEA 6 Y 7: TALLER Y PROYECTO
            val tallerStr = beneficiario.tallerNombre ?: "Taller"
            val proyStr = beneficiario.proyectoNombre ?: (beneficiario.facultadNombre?.let { "Proyecto $it" } ?: "Proyecto UPeU")
            Text(
                text = "Taller: $tallerStr | Proyecto: $proyStr",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(10.dp))

            // LÍNEA 8: BOTONES ACCIÓN
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onEditar,
                    colors = ButtonDefaults.buttonColors(containerColor = AmbarSuave),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Editar", fontSize = 11.sp, maxLines = 1, softWrap = false)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onEliminar,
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
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // LOS 3 TIPOS DE BENEFICIARIO EXACTOS (NIÑO, ADOLESCENTE, ADULTO)
                Text("Tipo de Beneficiario *:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
                                text = when (t) {
                                    "NINO" -> "NIÑO"
                                    "ADOLESCENTE" -> "ADOLESC."
                                    else -> "ADULTO"
                                },
                                fontSize = 10.sp,
                                color = if (tipo == t) Color.White else AzulMarinoUpeu,
                                maxLines = 1,
                                softWrap = false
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
                    value = gradoEstudios,
                    onValueChange = { gradoEstudios = it },
                    label = { Text("Grado (ej. Universitario, Secundaria)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = estadoCivil,
                    onValueChange = { estadoCivil = it },
                    label = { Text("Estado Civil (ej. SOLTERO(A))") },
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
                    value = tutorNombre,
                    onValueChange = { tutorNombre = it },
                    label = { Text("Nombre del Tutor") },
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

                Text("Tallas:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = tallaPolo,
                        onValueChange = { tallaPolo = it },
                        label = { Text("Polo (L)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = tallaPantalon,
                        onValueChange = { tallaPantalon = it },
                        label = { Text("Pantalón (38)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = tallaCalzadoTexto,
                        onValueChange = { tallaCalzadoTexto = it },
                        label = { Text("Calzado (40)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Text("Taller Asignado *:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expandirTallerMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(tallerSeleccionado?.nombre ?: "Seleccionar Taller", maxLines = 1, softWrap = false)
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
                        Text(if (beneficiarioInicial == null) "Guardar" else "Actualizar", maxLines = 1, softWrap = false)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Salir", maxLines = 1, softWrap = false)
                }
            }
        }
    )
}
