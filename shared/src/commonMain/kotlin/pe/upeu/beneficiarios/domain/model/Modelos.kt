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

@Serializable
data class DashboardResumen(
    val totalBeneficiarios: Long = 0,
    val totalProyectos: Long = 0,
    val totalTalleres: Long = 0,
    val totalFacultades: Long = 0
)

@Serializable
data class UsuarioItem(
    val id: Long,
    val username: String,
    val nombreCompleto: String,
    val rol: String,
    val facultadId: Long? = null,
    val facultadNombre: String? = null,
    val proyectoId: Long? = null,
    val proyectoNombre: String? = null,
    @kotlinx.serialization.Transient val password: String = "",
    val activo: Boolean = true
)

@Serializable
data class AuditoriaItem(
    val id: Long,
    val fechaHora: String,
    val usuarioResponsable: String,
    val accion: String,
    val modulo: String,
    val detalle: String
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
