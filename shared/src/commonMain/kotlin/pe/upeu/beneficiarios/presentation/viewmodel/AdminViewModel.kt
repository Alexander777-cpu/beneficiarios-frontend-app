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
            val textoExito = if (usuario.id == 0L) "Usuario registrado con éxito" else "Usuario actualizado con éxito"
            adminRepository.guardarUsuario(usuario)
                .onSuccess {
                    _uiState.update { it.copy(cargando = false, mensaje = textoExito) }
                    cargarUsuarios()
                }.onFailure { ex ->
                    _uiState.update { it.copy(cargando = false, mensaje = ex.message ?: "Error al guardar usuario") }
                }
        }
    }

    fun eliminarUsuario(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensaje = null) }
            adminRepository.eliminarUsuario(id)
                .onSuccess {
                    _uiState.update { it.copy(cargando = false, mensaje = "Usuario eliminado con éxito") }
                    cargarUsuarios()
                }.onFailure { ex ->
                    _uiState.update { it.copy(cargando = false, mensaje = ex.message ?: "Error al eliminar usuario") }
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
            _uiState.update { it.copy(cargando = true, mensaje = null) }
            val textoExito = if (facultad.id == 0L) "Facultad registrada con éxito" else "Facultad actualizada con éxito"
            adminRepository.guardarFacultad(facultad)
                .onSuccess {
                    _uiState.update { it.copy(cargando = false, mensaje = textoExito) }
                    cargarDashboard()
                }.onFailure { ex ->
                    _uiState.update { it.copy(cargando = false, mensaje = ex.message ?: "Error al guardar facultad") }
                }
        }
    }

    fun eliminarFacultad(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensaje = null) }
            adminRepository.eliminarFacultad(id)
                .onSuccess {
                    _uiState.update { it.copy(cargando = false, mensaje = "Facultad eliminada con éxito") }
                    cargarDashboard()
                }.onFailure { ex ->
                    _uiState.update { it.copy(cargando = false, mensaje = ex.message ?: "No se puede eliminar la facultad porque tiene proyectos vinculados.") }
                }
        }
    }

    fun guardarProyecto(proyecto: Proyecto) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensaje = null) }
            val textoExito = if (proyecto.id == 0L) "Proyecto registrado con éxito" else "Proyecto actualizado con éxito"
            adminRepository.guardarProyecto(proyecto)
                .onSuccess {
                    _uiState.update { it.copy(cargando = false, mensaje = textoExito) }
                    cargarDashboard()
                }.onFailure { ex ->
                    _uiState.update { it.copy(cargando = false, mensaje = ex.message ?: "Error al guardar proyecto") }
                }
        }
    }

    fun eliminarProyecto(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensaje = null) }
            adminRepository.eliminarProyecto(id)
                .onSuccess {
                    _uiState.update { it.copy(cargando = false, mensaje = "Proyecto eliminado con éxito") }
                    cargarDashboard()
                }.onFailure { ex ->
                    _uiState.update { it.copy(cargando = false, mensaje = ex.message ?: "No se puede eliminar el proyecto porque tiene talleres vinculados.") }
                }
        }
    }

    fun guardarTaller(taller: TallerAsignado) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensaje = null) }
            val textoExito = if (taller.id == 0L) "Taller registrado con éxito" else "Taller actualizado con éxito"
            adminRepository.guardarTaller(taller)
                .onSuccess {
                    _uiState.update { it.copy(cargando = false, mensaje = textoExito) }
                    cargarDashboard()
                }.onFailure { ex ->
                    _uiState.update { it.copy(cargando = false, mensaje = ex.message ?: "Error al guardar taller") }
                }
        }
    }

    fun eliminarTaller(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensaje = null) }
            adminRepository.eliminarTaller(id)
                .onSuccess {
                    _uiState.update { it.copy(cargando = false, mensaje = "Taller eliminado con éxito") }
                    cargarDashboard()
                }.onFailure { ex ->
                    _uiState.update { it.copy(cargando = false, mensaje = ex.message ?: "Error al eliminar taller") }
                }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
