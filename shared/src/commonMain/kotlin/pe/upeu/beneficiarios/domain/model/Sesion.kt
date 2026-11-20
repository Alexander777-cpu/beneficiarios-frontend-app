package pe.upeu.beneficiarios.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Sesion(
    val token: String,
    val username: String,
    val nombreCompleto: String? = null,
    val facultadId: Long? = null,
    val proyectoId: Long? = null,
    val roles: List<String> = emptyList(),
    val privilegios: List<String> = emptyList()
) {
    fun puede(privilegio: String): Boolean = privilegios.contains(privilegio)
    val esSuperAdmin: Boolean get() = roles.contains("SUPER_ADMIN")
    val esLiderDocente: Boolean get() = roles.contains("LIDER_DOCENTE")
    val esLiderEstudiante: Boolean get() = roles.contains("LIDER_ESTUDIANTE")
}
