package pe.upeu.beneficiarios.data.repository

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import pe.upeu.beneficiarios.data.remote.dto.AsistenciaItemDto
import pe.upeu.beneficiarios.data.remote.dto.DetalleAsistenciaDto
import pe.upeu.beneficiarios.data.remote.dto.GuardarAsistenciaRequestDto
import pe.upeu.beneficiarios.data.remote.ejecutarLlamada
import pe.upeu.beneficiarios.domain.model.AsistenciaItem
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro
import pe.upeu.beneficiarios.domain.repository.AsistenciaRepository

class AsistenciaRepositoryImpl(
    private val client: HttpClient,
    private val almacenSeguro: AlmacenSeguro
) : AsistenciaRepository {

    override suspend fun obtenerPlanilla(proyectoTallerId: Long, fecha: String): Result<List<AsistenciaItem>> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            val res: List<AsistenciaItemDto> = ejecutarLlamada {
                client.get("$baseUrl/api/v1/asistencias/planilla/$proyectoTallerId") {
                    parameter("fecha", fecha)
                }
            }
            res.map { dto ->
                AsistenciaItem(
                    beneficiarioId = dto.beneficiarioId,
                    nombres = dto.nombres,
                    apellidos = dto.apellidos,
                    tipoBeneficiario = dto.tipoBeneficiario,
                    asistio = dto.asistio,
                    totalAsistenciasHistoricas = dto.totalAsistenciasHistoricas,
                    tallerNombre = dto.tallerNombre,
                    proyectoNombre = dto.proyectoNombre,
                    facultadNombre = dto.facultadNombre
                )
            }
        }
    }

    override suspend fun guardarAsistencia(
        proyectoTallerId: Long,
        fecha: String,
        detalles: List<Pair<Long, Boolean>>
    ): Result<Unit> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            val request = GuardarAsistenciaRequestDto(
                proyectoTallerId = proyectoTallerId,
                fecha = fecha,
                detalles = detalles.map { DetalleAsistenciaDto(beneficiarioId = it.first, asistio = it.second) }
            )
            ejecutarLlamada<Unit> {
                client.post("$baseUrl/api/v1/asistencias/guardar") {
                    contentType(ContentType.Application.Json)
                    setBody(request)
                }
            }
        }
    }
}
