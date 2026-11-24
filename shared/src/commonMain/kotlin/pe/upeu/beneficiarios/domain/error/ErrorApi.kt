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

fun ErrorApi.aMensajeAmigable(): String {
    return when (this) {
        is ErrorApi.SinConexion, ErrorApi.TiempoAgotado ->
            "No se pudo conectar con el servidor. Verifica tu conexión a la red Wi-Fi del laboratorio e inténtalo nuevamente."
        is ErrorApi.NoAutenticado ->
            "Usuario o contraseña incorrectos. Verifica tus credenciales."
        is ErrorApi.SinPermiso ->
            "No tienes permisos para realizar esta acción."
        is ErrorApi.NoEncontrado ->
            "No se encontró el recurso solicitado en el servidor."
        is ErrorApi.Conflicto ->
            if (mensaje.isNotBlank()) mensaje else "Conflicto en la solicitud con el servidor."
        is ErrorApi.Validacion ->
            if (mensaje.isNotBlank()) mensaje else "Verifica los datos ingresados en el formulario."
        is ErrorApi.Servidor ->
            "Ocurrió un problema temporal en el servidor. Inténtalo en unos momentos."
    }
}

fun Throwable.aMensajeAmigable(): String {
    return if (this is ApiException) {
        this.error.aMensajeAmigable()
    } else {
        "Ocurrió un error inesperado. Por favor, inténtalo nuevamente."
    }
}
