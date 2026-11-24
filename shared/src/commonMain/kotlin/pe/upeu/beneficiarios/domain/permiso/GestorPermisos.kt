package pe.upeu.beneficiarios.domain.permiso

enum class Permiso {
    NOTIFICACIONES,
    ALMACENAMIENTO
}

sealed interface EstadoPermiso {
    data object Concedido : EstadoPermiso
    data object Denegado : EstadoPermiso
    data object DenegadoParaSiempre : EstadoPermiso
}

interface GestorPermisos {
    suspend fun estado(p: Permiso): EstadoPermiso
    suspend fun solicitar(p: Permiso): EstadoPermiso
    fun abrirAjustes()
}
