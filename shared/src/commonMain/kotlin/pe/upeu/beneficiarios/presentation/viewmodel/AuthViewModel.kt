package pe.upeu.beneficiarios.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pe.upeu.beneficiarios.domain.error.ApiException
import pe.upeu.beneficiarios.domain.model.Sesion
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro
import pe.upeu.beneficiarios.domain.repository.AuthRepository

data class AuthState(
    val cargando: Boolean = false,
    val sesion: Sesion? = null,
    val error: String? = null,
    val baseUrl: String = "http://10.0.2.2:8080"
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val almacenSeguro: AlmacenSeguro
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthState(baseUrl = almacenSeguro.obtenerBaseUrl()))
    val uiState = _uiState.asStateFlow()

    init {
        verificarSesion()
    }

    fun verificarSesion() {
        viewModelScope.launch {
            val sesionLocal = almacenSeguro.obtenerSesion()
            if (sesionLocal != null) {
                _uiState.update { it.copy(sesion = sesionLocal) }
            }
        }
    }

    fun login(username: String, pass: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            val res = authRepository.login(username, pass)
            res.onSuccess { sesion ->
                _uiState.update { it.copy(cargando = false, sesion = sesion, error = null) }
            }.onFailure { ex ->
                val errorMsg = if (ex is ApiException) {
                    ex.error.toString()
                } else ex.message ?: "Error al iniciar sesión"
                _uiState.update { it.copy(cargando = false, error = errorMsg) }
            }
        }
    }

    fun actualizarBaseUrl(newUrl: String) {
        val urlLimpia = newUrl.trim().removeSuffix("/")
        almacenSeguro.guardarBaseUrl(urlLimpia)
        _uiState.update { it.copy(baseUrl = urlLimpia) }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { it.copy(sesion = null, error = null) }
        }
    }

    fun limpiarError() {
        _uiState.update { it.copy(error = null) }
    }
}
