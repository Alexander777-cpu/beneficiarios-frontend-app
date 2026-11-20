package pe.upeu.beneficiarios.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pe.upeu.beneficiarios.domain.model.AsistenciaItem
import pe.upeu.beneficiarios.domain.model.TallerAsignado
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro
import pe.upeu.beneficiarios.domain.repository.AsistenciaRepository
import pe.upeu.beneficiarios.domain.repository.CatalogoRepository

data class AsistenciaState(
    val talleres: List<TallerAsignado> = emptyList(),
    val tallerSeleccionado: TallerAsignado? = null,
    val fecha: String = "2026-11-20",
    val planilla: List<AsistenciaItem> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null
)

class AsistenciaViewModel(
    private val asistenciaRepository: AsistenciaRepository,
    private val catalogoRepository: CatalogoRepository,
    private val almacenSeguro: AlmacenSeguro
) : ViewModel() {

    private val _uiState = MutableStateFlow(AsistenciaState())
    val uiState = _uiState.asStateFlow()

    init {
        cargarTalleres()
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
                if (lista.isNotEmpty() && _uiState.value.tallerSeleccionado == null) {
                    seleccionarTaller(lista.first())
                }
            }
        }
    }

    fun seleccionarTaller(taller: TallerAsignado) {
        _uiState.update { it.copy(tallerSeleccionado = taller) }
        cargarPlanilla()
    }

    fun actualizarFecha(nuevaFecha: String) {
        _uiState.update { it.copy(fecha = nuevaFecha) }
        cargarPlanilla()
    }

    fun cargarPlanilla() {
        val tallerId = _uiState.value.tallerSeleccionado?.proyectoTallerId ?: return
        val fecha = _uiState.value.fecha
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensaje = null) }
            val res = asistenciaRepository.obtenerPlanilla(tallerId, fecha)
            res.onSuccess { lista ->
                _uiState.update { it.copy(cargando = false, planilla = lista) }
            }.onFailure { ex ->
                _uiState.update { it.copy(cargando = false, mensaje = ex.message) }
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
        val tallerId = _uiState.value.tallerSeleccionado?.proyectoTallerId ?: return
        val fecha = _uiState.value.fecha
        val detalles = _uiState.value.planilla.map { Pair(it.beneficiarioId, it.asistio) }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensaje = null) }
            val res = asistenciaRepository.guardarAsistencia(tallerId, fecha, detalles)
            res.onSuccess {
                _uiState.update { it.copy(cargando = false, mensaje = "Asistencia guardada correctamente") }
                cargarPlanilla()
            }.onFailure { ex ->
                _uiState.update { it.copy(cargando = false, mensaje = "Error al guardar: ${ex.message}") }
            }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
