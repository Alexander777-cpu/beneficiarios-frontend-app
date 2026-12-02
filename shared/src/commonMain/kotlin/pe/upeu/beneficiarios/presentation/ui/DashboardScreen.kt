package pe.upeu.beneficiarios.presentation.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import pe.upeu.beneficiarios.PantallaMenu
import pe.upeu.beneficiarios.domain.model.Beneficiario
import pe.upeu.beneficiarios.domain.repository.AsistenciaRepository
import pe.upeu.beneficiarios.presentation.theme.AmbarSuave
import pe.upeu.beneficiarios.presentation.theme.AzulMarinoUpeu
import pe.upeu.beneficiarios.presentation.theme.DoradoUpeu
import pe.upeu.beneficiarios.presentation.theme.VerdeEsmeralda
import pe.upeu.beneficiarios.presentation.viewmodel.AdminViewModel
import pe.upeu.beneficiarios.presentation.viewmodel.BeneficiariosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    adminViewModel: AdminViewModel,
    @Suppress("UNUSED_PARAMETER") onNavegar: (PantallaMenu) -> Unit
) {
    val uiState by adminViewModel.uiState.collectAsState()
    val beneficiariosViewModel: BeneficiariosViewModel = koinViewModel()
    val beneficiariosState by beneficiariosViewModel.uiState.collectAsState()
    val asistenciaRepository: AsistenciaRepository = koinInject()

    val facultades = uiState.facultades.ifEmpty {
        listOf(
            pe.upeu.beneficiarios.domain.model.Facultad(1, "FIA"),
            pe.upeu.beneficiarios.domain.model.Facultad(2, "FCS"),
            pe.upeu.beneficiarios.domain.model.Facultad(3, "FACIHED"),
            pe.upeu.beneficiarios.domain.model.Facultad(4, "FCE"),
            pe.upeu.beneficiarios.domain.model.Facultad(5, "FACTEO")
        )
    }

    fun getColorFacultad(nombreFacultad: String): Color {
        val upper = nombreFacultad.uppercase()
        return when {
            upper.contains("FIA") -> Color(0xFFF97316)       // Naranja
            upper.contains("FCE") -> Color(0xFFEAB308)       // Amarillo
            upper.contains("FACIHED") -> Color(0xFF2563EB)   // Azul
            upper.contains("FCS") -> Color(0xFF06B6D4)       // Celeste
            upper.contains("FACTEO") -> Color(0xFFDC2626)    // Rojo
            else -> Color(0xFF003B71)
        }
    }
    val proyectos = uiState.proyectos
    val talleres = uiState.talleres
    val beneficiarios: List<Beneficiario> = beneficiariosState.beneficiarios

    val coloresFacultad = facultades.map { getColorFacultad(it.nombre) }

    // 1. Proyectos por Facultad (Sincronizado 100% con datos reales)
    val proyectosPorFacultad = facultades.map { fac ->
        proyectos.count { p ->
            p.facultadId == fac.id || p.facultadNombre?.contains(fac.nombre, ignoreCase = true) == true
        }.toLong()
    }

    // 2. Beneficiarios por Facultad (Sincronizado 100% con datos reales vía taller)
    val beneficiariosPorFacultad = facultades.map { fac ->
        beneficiarios.count { b ->
            val tallerDeB = talleres.find { t -> t.proyectoTallerId == b.proyectoTallerId || t.nombre.equals(b.tallerNombre, ignoreCase = true) }
            val facId = b.facultadId ?: tallerDeB?.facultadId
            val facNombre = b.facultadNombre ?: tallerDeB?.facultadNombre ?: ""
            facId == fac.id || facNombre.contains(fac.nombre, ignoreCase = true)
        }.toLong()
    }
    val totalBeneficiarios = beneficiarios.size.toLong()

    // 3. Talleres por Proyecto (Sincronizado 100% con datos reales)
    val talleresPorProyecto = proyectos.map { p ->
        val count = talleres.count { t -> t.proyectoId == p.id }.toLong()
        p.nombre to count
    }.ifEmpty { listOf("Sin Proyectos" to 0L) }

    // 4. Beneficiarios por Grupo Etario (Mutuamente exclusivo 100%)
    var menoresCount = 0L
    var adolescentesCount = 0L
    var adultosCount = 0L

    beneficiarios.forEach { b ->
        val edad = b.edad
        if (edad != null && edad > 0) {
            when {
                edad < 12 -> menoresCount++
                edad in 12..17 -> adolescentesCount++
                else -> adultosCount++
            }
        } else {
            when (b.tipoBeneficiario.uppercase()) {
                "NINO" -> menoresCount++
                "ADOLESCENTE" -> adolescentesCount++
                else -> adultosCount++
            }
        }
    }

    val gruposEtarios = listOf(
        "Menores / Niños" to menoresCount,
        "Adolescentes" to adolescentesCount,
        "Adultos" to adultosCount
    )

    // 5. Participación de Beneficiarios por Proyecto (Sincronizado 100% con datos reales)
    val totalB = totalBeneficiarios.coerceAtLeast(1L).toFloat()
    val participacionProyectos = proyectos.map { p ->
        val count = beneficiarios.count { b ->
            val tallerDeB = talleres.find { t -> t.proyectoTallerId == b.proyectoTallerId || t.nombre.equals(b.tallerNombre, ignoreCase = true) }
            val proyId = b.proyectoId ?: tallerDeB?.proyectoId
            val proyNombre = b.proyectoNombre ?: tallerDeB?.proyectoNombre ?: ""
            proyId == p.id || proyNombre.equals(p.nombre, ignoreCase = true)
        }.toLong()
        val pct = ((count.toFloat() / totalB) * 100).toInt()
        p.nombre to (count to pct)
    }.ifEmpty { listOf("Sin Proyectos" to (0L to 0)) }

    // 6. Meta de Certificación Institucional (Basado en 5 asistencias acumuladas reales)
    val aptosCount = beneficiarios.count { b ->
        asistenciaRepository.obtenerAsistenciasAcumuladas(b.id) >= 5L
    }
    val enProcesoCount = (totalBeneficiarios - aptosCount).coerceAtLeast(0L).toInt()

    PullToRefreshBox(
        isRefreshing = false,
        onRefresh = {
            adminViewModel.cargarDashboard()
            adminViewModel.cargarUsuarios()
        },
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // GRÁFICO 1: PROYECTOS POR FACULTAD (BARRAS)
            item {
                CardGrafico(
                    titulo = "Proyectos por Facultad",
                    subtitulo = "Cantidad de proyectos activos según facultad institucional"
                ) {
                    GraficoBarrasFacultad(
                        etiquetas = facultades.map { it.nombre.take(10) },
                        valores = proyectosPorFacultad,
                        colores = coloresFacultad
                    )
                }
            }

            // GRÁFICO 2: BENEFICIARIOS POR FACULTAD (DONUT)
            item {
                CardGrafico(
                    titulo = "Beneficiarios por Facultad",
                    subtitulo = "Proporción de inscritos según colores de facultad"
                ) {
                    GraficoDonutFacultades(
                        etiquetas = facultades.map { it.nombre.take(10) },
                        valores = beneficiariosPorFacultad,
                        colores = coloresFacultad,
                        total = totalBeneficiarios
                    )
                }
            }

            // GRÁFICO 3: TALLERES POR PROYECTO (BARRAS)
            item {
                CardGrafico(
                    titulo = "Talleres por Proyecto",
                    subtitulo = "Cantidad de talleres agrupados por proyecto"
                ) {
                    GraficoBarrasTalleresProyecto(
                        datos = talleresPorProyecto
                    )
                }
            }

            // GRÁFICO 4: BENEFICIARIOS POR GRUPO ETARIO (DONUT)
            item {
                CardGrafico(
                    titulo = "Beneficiarios por Grupo Etario",
                    subtitulo = "Distribución por edades (Menores, Adolescentes y Adultos)"
                ) {
                    GraficoDonutEtario(datos = gruposEtarios)
                }
            }

            // GRÁFICO 5: PARTICIPACIÓN DE BENEFICIARIOS POR PROYECTO (RANKING)
            item {
                CardGrafico(
                    titulo = "Participación de Beneficiarios por Proyecto",
                    subtitulo = "Porcentaje de inscritos concentrados en cada proyecto"
                ) {
                    GraficoRankingProyectos(datos = participacionProyectos)
                }
            }

            // GRÁFICO 6: META DE CERTIFICACIÓN INSTITUCIONAL
            item {
                CardGrafico(
                    titulo = "Meta de Certificación Institucional",
                    subtitulo = "Requisito mínimo: 5 asistencias registradas por taller"
                ) {
                    GraficoMetaCertificacion(
                        aptosCount = aptosCount,
                        enProcesoCount = enProcesoCount
                    )
                }
            }
        }
    }
}

@Composable
fun CardGrafico(
    titulo: String,
    subtitulo: String,
    contenido: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = titulo,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitulo,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            contenido()
        }
    }
}

@Composable
fun GraficoBarrasFacultad(
    etiquetas: List<String>,
    valores: List<Long>,
    colores: List<Color>
) {
    val maxVal = (valores.maxOrNull() ?: 1L).coerceAtLeast(1L).toFloat()

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            valores.forEachIndexed { i, valLong ->
                val altoPorcentaje = valLong.toFloat() / maxVal
                val colorCol = colores.getOrElse(i) { AzulMarinoUpeu }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "$valLong",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorCol
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height((120.dp * altoPorcentaje).coerceAtLeast(6.dp))
                            .background(colorCol, shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            etiquetas.forEachIndexed { i, tag ->
                Text(
                    text = tag,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = colores.getOrElse(i) { MaterialTheme.colorScheme.onSurface },
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
fun GraficoDonutFacultades(
    etiquetas: List<String>,
    valores: List<Long>,
    colores: List<Color>,
    total: Long
) {
    val totalSeguro = total.coerceAtLeast(1L).toFloat()

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(130.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                var startAngle = -90f
                val strokeWidth = 24.dp.toPx()
                val sizeArea = Size(size.width - strokeWidth, size.height - strokeWidth)
                val offsetArea = Offset(strokeWidth / 2, strokeWidth / 2)

                // Anillo base visible en todos los estados y temas
                drawArc(
                    color = Color(0xFFCBD5E1),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = offsetArea,
                    size = sizeArea,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                if (total > 0L) {
                    valores.forEachIndexed { i, valLong ->
                        val sweep = (valLong.toFloat() / totalSeguro) * 360f
                        if (sweep > 0f) {
                            drawArc(
                                color = colores.getOrElse(i) { AzulMarinoUpeu },
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = offsetArea,
                                size = sizeArea,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            startAngle += sweep
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "$total", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(text = "Beneficiarios", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            etiquetas.forEachIndexed { i, tag ->
                val valLong = valores.getOrElse(i) { 0L }
                val pct = if (total == 0L) 0 else ((valLong.toFloat() / totalSeguro) * 100).toInt()
                val colorCol = colores.getOrElse(i) { AzulMarinoUpeu }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(colorCol, shape = RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = tag, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(text = "$valLong ($pct%)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun GraficoBarrasTalleresProyecto(
    datos: List<Pair<String, Long>>
) {
    val maxVal = (datos.maxOfOrNull { it.second } ?: 1L).coerceAtLeast(1L).toFloat()
    val colores = listOf(Color(0xFFF97316), Color(0xFF06B6D4), Color(0xFF2563EB), Color(0xFF10B981))

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            datos.forEachIndexed { i, item ->
                val valLong = item.second
                val altoPorcentaje = valLong.toFloat() / maxVal
                val colorCol = colores.getOrElse(i) { AzulMarinoUpeu }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "$valLong",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorCol
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height((110.dp * altoPorcentaje).coerceAtLeast(6.dp))
                            .background(colorCol, shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            datos.forEach { item ->
                val nombreCorto = if (item.first.length > 10) item.first.take(8) + "..." else item.first
                Text(
                    text = nombreCorto,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
fun GraficoDonutEtario(
    datos: List<Pair<String, Long>>
) {
    val total = datos.sumOf { it.second }.coerceAtLeast(1L).toFloat()
    val colores = listOf(Color(0xFF003B71), Color(0xFFEAB308), Color(0xFF06B6D4))

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(130.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                var startAngle = -90f
                val strokeWidth = 24.dp.toPx()
                val sizeArea = Size(size.width - strokeWidth, size.height - strokeWidth)
                val offsetArea = Offset(strokeWidth / 2, strokeWidth / 2)

                // Anillo base visible en todos los estados y temas
                drawArc(
                    color = Color(0xFFCBD5E1),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = offsetArea,
                    size = sizeArea,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                if (datos.sumOf { it.second } > 0L) {
                    datos.forEachIndexed { i, item ->
                        val sweep = (item.second.toFloat() / total) * 360f
                        if (sweep > 0f) {
                            drawArc(
                                color = colores.getOrElse(i) { AzulMarinoUpeu },
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = offsetArea,
                                size = sizeArea,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            startAngle += sweep
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "${datos.sumOf { it.second }}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(text = "Inscritos", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            datos.forEachIndexed { i, item ->
                val pct = if (datos.sumOf { it.second } == 0L) 0 else ((item.second.toFloat() / total) * 100).toInt()
                val colorCol = colores.getOrElse(i) { AzulMarinoUpeu }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(colorCol, shape = RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = item.first, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(text = "${item.second} ($pct%)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun GraficoRankingProyectos(
    datos: List<Pair<String, Pair<Long, Int>>>
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        datos.forEach { item ->
            val (proyNombre, pairVal) = item
            val (count, pct) = pairVal

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = proyNombre,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$count benef. ($pct%)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (pct / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = if (pct > 0) Color(0xFF06B6D4) else Color(0xFFE2E8F0),
                    trackColor = Color(0xFFF1F5F9)
                )
            }
        }
    }
}

@Composable
fun GraficoMetaCertificacion(
    aptosCount: Int,
    enProcesoCount: Int
) {
    val total = (aptosCount + enProcesoCount).coerceAtLeast(1)
    val pctAptos = ((aptosCount.toFloat() / total) * 100).toInt()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Progreso Global de Aprobación", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = DoradoUpeu.copy(alpha = 0.2f)
            ) {
                Text(
                    text = "$pctAptos% Aptos",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulMarinoUpeu,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        LinearProgressIndicator(
            progress = { (pctAptos / 100f).coerceIn(0.05f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            color = VerdeEsmeralda,
            trackColor = Color(0xFFE2E8F0)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = VerdeEsmeralda, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Aptos: $aptosCount", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = VerdeEsmeralda)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("En proceso: $enProcesoCount", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AmbarSuave)
            }
        }
    }
}
