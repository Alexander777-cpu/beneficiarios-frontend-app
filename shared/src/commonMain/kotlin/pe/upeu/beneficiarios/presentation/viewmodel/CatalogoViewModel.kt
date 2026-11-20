package pe.upeu.beneficiarios.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pe.upeu.beneficiarios.domain.model.Facultad
import pe.upeu.beneficiarios.domain.model.Proyecto
import pe.upeu.beneficiarios.domain.model.TallerAsignado
import pe.upeu.beneficiarios.domain.repository.CatalogoRepository

data class CatalogoState(
    val facultades: List<Facultad> = emptyList(),
    val proyectos: List<Proyecto> = emptyList(),
    val talleres: List<TallerAsignado> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

class CatalogoViewModel(
    private val catalogoRepository: CatalogoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogoState())
    val uiState = _uiState.asStateFlow()

    init {
        cargarTodo()
    }

    fun cargarTodo() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            val facRes = catalogoRepository.listarFacultades()
            val proyRes = catalogoRepository.listarProyectos()
            val talRes = catalogoRepository.listarTalleres()

            _uiState.update { state ->
                state.copy(
                    cargando = false,
                    facultades = facRes.getOrDefault(emptyList()),
                    proyectos = proyRes.getOrDefault(emptyList()),
                    talleres = talRes.getOrDefault(emptyList())
                )
            }
        }
    }
}
