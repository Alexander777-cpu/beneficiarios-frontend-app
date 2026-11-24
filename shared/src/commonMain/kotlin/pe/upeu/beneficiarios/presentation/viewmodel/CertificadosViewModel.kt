package pe.upeu.beneficiarios.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pe.upeu.beneficiarios.domain.error.aMensajeAmigable
import pe.upeu.beneficiarios.domain.model.BeneficiarioCertificado
import pe.upeu.beneficiarios.domain.repository.CertificadoRepository
import pe.upeu.beneficiarios.domain.repository.CompartidorCertificado

data class CertificadosState(
    val certificados: List<BeneficiarioCertificado> = emptyList(),
    val cargando: Boolean = false,
    val certificadoEmitido: BeneficiarioCertificado? = null,
    val errorMensaje: String? = null
)

class CertificadosViewModel(
    private val certificadoRepository: CertificadoRepository,
    private val compartidorCertificado: CompartidorCertificado
) : ViewModel() {

    private val _uiState = MutableStateFlow(CertificadosState())
    val uiState = _uiState.asStateFlow()

    init {
        cargarCertificados()
    }

    fun cargarCertificados() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorMensaje = null) }
            val res = certificadoRepository.listarCertificados()
            res.onSuccess { lista ->
                _uiState.update { it.copy(cargando = false, certificados = lista) }
            }.onFailure { ex ->
                val msg = ex.aMensajeAmigable()
                _uiState.update { it.copy(cargando = false, errorMensaje = msg) }
            }
        }
    }

    fun emitirCertificado(beneficiarioId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorMensaje = null) }
            val res = certificadoRepository.emitirCertificado(beneficiarioId)
            res.onSuccess { cert ->
                _uiState.update { it.copy(cargando = false, certificadoEmitido = cert) }
                cargarCertificados()
            }.onFailure { ex ->
                val msg = ex.aMensajeAmigable()
                _uiState.update { it.copy(cargando = false, errorMensaje = msg) }
            }
        }
    }

    fun compartirCertificado(certificado: BeneficiarioCertificado) {
        compartidorCertificado.compartirCertificado(certificado)
    }

    fun limpiarEmitido() {
        _uiState.update { it.copy(certificadoEmitido = null, errorMensaje = null) }
    }
}
