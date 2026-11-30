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
        observarBeneficiariosCertificados()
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
                if (lista.isNotEmpty()) {
                    _uiState.update { it.copy(cargando = false, certificados = lista) }
                } else {
                    _uiState.update { it.copy(cargando = false) }
                }
            }.onFailure {
                _uiState.update { it.copy(cargando = false) }
            }
        }
    }

    fun emitirCertificado(beneficiarioId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorMensaje = null) }
            val item = _uiState.value.certificados.find { it.id == beneficiarioId }
            if (item != null) {
                _uiState.update { it.copy(cargando = false, certificadoEmitido = item) }
                adminRepository.registrarAuditoria("EMITIO", "CERTIFICADOS", "Se emitió la constancia A4 para ${item.nombres} ${item.apellidoPaterno}")
            } else {
                val res = certificadoRepository.emitirCertificado(beneficiarioId)
                res.onSuccess { cert ->
                    _uiState.update { it.copy(cargando = false, certificadoEmitido = cert) }
                    adminRepository.registrarAuditoria("EMITIO", "CERTIFICADOS", "Se emitió la constancia A4 para ${cert.nombres} ${cert.apellidoPaterno}")
                }.onFailure { ex ->
                    val msg = ex.aMensajeAmigable()
                    _uiState.update { it.copy(cargando = false, errorMensaje = msg) }
                }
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
