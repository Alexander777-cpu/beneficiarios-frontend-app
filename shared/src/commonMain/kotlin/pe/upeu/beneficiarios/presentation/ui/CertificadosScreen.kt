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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.upeu.beneficiarios.presentation.theme.AzulMarinoUpeu
import pe.upeu.beneficiarios.presentation.theme.DoradoUpeu
import pe.upeu.beneficiarios.presentation.theme.VerdeExito
import pe.upeu.beneficiarios.presentation.viewmodel.CertificadosViewModel

@Composable
fun CertificadosScreen(viewModel: CertificadosViewModel) {
    val uiState by viewModel.uiState.collectAsState()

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
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = DoradoUpeu,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Emisión de Certificados UPeU",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Módulo Exclusivo SUPER_ADMIN (Mínimo 5 Asistencias)",
                            fontSize = 11.sp,
                            color = DoradoUpeu
                        )
                    }
                }
            }

            uiState.errorMensaje?.let { err ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                        fontSize = 13.sp
                    )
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
            } else if (uiState.certificados.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No se encontraron registros para emisión de certificados", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.certificados, key = { it.id }) { item ->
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
                                    Text(
                                        text = "${item.nombres} ${item.apellidoPaterno} ${item.apellidoMaterno}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = AzulMarinoUpeu,
                                        modifier = Modifier.weight(1f)
                                    )

                                    // APTO BADGE
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (item.aptoCertificado) VerdeExito.copy(alpha = 0.15f) else Color.Red.copy(alpha = 0.15f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (item.aptoCertificado) Icons.Default.Verified else Icons.Default.Lock,
                                                contentDescription = null,
                                                tint = if (item.aptoCertificado) VerdeExito else Color.Red,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (item.aptoCertificado) "Apto (>= 5)" else "Incompleto (< 5)",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (item.aptoCertificado) VerdeExito else Color.Red
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = "Taller: ${item.tallerNombre ?: "Asignado"} | Total asistencias: ${item.totalAsistencias}",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = { viewModel.emitirCertificado(item.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (item.aptoCertificado) AzulMarinoUpeu else Color.Gray
                                    )
                                ) {
                                    Icon(Icons.Default.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("EMITIR CERTIFICADO")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    uiState.certificadoEmitido?.let { cert ->
        AlertDialog(
            onDismissRequest = { viewModel.limpiarEmitido() },
            icon = { Icon(Icons.Default.Verified, contentDescription = null, tint = VerdeExito, modifier = Modifier.size(48.dp)) },
            title = { Text("Certificado Emitido Con Éxito", fontWeight = FontWeight.Bold, color = AzulMarinoUpeu) },
            text = {
                Column {
                    Text("Se ha generado la constancia oficial para:")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${cert.nombres} ${cert.apellidoPaterno} ${cert.apellidoMaterno}", fontWeight = FontWeight.Bold)
                    Text("Taller: ${cert.tallerNombre ?: "Asignado"}")
                    Text("Total asistencias: ${cert.totalAsistencias}")
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.compartirCertificado(cert) },
                    colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoUpeu)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("COMPARTIR CERTIFICADO")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.limpiarEmitido() }) {
                    Text("CERRAR")
                }
            }
        )
    }
}
