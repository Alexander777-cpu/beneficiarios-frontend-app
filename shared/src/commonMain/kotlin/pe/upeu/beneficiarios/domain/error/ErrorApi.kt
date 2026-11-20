package pe.upeu.beneficiarios.domain.error

sealed interface ErrorApi {
    data class Validacion(val mensaje: String, val campos: Map<String, String>) : ErrorApi
    object NoAutenticado : ErrorApi
    data class SinPermiso(val mensaje: String) : ErrorApi
    object NoEncontrado : ErrorApi
    data class Conflicto(val mensaje: String) : ErrorApi
    data class Servidor(val codigo: Int, val mensaje: String) : ErrorApi
    object SinConexion : ErrorApi
    object TiempoAgotado : ErrorApi
}

class ApiException(val error: ErrorApi) : Exception(error.toString())
