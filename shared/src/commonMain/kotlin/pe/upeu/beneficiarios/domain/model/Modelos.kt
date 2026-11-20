package pe.upeu.beneficiarios.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class TallerAsignado(
    val id: Long,
    val proyectoTallerId: Long,
    val nombre: String,
    val proyectoId: Long? = null,
    val proyectoNombre: String? = null,
    val facultadId: Long? = null,
    val facultadNombre: String? = null
)

@Serializable
data class Facultad(
    val id: Long,
    val nombre: String
)

@Serializable
data class Proyecto(
    val id: Long,
    val nombre: String,
    val facultadId: Long? = null,
    val facultadNombre: String? = null
)

@Serializable
data class AsistenciaItem(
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
data class BeneficiarioCertificado(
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

data class EstadoSync(
    val sincronizando: Boolean = false,
    val pendientes: Int = 0,
    val ultimoSync: String? = null,
    val mensajeError: String? = null
)

data class EstadoPermiso(
    val concedido: Boolean,
    val mensaje: String? = null
)
