package pe.upeu.beneficiarios.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pe.upeu.beneficiarios.domain.error.ApiException
import pe.upeu.beneficiarios.domain.error.ErrorApi
import pe.upeu.beneficiarios.domain.model.Beneficiario
import pe.upeu.beneficiarios.domain.model.EstadoSync
import pe.upeu.beneficiarios.domain.model.TallerAsignado
import pe.upeu.beneficiarios.domain.repository.BeneficiarioRepository
import pe.upeu.beneficiarios.domain.repository.CatalogoRepository
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro

data class BeneficiariosState(
    val beneficiarios: List<Beneficiario> = emptyList(),
    val talleres: List<TallerAsignado> = emptyList(),
    val tallerSeleccionado: TallerAsignado? = null,
    val busqueda: String = "",
    val estadoSync: EstadoSync = EstadoSync(),
    val cargando: Boolean = false,
    val erroresValidacion: Map<String, String> = emptyMap(),
    val mensajeGeneral: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class BeneficiariosViewModel(
    private val beneficiarioRepository: BeneficiarioRepository,
    private val catalogoRepository: CatalogoRepository,
    private val almacenSeguro: AlmacenSeguro
) : ViewModel() {

    private val _uiState = MutableStateFlow(BeneficiariosState())
    val uiState = _uiState.asStateFlow()

    private val _tallerFiltro = MutableStateFlow<Long?>(null)
    private val _busquedaFiltro = MutableStateFlow<String?>(null)

    init {
        cargarTalleres()
        observarSync()
        observarBeneficiarios()
    }

    private fun cargarTalleres() {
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

    private fun observarSync() {
        viewModelScope.launch {
            beneficiarioRepository.observarEstadoSync().collect { sync ->
                _uiState.update { it.copy(estadoSync = sync) }
            }
        }
    }

    private fun observarBeneficiarios() {
        viewModelScope.launch {
            _tallerFiltro.flatMapLatest { tallerId ->
                _busquedaFiltro.flatMapLatest { query ->
                    beneficiarioRepository.observarBeneficiarios(tallerId, query)
                }
            }.collect { lista ->
                _uiState.update { it.copy(beneficiarios = lista) }
            }
        }
    }

    fun seleccionarTaller(taller: TallerAsignado?) {
        _uiState.update { it.copy(tallerSeleccionado = taller) }
        _tallerFiltro.value = taller?.proyectoTallerId
    }

    fun actualizarBusqueda(query: String) {
        _uiState.update { it.copy(busqueda = query) }
        _busquedaFiltro.value = query.ifBlank { null }
    }

    fun guardarBeneficiario(beneficiario: Beneficiario) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, erroresValidacion = emptyMap(), mensajeGeneral = null) }
            val res = if (beneficiario.id == 0L) {
                beneficiarioRepository.guardarBeneficiario(beneficiario)
            } else {
                beneficiarioRepository.actualizarBeneficiario(beneficiario)
            }

            res.onSuccess {
                _uiState.update { it.copy(cargando = false, mensajeGeneral = "Guardado exitosamente") }
            }.onFailure { ex ->
                procesarError(ex)
            }
        }
    }

    fun eliminarBeneficiario(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeGeneral = null) }
            beneficiarioRepository.eliminarBeneficiario(id)
                .onSuccess {
                    _uiState.update { it.copy(cargando = false, mensajeGeneral = "Eliminado correctamente") }
                }.onFailure { ex ->
                    procesarError(ex)
                }
        }
    }

    fun sincronizar() {
        viewModelScope.launch {
            beneficiarioRepository.sincronizar()
        }
    }

    private fun procesarError(ex: Throwable) {
        if (ex is ApiException) {
            when (val err = ex.error) {
                is ErrorApi.Validacion -> {
                    _uiState.update { it.copy(cargando = false, erroresValidacion = err.campos) }
                }
                is ErrorApi.SinPermiso -> {
                    _uiState.update { it.copy(cargando = false, mensajeGeneral = "Sin permiso: ${err.mensaje}") }
                }
                else -> {
                    _uiState.update { it.copy(cargando = false, mensajeGeneral = err.toString()) }
                }
            }
        } else {
            _uiState.update { it.copy(cargando = false, mensajeGeneral = ex.message) }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensajeGeneral = null, erroresValidacion = emptyMap()) }
    }
}
