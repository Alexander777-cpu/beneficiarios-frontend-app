package pe.upeu.beneficiarios

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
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
import org.koin.compose.viewmodel.koinViewModel
import pe.upeu.beneficiarios.platform.obtenerInfoDispositivo
import pe.upeu.beneficiarios.presentation.theme.AzulMarinoUpeu
import pe.upeu.beneficiarios.presentation.theme.DoradoUpeu
import pe.upeu.beneficiarios.presentation.theme.UpeuTheme
import pe.upeu.beneficiarios.presentation.ui.AsistenciaScreen
import pe.upeu.beneficiarios.presentation.ui.BeneficiariosScreen
import pe.upeu.beneficiarios.presentation.ui.CatalogoScreen
import pe.upeu.beneficiarios.presentation.ui.CertificadosScreen
import pe.upeu.beneficiarios.presentation.ui.LoginScreen
import pe.upeu.beneficiarios.presentation.viewmodel.AsistenciaViewModel
import pe.upeu.beneficiarios.presentation.viewmodel.AuthViewModel
import pe.upeu.beneficiarios.presentation.viewmodel.BeneficiariosViewModel
import pe.upeu.beneficiarios.presentation.viewmodel.CatalogoViewModel
import pe.upeu.beneficiarios.presentation.viewmodel.CertificadosViewModel

enum class PantallaMenu {
    BENEFICIARIOS,
    ASISTENCIA,
    CATALOGO,
    CERTIFICADOS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    UpeuTheme {
        val authViewModel: AuthViewModel = koinViewModel()
        val authState by authViewModel.uiState.collectAsState()

        val sesion = authState.sesion

        if (sesion == null) {
            LoginScreen(authViewModel = authViewModel)
        } else {
            val beneficiariosViewModel: BeneficiariosViewModel = koinViewModel()
            val asistenciaViewModel: AsistenciaViewModel = koinViewModel()
            val certificadosViewModel: CertificadosViewModel = koinViewModel()
            val catalogoViewModel: CatalogoViewModel = koinViewModel()

            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val scope = rememberCoroutineScope()
            var pantallaSeleccionada by remember { mutableStateOf(PantallaMenu.BENEFICIARIOS) }

            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = MaterialTheme.colorScheme.surface
                    ) {
                        // CABECERA DRAWER CON LOGO E INFO DE USUARIO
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
                                    imageVector = Icons.Default.School,
                                    contentDescription = null,
                                    tint = AzulMarinoUpeu,
                                    modifier = Modifier.size(32.dp)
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

                        // OPCIONES NAVEGACIÓN SEGÚN MATRIZ DE 3 ROLES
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

                        // CATÁLOGO: SUPER_ADMIN O LIDER_DOCENTE
                        if (sesion.esSuperAdmin || sesion.esLiderDocente) {
                            NavigationDrawerItem(
                                label = { Text("Catálogo UPeU") },
                                icon = { Icon(Icons.Default.AccountBalance, contentDescription = null) },
                                selected = pantallaSeleccionada == PantallaMenu.CATALOGO,
                                onClick = {
                                    pantallaSeleccionada = PantallaMenu.CATALOGO
                                    scope.launch { drawerState.close() }
                                },
                                colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = AzulMarinoUpeu.copy(alpha = 0.1f))
                            )
                        }

                        // CERTIFICADOS: EXCLUSIVO SUPER_ADMIN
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

                        Spacer(modifier = Modifier.weight(1f))

                        HorizontalDivider()

                        // FOOTER CON INFO DE DISPOSITIVO Y CERRAR SESIÓN
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Dispositivo: ${obtenerInfoDispositivo()}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            NavigationDrawerItem(
                                label = { Text("Cerrar Sesión", color = Color(0xFFDC3545), fontWeight = FontWeight.Bold) },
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
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = when (pantallaSeleccionada) {
                                        PantallaMenu.BENEFICIARIOS -> "Beneficiarios"
                                        PantallaMenu.ASISTENCIA -> "Asistencias"
                                        PantallaMenu.CATALOGO -> "Catálogo UPeU"
                                        PantallaMenu.CERTIFICADOS -> "Certificados"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            navigationIcon = {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(Icons.Default.Menu, contentDescription = "Menú")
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
                            PantallaMenu.BENEFICIARIOS -> BeneficiariosScreen(
                                viewModel = beneficiariosViewModel,
                                sesion = sesion
                            )
                            PantallaMenu.ASISTENCIA -> AsistenciaScreen(
                                viewModel = asistenciaViewModel
                            )
                            PantallaMenu.CATALOGO -> CatalogoScreen(
                                viewModel = catalogoViewModel
                            )
                            PantallaMenu.CERTIFICADOS -> CertificadosScreen(
                                viewModel = certificadosViewModel
                            )
                        }
                    }
                }
            }
        }
    }
}
