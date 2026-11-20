package pe.upeu.beneficiarios.data.repository

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import pe.upeu.beneficiarios.data.remote.dto.BeneficiarioCertificadoDto
import pe.upeu.beneficiarios.data.remote.ejecutarLlamada
import pe.upeu.beneficiarios.domain.model.BeneficiarioCertificado
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro
import pe.upeu.beneficiarios.domain.repository.CertificadoRepository

class CertificadoRepositoryImpl(
    private val client: HttpClient,
    private val almacenSeguro: AlmacenSeguro
) : CertificadoRepository {

    override suspend fun listarCertificados(): Result<List<BeneficiarioCertificado>> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            val res: List<BeneficiarioCertificadoDto> = ejecutarLlamada {
                client.get("$baseUrl/api/v1/certificados/beneficiarios")
            }
            res.map { dto ->
                BeneficiarioCertificado(
                    id = dto.id,
                    nombres = dto.nombres,
                    apellidoPaterno = dto.apellidoPaterno,
                    apellidoMaterno = dto.apellidoMaterno,
                    tallerNombre = dto.tallerNombre,
                    proyectoNombre = dto.proyectoNombre,
                    facultadNombre = dto.facultadNombre,
                    totalAsistencias = dto.totalAsistencias,
                    aptoCertificado = dto.aptoCertificado
                )
            }
        }
    }

    override suspend fun emitirCertificado(beneficiarioId: Long): Result<BeneficiarioCertificado> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            val dto: BeneficiarioCertificadoDto = ejecutarLlamada {
                client.post("$baseUrl/api/v1/certificados/$beneficiarioId/emitir")
            }
            BeneficiarioCertificado(
                id = dto.id,
                nombres = dto.nombres,
                apellidoPaterno = dto.apellidoPaterno,
                apellidoMaterno = dto.apellidoMaterno,
                tallerNombre = dto.tallerNombre,
                proyectoNombre = dto.proyectoNombre,
                facultadNombre = dto.facultadNombre,
                totalAsistencias = dto.totalAsistencias,
                aptoCertificado = dto.aptoCertificado
            )
        }
    }
}
