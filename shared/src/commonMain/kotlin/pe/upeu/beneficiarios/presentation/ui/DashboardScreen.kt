package pe.upeu.beneficiarios.presentation.ui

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
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import pe.upeu.beneficiarios.presentation.theme.AzulMarinoUpeu
import pe.upeu.beneficiarios.presentation.theme.DoradoUpeu
import pe.upeu.beneficiarios.presentation.viewmodel.AdminViewModel

@Composable
fun DashboardScreen(
    adminViewModel: AdminViewModel,
    onNavegar: (PantallaMenu) -> Unit
) {
    val uiState by adminViewModel.uiState.collectAsState()
    val dash = uiState.dashboard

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
                        imageVector = Icons.Default.Dashboard,
                        contentDescription = null,
                        tint = DoradoUpeu,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Resumen del Sistema",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Métricas Generales de Beneficiarios UPeU",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        TarjetaMetrica(
                            titulo = "Beneficiarios",
                            valor = "${dash.totalBeneficiarios}",
                            icono = Icons.Default.People,
                            colorIcono = AzulMarinoUpeu,
                            textoBoton = "Ver Alumnos",
                            onClick = { onNavegar(PantallaMenu.BENEFICIARIOS) }
                        )
                    }
                    item {
                        TarjetaMetrica(
                            titulo = "Proyectos",
                            valor = "${dash.totalProyectos}",
                            icono = Icons.AutoMirrored.Filled.Assignment,
                            colorIcono = DoradoUpeu,
                            textoBoton = "Ver Proyectos",
                            onClick = { onNavegar(PantallaMenu.PROYECTOS) }
                        )
                    }
                    item {
                        TarjetaMetrica(
                            titulo = "Talleres",
                            valor = "${dash.totalTalleres}",
                            icono = Icons.Default.Group,
                            colorIcono = AzulMarinoUpeu,
                            textoBoton = "Ver Talleres",
                            onClick = { onNavegar(PantallaMenu.TALLERES) }
                        )
                    }
                    item {
                        TarjetaMetrica(
                            titulo = "Facultades",
                            valor = "${dash.totalFacultades}",
                            icono = Icons.Default.AccountBalance,
                            colorIcono = DoradoUpeu,
                            textoBoton = "Ver Facultades",
                            onClick = { onNavegar(PantallaMenu.FACULTADES) }
                        )
                    }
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
    colorIcono: Color,
    textoBoton: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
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
                Text(text = titulo, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Icon(imageVector = icono, contentDescription = null, tint = colorIcono, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = valor, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = AzulMarinoUpeu)
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(imageVector = icono, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = textoBoton, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AzulMarinoUpeu)
            }
        }
    }
}
