package pe.upeu.beneficiarios.data.repository

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import pe.upeu.beneficiarios.data.remote.dto.FacultadResponseDto
import pe.upeu.beneficiarios.data.remote.dto.PaginaResponseDto
import pe.upeu.beneficiarios.data.remote.dto.ProyectoResponseDto
import pe.upeu.beneficiarios.data.remote.dto.TallerResponseDto
import pe.upeu.beneficiarios.data.remote.ejecutarLlamada
import pe.upeu.beneficiarios.domain.model.Facultad
import pe.upeu.beneficiarios.domain.model.Proyecto
import pe.upeu.beneficiarios.domain.model.TallerAsignado
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro
import pe.upeu.beneficiarios.domain.repository.CatalogoRepository

class CatalogoRepositoryImpl(
    private val client: HttpClient,
    private val almacenSeguro: AlmacenSeguro
) : CatalogoRepository {

    override suspend fun listarTalleres(proyectoId: Long?, facultadId: Long?): Result<List<TallerAsignado>> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            val res: PaginaResponseDto<TallerResponseDto> = ejecutarLlamada {
                client.get("$baseUrl/api/v1/talleres") {
                    proyectoId?.let { parameter("proyectoId", it) }
                    facultadId?.let { parameter("facultadId", it) }
                    parameter("pagina", 0)
                    parameter("tamanio", 100)
                }
            }
            res.contenido.map { dto ->
                TallerAsignado(
                    id = dto.id,
                    proyectoTallerId = dto.proyectoTallerId,
                    nombre = dto.nombre,
                    proyectoId = dto.proyectoId,
                    proyectoNombre = dto.proyectoNombre,
                    facultadId = dto.facultadId,
                    facultadNombre = dto.facultadNombre
                )
            }
        }
    }

    override suspend fun listarFacultades(): Result<List<Facultad>> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            val res: PaginaResponseDto<FacultadResponseDto> = ejecutarLlamada {
                client.get("$baseUrl/api/v1/facultades") {
                    parameter("pagina", 0)
                    parameter("tamanio", 50)
                }
            }
            res.contenido.map { Facultad(id = it.id, nombre = it.nombre) }
        }
    }

    override suspend fun listarProyectos(facultadId: Long?): Result<List<Proyecto>> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            val res: PaginaResponseDto<ProyectoResponseDto> = ejecutarLlamada {
                client.get("$baseUrl/api/v1/proyectos") {
                    facultadId?.let { parameter("facultadId", it) }
                    parameter("pagina", 0)
                    parameter("tamanio", 50)
                }
            }
            res.contenido.map { dto ->
                Proyecto(
                    id = dto.id,
                    nombre = dto.nombre,
                    facultadId = dto.facultadId,
                    facultadNombre = dto.facultadNombre
                )
            }
        }
    }
}
