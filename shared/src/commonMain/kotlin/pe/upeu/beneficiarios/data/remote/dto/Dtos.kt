package pe.upeu.beneficiarios.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PaginaResponseDto<T>(
    val contenido: List<T> = emptyList(),
    val pagina: Int = 0,
    val tamanio: Int = 50,
    val totalElementos: Long = 0,
    val totalPaginas: Int = 0,
    val ultima: Boolean = true
)

@Serializable
data class ErrorResponseDto(
    val timestamp: String? = null,
    val status: Int = 0,
    val error: String? = null,
    val message: String? = null,
    val path: String? = null,
    val validationErrors: Map<String, String>? = null
)

@Serializable
data class LoginRequestDto(
    val username: String,
    val password: String
)

@Serializable
data class LoginResponseDto(
    val token: String,
    val tipo: String = "Bearer",
    val expiraEnSegundos: Long = 86400,
    val username: String,
    val nombreCompleto: String? = null,
    val facultadId: Long? = null,
    val proyectoId: Long? = null,
    val roles: List<String> = emptyList(),
    val privilegios: List<String> = emptyList()
)

@Serializable
data class FacultadResponseDto(
    val id: Long,
    val nombre: String
)

@Serializable
data class ProyectoResponseDto(
    val id: Long,
    val nombre: String,
    val facultadId: Long? = null,
    val facultadNombre: String? = null
)

@Serializable
data class TallerResponseDto(
    val id: Long,
    val proyectoTallerId: Long,
    val nombre: String,
    val proyectoId: Long? = null,
    val proyectoNombre: String? = null,
    val facultadId: Long? = null,
    val facultadNombre: String? = null
)

@Serializable
data class BeneficiarioRequestDto(
    val tipoBeneficiario: String,
    val nombres: String,
    val apellidoPaterno: String,
    val apellidoMaterno: String,
    val telefono: String? = null,
    val edad: Int? = null,
    val gradoEstudios: String? = null,
    val estadoCivil: String? = null,
    val tutorNombre: String? = null,
    val tallaPolo: String? = null,
    val tallaPantalon: String? = null,
    val tallaCalzado: Int? = null,
    val proyectoTallerId: Long
)

@Serializable
data class BeneficiarioResponseDto(
    val id: Long,
    val tipoBeneficiario: String,
    val nombres: String,
    val apellidoPaterno: String,
    val apellidoMaterno: String,
    val telefono: String? = null,
    val edad: Int? = null,
    val gradoEstudios: String? = null,
    val estadoCivil: String? = null,
    val tutorNombre: String? = null,
    val tallaPolo: String? = null,
    val tallaPantalon: String? = null,
    val tallaCalzado: Int? = null,
    val proyectoTallerId: Long,
    val tallerNombre: String? = null,
    val proyectoId: Long? = null,
    val proyectoNombre: String? = null,
    val facultadId: Long? = null,
    val facultadNombre: String? = null,
    val fechaRegistro: String? = null
)

@Serializable
data class AsistenciaItemDto(
    val beneficiarioId: Long,
    val nombres: String,
    val apellidos: String,
    val tipoBeneficiario: String,
    val asistio: Boolean,
    val totalAsistenciasHistoricas: Long,
    val tallerNombre: String? = null,
    val proyectoNombre: String? = null,
    val facultadNombre: String? = null
)

@Serializable
data class GuardarAsistenciaRequestDto(
    val proyectoTallerId: Long,
    val fecha: String,
    val detalles: List<DetalleAsistenciaDto>
)

@Serializable
data class DetalleAsistenciaDto(
    val beneficiarioId: Long,
    val asistio: Boolean
)

@Serializable
data class BeneficiarioCertificadoDto(
    val id: Long,
    val nombres: String,
    val apellidoPaterno: String,
    val apellidoMaterno: String,
    val tallerNombre: String? = null,
    val proyectoNombre: String? = null,
    val facultadNombre: String? = null,
    val totalAsistencias: Long,
    val aptoCertificado: Boolean
)
