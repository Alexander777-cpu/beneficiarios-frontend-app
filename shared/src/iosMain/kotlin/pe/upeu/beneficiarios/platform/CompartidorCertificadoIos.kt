package pe.upeu.beneficiarios.platform

import pe.upeu.beneficiarios.domain.model.BeneficiarioCertificado
import pe.upeu.beneficiarios.domain.repository.CompartidorCertificado

class CompartidorCertificadoIos : CompartidorCertificado {
    override fun compartirCertificado(certificado: BeneficiarioCertificado) {}
    override fun exportarExcelCsv(nombreModulo: String, cabeceras: List<String>, filas: List<List<String>>) {}
    override fun exportarPdfTabla(nombreModulo: String, cabeceras: List<String>, filas: List<List<String>>) {}
}
