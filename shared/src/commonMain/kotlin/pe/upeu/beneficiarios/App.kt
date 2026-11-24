package pe.upeu.beneficiarios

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro
import pe.upeu.beneficiarios.platform.obtenerInfoDispositivo
import pe.upeu.beneficiarios.presentation.theme.AzulMarinoUpeu
import pe.upeu.beneficiarios.presentation.theme.DoradoUpeu
import pe.upeu.beneficiarios.presentation.theme.UpeuTheme
import pe.upeu.beneficiarios.presentation.ui.AsistenciaScreen
import pe.upeu.beneficiarios.presentation.ui.AuditoriaScreen
import pe.upeu.beneficiarios.presentation.ui.BeneficiariosScreen
import pe.upeu.beneficiarios.presentation.ui.CertificadosScreen
import pe.upeu.beneficiarios.presentation.ui.DashboardScreen
import pe.upeu.beneficiarios.presentation.ui.FacultadesScreen
import pe.upeu.beneficiarios.presentation.ui.LoginScreen
import pe.upeu.beneficiarios.presentation.ui.ProyectosScreen
import pe.upeu.beneficiarios.presentation.ui.TalleresScreen
import pe.upeu.beneficiarios.presentation.ui.UsuariosScreen
import pe.upeu.beneficiarios.presentation.viewmodel.AdminViewModel
import pe.upeu.beneficiarios.presentation.viewmodel.AsistenciaViewModel
import pe.upeu.beneficiarios.presentation.viewmodel.AuthViewModel
import pe.upeu.beneficiarios.presentation.viewmodel.BeneficiariosViewModel
import pe.upeu.beneficiarios.presentation.viewmodel.CertificadosViewModel

enum class PantallaMenu {
    DASHBOARD,
    FACULTADES,
    PROYECTOS,
    TALLERES,
    BENEFICIARIOS,
    ASISTENCIA,
    CERTIFICADOS,
    USUARIOS,
    AUDITORIA
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val almacenSeguro: AlmacenSeguro = koinInject()
    var esModoOscuro by remember { mutableStateOf(almacenSeguro.obtenerModoOscuro()) }

    UpeuTheme(darkTheme = esModoOscuro) {
        val authViewModel: AuthViewModel = koinViewModel()
        val authState by authViewModel.uiState.collectAsState()

        val sesion = authState.sesion

        if (sesion == null) {
            LoginScreen(authViewModel = authViewModel)
        } else {
            val beneficiariosViewModel: BeneficiariosViewModel = koinViewModel()
            val asistenciaViewModel: AsistenciaViewModel = koinViewModel()
            val certificadosViewModel: CertificadosViewModel = koinViewModel()
            val adminViewModel: AdminViewModel = koinViewModel()

            val adminState by adminViewModel.uiState.collectAsState()
            val beneficiariosState by beneficiariosViewModel.uiState.collectAsState()

            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()

            // NOTIFICACIONES GLOBALES ALERTA/ÉXITO/ERROR
            LaunchedEffect(adminState.mensaje) {
                adminState.mensaje?.let { msg ->
                    snackbarHostState.showSnackbar(msg)
                    adminViewModel.limpiarMensaje()
                }
            }

            LaunchedEffect(beneficiariosState.mensajeGeneral) {
                beneficiariosState.mensajeGeneral?.let { msg ->
                    snackbarHostState.showSnackbar(msg)
                    beneficiariosViewModel.limpiarMensaje()
                }
            }

            val pantallaInicial = when {
                sesion.esSuperAdmin -> PantallaMenu.DASHBOARD
                sesion.esLiderDocente -> PantallaMenu.PROYECTOS
                else -> PantallaMenu.TALLERES
            }

            var pantallaSeleccionada by remember { mutableStateOf(pantallaInicial) }
            var filtroFacultadId by remember { mutableStateOf<Long?>(null) }
            var filtroProyectoId by remember { mutableStateOf<Long?>(null) }

            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = MaterialTheme.colorScheme.surface
                    ) {
                        // CABECERA DRAWER AZUL INSTITUCIONAL UPEU CON ÍCONO DE INICIAR SESIÓN (GROUPS)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AzulMarinoUpeu)
                                .padding(20.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(DoradoUpeu, shape = RoundedCornerShape(28.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Groups,
                                    contentDescription = "Ícono SGB UPeU",
                                    tint = AzulMarinoUpeu,
                                    modifier = Modifier.size(34.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = sesion.nombreCompleto ?: sesion.username,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "@${sesion.username}",
                                color = DoradoUpeu,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = sesion.roles.joinToString(", "),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        HorizontalDivider()

                        Spacer(modifier = Modifier.height(8.dp))

                        if (sesion.esSuperAdmin) {
                            NavigationDrawerItem(
                                label = { Text("Dashboard") },
                                icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
                                selected = pantallaSeleccionada == PantallaMenu.DASHBOARD,
                                onClick = {
                                    pantallaSeleccionada = PantallaMenu.DASHBOARD
                                    scope.launch { drawerState.close() }
                                },
                                colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = AzulMarinoUpeu.copy(alpha = 0.1f))
                            )

                            NavigationDrawerItem(
                                label = { Text("Facultades") },
                                icon = { Icon(Icons.Default.AccountBalance, contentDescription = null) },
                                selected = pantallaSeleccionada == PantallaMenu.FACULTADES,
                                onClick = {
                                    filtroFacultadId = null
                                    pantallaSeleccionada = PantallaMenu.FACULTADES
                                    scope.launch { drawerState.close() }
                                },
                                colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = AzulMarinoUpeu.copy(alpha = 0.1f))
                            )
                        }

                        if (sesion.esSuperAdmin || sesion.esLiderDocente) {
                            NavigationDrawerItem(
                                label = { Text("Proyectos") },
                                icon = { Icon(Icons.AutoMirrored.Filled.Assignment, contentDescription = null) },
                                selected = pantallaSeleccionada == PantallaMenu.PROYECTOS,
                                onClick = {
                                    filtroProyectoId = null
                                    pantallaSeleccionada = PantallaMenu.PROYECTOS
                                    scope.launch { drawerState.close() }
                                },
                                colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = AzulMarinoUpeu.copy(alpha = 0.1f))
                            )
                        }

                        NavigationDrawerItem(
                            label = { Text("Talleres") },
                            icon = { Icon(Icons.Default.Group, contentDescription = null) },
                            selected = pantallaSeleccionada == PantallaMenu.TALLERES,
                            onClick = {
                                pantallaSeleccionada = PantallaMenu.TALLERES
                                scope.launch { drawerState.close() }
                            },
                            colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = AzulMarinoUpeu.copy(alpha = 0.1f))
                        )

                        NavigationDrawerItem(
                            label = { Text("Beneficiarios") },
                            icon = { Icon(Icons.Default.People, contentDescription = null) },
                            selected = pantallaSeleccionada == PantallaMenu.BENEFICIARIOS,
                            onClick = {
                                pantallaSeleccionada = PantallaMenu.BENEFICIARIOS
                                scope.launch { drawerState.close() }
                            },
                            colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = AzulMarinoUpeu.copy(alpha = 0.1f))
                        )

                        NavigationDrawerItem(
                            label = { Text("Control de Asistencia") },
                            icon = { Icon(Icons.Default.EventAvailable, contentDescription = null) },
                            selected = pantallaSeleccionada == PantallaMenu.ASISTENCIA,
                            onClick = {
                                pantallaSeleccionada = PantallaMenu.ASISTENCIA
                                scope.launch { drawerState.close() }
                            },
                            colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = AzulMarinoUpeu.copy(alpha = 0.1f))
                        )

                        if (sesion.esSuperAdmin || sesion.puede("CERTIFICADO_EMITIR")) {
                            NavigationDrawerItem(
                                label = { Text("Emisión Certificados") },
                                icon = { Icon(Icons.Default.WorkspacePremium, contentDescription = null) },
                                selected = pantallaSeleccionada == PantallaMenu.CERTIFICADOS,
                                onClick = {
                                    pantallaSeleccionada = PantallaMenu.CERTIFICADOS
                                    scope.launch { drawerState.close() }
                                },
                                colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = AzulMarinoUpeu.copy(alpha = 0.1f))
                            )
                        }

                        if (sesion.esSuperAdmin) {
                            NavigationDrawerItem(
                                label = { Text("Gestión Usuarios") },
                                icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null) },
                                selected = pantallaSeleccionada == PantallaMenu.USUARIOS,
                                onClick = {
                                    pantallaSeleccionada = PantallaMenu.USUARIOS
                                    scope.launch { drawerState.close() }
                                },
                                colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = AzulMarinoUpeu.copy(alpha = 0.1f))
                            )

                            NavigationDrawerItem(
                                label = { Text("Auditoría") },
                                icon = { Icon(Icons.Default.History, contentDescription = null) },
                                selected = pantallaSeleccionada == PantallaMenu.AUDITORIA,
                                onClick = {
                                    pantallaSeleccionada = PantallaMenu.AUDITORIA
                                    scope.launch { drawerState.close() }
                                },
                                colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = AzulMarinoUpeu.copy(alpha = 0.1f))
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        HorizontalDivider()

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (esModoOscuro) Icons.Default.DarkMode else Icons.Default.LightMode,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (esModoOscuro) "Modo Oscuro" else "Modo Claro",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Switch(
                                    checked = esModoOscuro,
                                    onCheckedChange = { nuevo ->
                                        esModoOscuro = nuevo
                                        almacenSeguro.guardarModoOscuro(nuevo)
                                    }
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Dispositivo: ${obtenerInfoDispositivo()}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            NavigationDrawerItem(
                                label = { Text("Salir", color = Color(0xFFDC3545), fontWeight = FontWeight.Bold) },
                                icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = Color(0xFFDC3545)) },
                                selected = false,
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    authViewModel.logout()
                                }
                            )
                        }
                    }
                }
            ) {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            title = {
                                Column {
                                    Text(
                                        text = when (pantallaSeleccionada) {
                                            PantallaMenu.DASHBOARD -> "Dashboard"
                                            PantallaMenu.FACULTADES -> "Facultades"
                                            PantallaMenu.PROYECTOS -> "Proyectos"
                                            PantallaMenu.TALLERES -> "Talleres"
                                            PantallaMenu.BENEFICIARIOS -> "Beneficiarios"
                                            PantallaMenu.ASISTENCIA -> "Asistencia"
                                            PantallaMenu.CERTIFICADOS -> "Certificados"
                                            PantallaMenu.USUARIOS -> "Usuarios"
                                            PantallaMenu.AUDITORIA -> "Auditoría"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = when (pantallaSeleccionada) {
                                            PantallaMenu.DASHBOARD -> "Panel de Resumen General SGB"
                                            PantallaMenu.FACULTADES -> "Gestión de Facultades UPeU"
                                            PantallaMenu.PROYECTOS -> "Proyectos de Responsabilidad Social UPeU"
                                            PantallaMenu.TALLERES -> "Catálogo de Talleres por Proyecto y Facultad"
                                            PantallaMenu.BENEFICIARIOS -> "Registro y Control de Participantes"
                                            PantallaMenu.ASISTENCIA -> "Registro y Control Diario de Clases"
                                            PantallaMenu.CERTIFICADOS -> "Emisión de Certificados de Reconocimiento"
                                            PantallaMenu.USUARIOS -> "Administración de Roles y Sedes"
                                            PantallaMenu.AUDITORIA -> "Registro Inmutable de Movimientos"
                                        },
                                        fontSize = 11.sp,
                                        color = Color(0xFFFDE68A)
                                    )
                                }
                            },
                            navigationIcon = {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(Icons.Default.Menu, contentDescription = "Menú", tint = Color.White)
                                }
                            },
                            actions = {
                                IconButton(onClick = {
                                    esModoOscuro = !esModoOscuro
                                    almacenSeguro.guardarModoOscuro(esModoOscuro)
                                }) {
                                    Icon(
                                        imageVector = if (esModoOscuro) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = "Cambiar Tema",
                                        tint = Color.White
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = AzulMarinoUpeu,
                                titleContentColor = Color.White,
                                navigationIconContentColor = Color.White
                            )
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (pantallaSeleccionada) {
                            PantallaMenu.DASHBOARD -> DashboardScreen(
                                adminViewModel = adminViewModel,
                                onNavegar = { pantallaSeleccionada = it }
                            )
                            PantallaMenu.FACULTADES -> FacultadesScreen(
                                adminViewModel = adminViewModel,
                                onNavegarAProyectos = { facId ->
                                    filtroFacultadId = facId
                                    pantallaSeleccionada = PantallaMenu.PROYECTOS
                                }
                            )
                            PantallaMenu.PROYECTOS -> ProyectosScreen(
                                adminViewModel = adminViewModel,
                                sesion = sesion,
                                filtroFacultadId = filtroFacultadId,
                                onNavegarATalleres = { proyId ->
                                    filtroProyectoId = proyId
                                    pantallaSeleccionada = PantallaMenu.TALLERES
                                }
                            )
                            PantallaMenu.TALLERES -> TalleresScreen(
                                adminViewModel = adminViewModel,
                                sesion = sesion,
                                filtroProyectoId = filtroProyectoId,
                                onNavegarABeneficiarios = { _ ->
                                    pantallaSeleccionada = PantallaMenu.BENEFICIARIOS
                                }
                            )
                            PantallaMenu.BENEFICIARIOS -> BeneficiariosScreen(
                                viewModel = beneficiariosViewModel,
                                sesion = sesion
                            )
                            PantallaMenu.ASISTENCIA -> AsistenciaScreen(
                                viewModel = asistenciaViewModel
                            )
                            PantallaMenu.CERTIFICADOS -> CertificadosScreen(
                                viewModel = certificadosViewModel
                            )
                            PantallaMenu.USUARIOS -> UsuariosScreen(
                                adminViewModel = adminViewModel
                            )
                            PantallaMenu.AUDITORIA -> AuditoriaScreen(
                                adminViewModel = adminViewModel
                            )
                        }
                    }
                }
            }
        }
    }
}
