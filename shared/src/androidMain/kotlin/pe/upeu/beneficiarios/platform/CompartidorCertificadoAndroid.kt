package pe.upeu.beneficiarios.platform

import android.content.Context
import android.content.Intent
import pe.upeu.beneficiarios.domain.model.BeneficiarioCertificado
import pe.upeu.beneficiarios.domain.repository.CompartidorCertificado

class CompartidorCertificadoAndroid(private val context: Context) : CompartidorCertificado {
    override fun compartirCertificado(certificado: BeneficiarioCertificado) {
        val texto = """
            UNIVERSIDAD PERUANA UNIÓN - CONSTANCIA DE PARTICIPACIÓN
            
            Se certifica que ${certificado.nombres} ${certificado.apellidoPaterno} ${certificado.apellidoMaterno}
            ha completado satisfactoriamente el taller '${certificado.tallerNombre ?: "Asignado"}'
            del proyecto '${certificado.proyectoNombre ?: "UPeU"}' con un total de ${certificado.totalAsistencias} asistencias.
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Certificado UPeU - ${certificado.nombres}")
            putExtra(Intent.EXTRA_TEXT, texto)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Compartir Certificado UPeU").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }
}
