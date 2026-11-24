package pe.upeu.beneficiarios.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pe.upeu.beneficiarios.domain.model.AuditoriaItem
import pe.upeu.beneficiarios.domain.model.DashboardResumen
import pe.upeu.beneficiarios.domain.model.Facultad
import pe.upeu.beneficiarios.domain.model.Proyecto
import pe.upeu.beneficiarios.domain.model.TallerAsignado
import pe.upeu.beneficiarios.domain.model.UsuarioItem
import pe.upeu.beneficiarios.domain.repository.AdminRepository
import pe.upeu.beneficiarios.domain.repository.BeneficiarioRepository
import pe.upeu.beneficiarios.domain.repository.CatalogoRepository

data class AdminState(
    val dashboard: DashboardResumen = DashboardResumen(),
    val usuarios: List<UsuarioItem> = emptyList(),
    val auditoria: List<AuditoriaItem> = emptyList(),
    val facultades: List<Facultad> = emptyList(),
    val proyectos: List<Proyecto> = emptyList(),
    val talleres: List<TallerAsignado> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null
)

class AdminViewModel(
    private val adminRepository: AdminRepository,
    private val catalogoRepository: CatalogoRepository,
    private val beneficiarioRepository: BeneficiarioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminState())
    val uiState = _uiState.asStateFlow()

    init {
        cargarCatalogo()
        cargarDashboard()
    }

    fun cargarDashboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            val facs = catalogoRepository.listarFacultades().getOrDefault(emptyList())
            val proys = catalogoRepository.listarProyectos().getOrDefault(emptyList())
            val tals = catalogoRepository.listarTalleres().getOrDefault(emptyList())
            val benes = beneficiarioRepository.observarBeneficiarios().firstOrNull() ?: emptyList()

            val dash = DashboardResumen(
                totalBeneficiarios = benes.size.toLong(),
                totalProyectos = proys.size.toLong(),
                totalTalleres = tals.size.toLong(),
                totalFacultades = facs.size.toLong()
            )

            _uiState.update {
                it.copy(
                    cargando = false,
                    dashboard = dash,
                    facultades = facs,
                    proyectos = proys,
                    talleres = tals
                )
            }
        }
    }

    fun cargarCatalogo() {
        viewModelScope.launch {
            val facs = catalogoRepository.listarFacultades().getOrDefault(emptyList())
            val proys = catalogoRepository.listarProyectos().getOrDefault(emptyList())
            val tals = catalogoRepository.listarTalleres().getOrDefault(emptyList())
            _uiState.update {
                it.copy(
                    facultades = facs,
                    proyectos = proys,
                    talleres = tals
                )
            }
        }
    }

    fun cargarUsuarios() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            val res = adminRepository.listarUsuarios()
            res.onSuccess { list ->
                _uiState.update { it.copy(cargando = false, usuarios = list) }
            }.onFailure {
                _uiState.update { it.copy(cargando = false) }
            }
        }
    }

    fun guardarUsuario(usuario: UsuarioItem) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensaje = null) }
            adminRepository.guardarUsuario(usuario)
                .onSuccess {
                    _uiState.update { it.copy(cargando = false, mensaje = "Usuario guardado") }
                    cargarUsuarios()
                }.onFailure { ex ->
                    _uiState.update { it.copy(cargando = false, mensaje = ex.message) }
                }
        }
    }

    fun eliminarUsuario(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            adminRepository.eliminarUsuario(id)
                .onSuccess {
                    _uiState.update { it.copy(cargando = false, mensaje = "Usuario eliminado") }
                    cargarUsuarios()
                }.onFailure { ex ->
                    _uiState.update { it.copy(cargando = false, mensaje = ex.message) }
                }
        }
    }

    fun cargarAuditoria() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            val res = adminRepository.listarAuditoria()
            res.onSuccess { list ->
                _uiState.update { it.copy(cargando = false, auditoria = list) }
            }.onFailure {
                _uiState.update { it.copy(cargando = false) }
            }
        }
    }

    fun guardarFacultad(facultad: Facultad) {
        viewModelScope.launch {
            adminRepository.guardarFacultad(facultad)
            cargarDashboard()
        }
    }

    fun eliminarFacultad(id: Long) {
        viewModelScope.launch {
            adminRepository.eliminarFacultad(id)
            cargarDashboard()
        }
    }

    fun guardarProyecto(proyecto: Proyecto) {
        viewModelScope.launch {
            adminRepository.guardarProyecto(proyecto)
            cargarDashboard()
        }
    }

    fun eliminarProyecto(id: Long) {
        viewModelScope.launch {
            adminRepository.eliminarProyecto(id)
            cargarDashboard()
        }
    }

    fun guardarTaller(taller: TallerAsignado) {
        viewModelScope.launch {
            adminRepository.guardarTaller(taller)
            cargarDashboard()
        }
    }

    fun eliminarTaller(id: Long) {
        viewModelScope.launch {
            adminRepository.eliminarTaller(id)
            cargarDashboard()
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
