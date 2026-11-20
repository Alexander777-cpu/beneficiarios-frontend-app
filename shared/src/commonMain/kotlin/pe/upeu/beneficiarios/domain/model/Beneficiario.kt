package pe.upeu.beneficiarios.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Beneficiario(
    val id: Long = 0,
    val tipoBeneficiario: String = "NINO",
    val nombres: String = "",
    val apellidoPaterno: String = "",
    val apellidoMaterno: String = "",
    val telefono: String? = null,
    val edad: Int? = null,
    val gradoEstudios: String? = null,
    val estadoCivil: String? = null,
    val tutorNombre: String? = null,
    val tallaPolo: String? = null,
    val tallaPantalon: String? = null,
    val tallaCalzado: Int? = null,
    val proyectoTallerId: Long = 0,
    val tallerNombre: String? = null,
    val proyectoId: Long? = null,
    val proyectoNombre: String? = null,
    val facultadId: Long? = null,
    val facultadNombre: String? = null,
    val fechaRegistro: String? = null,
    val pendiente: Boolean = false,
    val intentosSync: Int = 0,
    val errorSync: String? = null
)
