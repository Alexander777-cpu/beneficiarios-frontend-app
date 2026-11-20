package pe.upeu.beneficiarios.platform

import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import pe.upeu.beneficiarios.domain.model.BeneficiarioCertificado
import pe.upeu.beneficiarios.domain.repository.CompartidorCertificado

class CompartidorCertificadoIos : CompartidorCertificado {
    override fun compartirCertificado(certificado: BeneficiarioCertificado) {
        val texto = """
            UNIVERSIDAD PERUANA UNIÓN - CONSTANCIA DE PARTICIPACIÓN
            
            Se certifica que ${certificado.nombres} ${certificado.apellidoPaterno} ${certificado.apellidoMaterno}
            ha completado satisfactoriamente el taller '${certificado.tallerNombre ?: "Asignado"}'
            del proyecto '${certificado.proyectoNombre ?: "UPeU"}' con un total de ${certificado.totalAsistencias} asistencias.
        """.trimIndent()

        val activityViewController = UIActivityViewController(
            activityItems = listOf(texto),
            applicationActivities = null
        )

        val rootViewController = UIApplication.sharedApplication.keyWindow?.rootViewController
        rootViewController?.presentViewController(activityViewController, animated = true, completion = null)
    }
}
