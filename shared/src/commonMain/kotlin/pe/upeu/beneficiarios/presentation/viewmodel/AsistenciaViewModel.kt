package pe.upeu.beneficiarios.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pe.upeu.beneficiarios.domain.model.AsistenciaItem
import pe.upeu.beneficiarios.domain.model.TallerAsignado
import pe.upeu.beneficiarios.domain.repository.AdminRepository
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro
import pe.upeu.beneficiarios.domain.repository.AsistenciaRepository
import pe.upeu.beneficiarios.domain.repository.BeneficiarioRepository
import pe.upeu.beneficiarios.domain.repository.CatalogoRepository

data class AsistenciaState(
    val talleres: List<TallerAsignado> = emptyList(),
    val tallerSeleccionado: TallerAsignado? = null,
    val fecha: String = "2026-11-24",
    val planilla: List<AsistenciaItem> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null
)

class AsistenciaViewModel(
    private val asistenciaRepository: AsistenciaRepository,
    private val catalogoRepository: CatalogoRepository,
    private val beneficiarioRepository: BeneficiarioRepository,
    private val adminRepository: AdminRepository,
    private val almacenSeguro: AlmacenSeguro
) : ViewModel() {

    private val _uiState = MutableStateFlow(AsistenciaState())
    val uiState = _uiState.asStateFlow()

    init {
        cargarTalleres()
        observarBeneficiarios()
    }

    fun cargarTalleres() {
        viewModelScope.launch {
            val sesion = almacenSeguro.obtenerSesion()
            val res = catalogoRepository.listarTalleres(
                proyectoId = sesion?.proyectoId,
                facultadId = sesion?.facultadId
            )
            res.onSuccess { lista ->
                _uiState.update { it.copy(talleres = lista) }
            }
        }
    }

    private fun observarBeneficiarios() {
        viewModelScope.launch {
            beneficiarioRepository.observarBeneficiarios().collect { benes ->
                val taller = _uiState.value.tallerSeleccionado
                val filtrados = if (taller == null) {
                    benes
                } else {
                    benes.filter { it.proyectoTallerId == taller.proyectoTallerId }
                }

                val planillaItems = filtrados.map { b ->
                    val acumuladas = asistenciaRepository.obtenerAsistenciasAcumuladas(b.id)
                    AsistenciaItem(
                        beneficiarioId = b.id,
                        nombres = b.nombres,
                        apellidos = "${b.apellidoPaterno} ${b.apellidoMaterno}",
                        tipoBeneficiario = b.tipoBeneficiario,
                        asistio = true,
                        totalAsistenciasHistoricas = acumuladas,
                        tallerNombre = b.tallerNombre ?: taller?.nombre ?: "Taller",
                        proyectoNombre = b.proyectoNombre ?: "Proyecto",
                        facultadNombre = b.facultadNombre ?: "UPeU"
                    )
                }
                _uiState.update { it.copy(planilla = planillaItems) }
            }
        }
    }

    fun seleccionarTaller(taller: TallerAsignado?) {
        _uiState.update { it.copy(tallerSeleccionado = taller) }
        cargarPlanilla()
    }

    fun actualizarFecha(nuevaFecha: String) {
        _uiState.update { it.copy(fecha = nuevaFecha) }
        cargarPlanilla()
    }

    fun cargarPlanilla() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensaje = null) }
            val tallerId = _uiState.value.tallerSeleccionado?.proyectoTallerId
            val fecha = _uiState.value.fecha

            if (tallerId != null) {
                val res = asistenciaRepository.obtenerPlanilla(tallerId, fecha)
                res.onSuccess { lista ->
                    if (lista.isNotEmpty()) {
                        _uiState.update { it.copy(cargando = false, planilla = lista) }
                    } else {
                        _uiState.update { it.copy(cargando = false) }
                    }
                }.onFailure {
                    _uiState.update { it.copy(cargando = false) }
                }
            } else {
                _uiState.update { it.copy(cargando = false) }
            }
        }
    }

    fun toggleAsistencia(beneficiarioId: Long) {
        _uiState.update { state ->
            val nuevaPlanilla = state.planilla.map { item ->
                if (item.beneficiarioId == beneficiarioId) {
                    item.copy(asistio = !item.asistio)
                } else item
            }
            state.copy(planilla = nuevaPlanilla)
        }
    }

    fun guardarAsistencia() {
        val taller = _uiState.value.tallerSeleccionado
        val tallerId = taller?.proyectoTallerId ?: 0L
        val fecha = _uiState.value.fecha
        val detalles = _uiState.value.planilla.map { Pair(it.beneficiarioId, it.asistio) }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensaje = null) }
            asistenciaRepository.guardarAsistencia(tallerId, fecha, detalles)

            val nuevaPlanilla = _uiState.value.planilla.map { item ->
                val nuevasAcumuladas = asistenciaRepository.obtenerAsistenciasAcumuladas(item.beneficiarioId)
                item.copy(totalAsistenciasHistoricas = nuevasAcumuladas)
            }

            val tallerNombre = taller?.nombre ?: "Todos los Talleres"
            adminRepository.registrarAuditoria("REGISTRO", "ASISTENCIA", "Se guardó la planilla de asistencia del taller $tallerNombre para la fecha $fecha")

            _uiState.update { it.copy(cargando = false, planilla = nuevaPlanilla, mensaje = "Asistencia guardada con éxito") }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
