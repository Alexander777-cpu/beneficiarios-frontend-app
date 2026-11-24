package pe.upeu.beneficiarios.presentation.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.upeu.beneficiarios.PantallaMenu
import pe.upeu.beneficiarios.presentation.theme.DoradoUpeu
import pe.upeu.beneficiarios.presentation.theme.RojoPeligro
import pe.upeu.beneficiarios.presentation.theme.VerdeExito
import pe.upeu.beneficiarios.presentation.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    adminViewModel: AdminViewModel,
    onNavegar: (PantallaMenu) -> Unit
) {
    val uiState by adminViewModel.uiState.collectAsState()
    val dash = uiState.dashboard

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
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    TarjetaMetrica(
                        titulo = "BENEFICIARIOS",
                        valor = "${dash.totalBeneficiarios}",
                        icono = Icons.Default.People,
                        colorAccento = MaterialTheme.colorScheme.primary,
                        textoBoton = "Ver Alumnos",
                        onClick = { onNavegar(PantallaMenu.BENEFICIARIOS) }
                    )
                }
                item {
                    TarjetaMetrica(
                        titulo = "PROYECTOS",
                        valor = "${dash.totalProyectos}",
                        icono = Icons.AutoMirrored.Filled.Assignment,
                        colorAccento = VerdeExito,
                        textoBoton = "Ver Proyectos",
                        onClick = { onNavegar(PantallaMenu.PROYECTOS) }
                    )
                }
                item {
                    TarjetaMetrica(
                        titulo = "TALLERES",
                        valor = "${dash.totalTalleres}",
                        icono = Icons.Default.Group,
                        colorAccento = DoradoUpeu,
                        textoBoton = "Ver Talleres",
                        onClick = { onNavegar(PantallaMenu.TALLERES) }
                    )
                }
                item {
                    TarjetaMetrica(
                        titulo = "FACULTADES",
                        valor = "${dash.totalFacultades}",
                        icono = Icons.Default.AccountBalance,
                        colorAccento = RojoPeligro,
                        textoBoton = "Ver Facultades",
                        onClick = { onNavegar(PantallaMenu.FACULTADES) }
                    )
                }
            }
        }
    }
}

@Composable
fun TarjetaMetrica(
    titulo: String,
    valor: String,
    icono: ImageVector,
    colorAccento: Color,
    textoBoton: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = titulo, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colorAccento)
                Icon(imageVector = icono, contentDescription = null, tint = colorAccento, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = valor, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(colorAccento))
            ) {
                Icon(imageVector = icono, contentDescription = null, tint = colorAccento, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = textoBoton, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colorAccento, maxLines = 1, softWrap = false)
            }
        }
    }
}
