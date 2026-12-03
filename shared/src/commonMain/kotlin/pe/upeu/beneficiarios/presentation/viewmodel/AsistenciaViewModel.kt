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
    val fecha: String = pe.upeu.beneficiarios.platform.fechaActual(),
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
    }

    fun cargarTalleres() {
        viewModelScope.launch {
            val res = adminRepository.listarTalleres(null, null)
            res.onSuccess { lista ->
                _uiState.update { it.copy(talleres = lista) }
            }
        }
    }

    private fun observarBeneficiarios() {
        viewModelScope.launch {
            beneficiarioRepository.observarBeneficiarios().collect { benes ->
                val taller = _uiState.value.tallerSeleccionado
                if (taller == null) {
                    _uiState.update { it.copy(planilla = emptyList()) }
                } else {
                    val filtrados = benes.filter { b ->
                        b.proyectoTallerId == taller.proyectoTallerId ||
                                b.tallerNombre?.equals(taller.nombre, ignoreCase = true) == true
                    }

                    val planillaItems = filtrados.map { b ->
                        val acumuladas = asistenciaRepository.obtenerAsistenciasAcumuladas(b.id)
                        AsistenciaItem(
                            beneficiarioId = b.id,
                            nombres = b.nombres,
                            apellidos = "${b.apellidoPaterno} ${b.apellidoMaterno}",
                            tipoBeneficiario = b.tipoBeneficiario,
                            asistio = false,
                            totalAsistenciasHistoricas = acumuladas,
                            tallerNombre = b.tallerNombre ?: taller.nombre,
                            proyectoNombre = b.proyectoNombre ?: taller.proyectoNombre ?: "Proyecto",
                            facultadNombre = b.facultadNombre ?: taller.facultadNombre ?: "UPeU"
                        )
                    }
                    _uiState.update { it.copy(planilla = planillaItems) }
                }
            }
        }
    }

    fun seleccionarTaller(taller: TallerAsignado?) {
        _uiState.update { it.copy(tallerSeleccionado = taller, planilla = emptyList()) }
        cargarPlanilla()
    }

    fun actualizarFecha(nuevaFecha: String) {
        _uiState.update { it.copy(fecha = nuevaFecha, planilla = emptyList()) }
        cargarPlanilla()
    }

    fun cargarPlanilla() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensaje = null) }
            val taller = _uiState.value.tallerSeleccionado
            val tallerId = taller?.proyectoTallerId
            val fecha = _uiState.value.fecha

            if (taller == null) {
                _uiState.update { it.copy(cargando = false, planilla = emptyList()) }
                return@launch
            }

            val res = if (tallerId != null) asistenciaRepository.obtenerPlanilla(tallerId, fecha) else Result.success(emptyList())
            if (_uiState.value.tallerSeleccionado != taller || _uiState.value.fecha != fecha) return@launch
            res.onSuccess { lista ->
                if (lista.isNotEmpty()) {
                    val actualizadas = lista.map { item ->
                        val acumuladas = asistenciaRepository.obtenerAsistenciasAcumuladas(item.beneficiarioId)
                        item.copy(totalAsistenciasHistoricas = acumuladas)
                    }
                    _uiState.update { it.copy(cargando = false, planilla = actualizadas) }
                } else {
                    _uiState.update { it.copy(cargando = false, planilla = emptyList()) }
                }
            }.onFailure {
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
        val state = _uiState.value
        val tallerId = state.tallerSeleccionado?.proyectoTallerId ?: return
        if (state.cargando || state.planilla.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensaje = null) }
            asistenciaRepository.guardarAsistencia(tallerId, state.fecha,
                state.planilla.map { it.beneficiarioId to it.asistio }).onSuccess {
                val planilla = asistenciaRepository.obtenerPlanilla(tallerId, state.fecha)
                _uiState.update { actual ->
                    actual.copy(cargando = false, planilla = planilla.getOrDefault(state.planilla),
                        mensaje = "¡Asistencia registrada con éxito!")
                }
            }.onFailure {
                _uiState.update { it.copy(cargando = false, mensaje = "No se pudo guardar la asistencia. Intenta nuevamente.") }
            }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
