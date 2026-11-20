package pe.upeu.beneficiarios.domain.usecase

import pe.upeu.beneficiarios.domain.error.ErrorApi
import pe.upeu.beneficiarios.domain.model.Beneficiario

object ValidadorBeneficiario {
    fun validar(beneficiario: Beneficiario): ErrorApi.Validacion? {
        val errores = mutableMapOf<String, String>()

        if (beneficiario.nombres.trim().length < 2) {
            errores["nombres"] = "Los nombres deben tener al menos 2 caracteres"
        }
        if (beneficiario.apellidoPaterno.trim().length < 2) {
            errores["apellidoPaterno"] = "El apellido paterno debe tener al menos 2 caracteres"
        }
        if (beneficiario.apellidoMaterno.trim().length < 2) {
            errores["apellidoMaterno"] = "El apellido materno debe tener al menos 2 caracteres"
        }

        beneficiario.telefono?.takeIf { it.isNotBlank() }?.let { tel ->
            if (!tel.matches(Regex("^[0-9]{9}$"))) {
                errores["telefono"] = "El teléfono debe contener exactamente 9 dígitos"
            }
        }

        beneficiario.edad?.let { edad ->
            if (edad !in 0..120) {
                errores["edad"] = "La edad debe estar entre 0 y 120 años"
            }
        }

        beneficiario.tallaCalzado?.let { calzado ->
            if (calzado !in 15..55) {
                errores["tallaCalzado"] = "La talla de calzado debe estar entre 15 y 55"
            }
        }

        if (beneficiario.proyectoTallerId <= 0) {
            errores["proyectoTallerId"] = "Debe seleccionar un taller asignado"
        }

        return if (errores.isNotEmpty()) {
            ErrorApi.Validacion("Errores de validación en el formulario", errores)
        } else {
            null
        }
    }
}
