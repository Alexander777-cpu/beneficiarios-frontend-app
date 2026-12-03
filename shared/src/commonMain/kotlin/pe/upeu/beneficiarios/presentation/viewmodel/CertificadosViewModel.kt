package pe.upeu.beneficiarios.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pe.upeu.beneficiarios.domain.error.aMensajeAmigable
import pe.upeu.beneficiarios.domain.model.BeneficiarioCertificado
import pe.upeu.beneficiarios.domain.repository.AdminRepository
import pe.upeu.beneficiarios.domain.repository.AsistenciaRepository
import pe.upeu.beneficiarios.domain.repository.BeneficiarioRepository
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
    private val beneficiarioRepository: BeneficiarioRepository,
    private val asistenciaRepository: AsistenciaRepository,
    private val adminRepository: AdminRepository,
    private val compartidorCertificado: CompartidorCertificado
) : ViewModel() {

    private val _uiState = MutableStateFlow(CertificadosState())
    val uiState = _uiState.asStateFlow()

    init {
        cargarCertificados()
    }

    private fun observarBeneficiariosCertificados() {
        viewModelScope.launch {
            beneficiarioRepository.observarBeneficiarios().collect { benes ->
                val listaCerts = benes.map { b ->
                    val asistencias = asistenciaRepository.obtenerAsistenciasAcumuladas(b.id)
                    BeneficiarioCertificado(
                        id = b.id,
                        nombres = b.nombres,
                        apellidoPaterno = b.apellidoPaterno,
                        apellidoMaterno = b.apellidoMaterno,
                        tallerNombre = b.tallerNombre ?: "Taller",
                        proyectoNombre = b.proyectoNombre ?: "Proyecto",
                        facultadNombre = b.facultadNombre ?: "UPeU",
                        totalAsistencias = asistencias,
                        aptoCertificado = asistencias >= 5L
                    )
                }
                _uiState.update { it.copy(certificados = listaCerts) }
            }
        }
    }

    fun cargarCertificados() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorMensaje = null) }
            val res = certificadoRepository.listarCertificados()
            res.onSuccess { lista ->
                _uiState.update { it.copy(cargando = false, certificados = lista) }
            }.onFailure { ex ->
                _uiState.update { it.copy(cargando = false, certificados = emptyList(), errorMensaje = ex.aMensajeAmigable()) }
            }
        }
    }

    fun emitirCertificado(beneficiarioId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorMensaje = null) }
            certificadoRepository.emitirCertificado(beneficiarioId).onSuccess { cert ->
                _uiState.update { it.copy(cargando = false, certificadoEmitido = cert) }
            }.onFailure { ex ->
                _uiState.update { it.copy(cargando = false, errorMensaje = ex.aMensajeAmigable()) }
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
