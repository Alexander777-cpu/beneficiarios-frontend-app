package pe.upeu.beneficiarios.data.repository

import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import pe.upeu.beneficiarios.data.remote.dto.FacultadResponseDto
import pe.upeu.beneficiarios.data.remote.dto.PaginaResponseDto
import pe.upeu.beneficiarios.data.remote.dto.ProyectoResponseDto
import pe.upeu.beneficiarios.data.remote.dto.TallerResponseDto
import pe.upeu.beneficiarios.data.remote.ejecutarLlamada
import pe.upeu.beneficiarios.domain.model.AuditoriaItem
import pe.upeu.beneficiarios.domain.model.DashboardResumen
import pe.upeu.beneficiarios.domain.model.Facultad
import pe.upeu.beneficiarios.domain.model.Proyecto
import pe.upeu.beneficiarios.domain.model.TallerAsignado
import pe.upeu.beneficiarios.domain.model.UsuarioItem
import pe.upeu.beneficiarios.domain.repository.AdminRepository
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro

class AdminRepositoryImpl(
    private val client: HttpClient,
    private val almacenSeguro: AlmacenSeguro
) : AdminRepository {

    private val facultadesMemoria = mutableListOf(
        Facultad(1, "FIA - Facultad de Ingeniería y Arquitectura"),
        Facultad(2, "FCS - Facultad de Ciencias de la Salud"),
        Facultad(3, "FACIHED - Facultad de Ciencias Humanas y Educación")
    )

    private val proyectosMemoria = mutableListOf(
        Proyecto(1, "Alfabetizacion Digital Comunitaria", 1L, "FIA - Facultad de Ingeniería y Arquitectura"),
        Proyecto(2, "Robotica Educativa Escolar", 1L, "FIA - Facultad de Ingeniería y Arquitectura"),
        Proyecto(3, "Prevencion y Nutricion Infantil", 2L, "FCS - Facultad de Ciencias de la Salud")
    )

    private val talleresMemoria = mutableListOf(
        TallerAsignado(1, 101L, "Ofimatica Basica y Ciudadania Digital", 1L, "Alfabetizacion Digital Comunitaria", 1L, "FIA - Facultad de Ingeniería y Arquitectura"),
        TallerAsignado(2, 102L, "Introduccion a la Programacion por Bloques", 2L, "Robotica Educativa Escolar", 1L, "FIA - Facultad de Ingeniería y Arquitectura"),
        TallerAsignado(3, 103L, "Alimentacion Saludable en Familia", 3L, "Prevencion y Nutricion Infantil", 2L, "FCS - Facultad de Ciencias de la Salud")
    )

    private val usuariosMemoria = mutableListOf(
        UsuarioItem(1, "admin", "Administrador General", "SUPER_ADMIN", null, "Global", null, "Global", true),
        UsuarioItem(2, "docente_fia", "Docente Lider FIA", "LIDER_DOCENTE", 1L, "FIA", 1L, "Alfabetizacion Digital Comunitaria", true),
        UsuarioItem(3, "estudiante1", "Estudiante Lider FCS", "LIDER_ESTUDIANTE", 2L, "FCS", 3L, "Prevencion y Nutricion Infantil", true)
    )

    private val auditoriaMemoria = mutableListOf<AuditoriaItem>()

    override suspend fun obtenerDashboard(): Result<DashboardResumen> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            try {
                ejecutarLlamada<DashboardResumen> {
                    client.get("$baseUrl/api/v1/dashboard/resumen")
                }
            } catch (e: Exception) {
                DashboardResumen(
                    totalBeneficiarios = 0,
                    totalProyectos = proyectosMemoria.size.toLong(),
                    totalTalleres = talleresMemoria.size.toLong(),
                    totalFacultades = facultadesMemoria.size.toLong()
                )
            }
        }
    }

    override suspend fun listarUsuarios(): Result<List<UsuarioItem>> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            try {
                ejecutarLlamada<List<UsuarioItem>> {
                    client.get("$baseUrl/api/v1/usuarios")
                }
            } catch (e: Exception) {
                usuariosMemoria.toList()
            }
        }
    }

    override suspend fun guardarUsuario(usuario: UsuarioItem): Result<Unit> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            try {
                if (usuario.id == 0L) {
                    ejecutarLlamada<Unit> {
                        client.post("$baseUrl/api/v1/usuarios") {
                            contentType(ContentType.Application.Json)
                            setBody(usuario)
                        }
                    }
                } else {
                    ejecutarLlamada<Unit> {
                        client.put("$baseUrl/api/v1/usuarios/${usuario.id}") {
                            contentType(ContentType.Application.Json)
                            setBody(usuario)
                        }
                    }
                }
            } catch (e: Exception) {
                if (usuario.id == 0L) {
                    val nuevoId = (usuariosMemoria.maxOfOrNull { it.id } ?: 0L) + 1
                    usuariosMemoria.add(usuario.copy(id = nuevoId))
                } else {
                    val idx = usuariosMemoria.indexOfFirst { it.id == usuario.id }
                    if (idx != -1) {
                        usuariosMemoria[idx] = usuario
                    }
                }
            }
        }
    }

    override suspend fun eliminarUsuario(id: Long): Result<Unit> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            try {
                ejecutarLlamada<Unit> {
                    client.delete("$baseUrl/api/v1/usuarios/$id")
                }
            } catch (e: Exception) {
                usuariosMemoria.removeAll { it.id == id }
            }
        }
    }

    override suspend fun listarAuditoria(): Result<List<AuditoriaItem>> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            try {
                ejecutarLlamada<List<AuditoriaItem>> {
                    client.get("$baseUrl/api/v1/auditoria")
                }
            } catch (e: Exception) {
                auditoriaMemoria.toList()
            }
        }
    }

    override suspend fun registrarAuditoria(accion: String, modulo: String, detalle: String): Result<Unit> {
        return runCatching {
            val sesion = almacenSeguro.obtenerSesion()
            val item = AuditoriaItem(
                id = (auditoriaMemoria.maxOfOrNull { it.id } ?: 0L) + 1,
                fechaHora = "Hoy",
                usuarioResponsable = sesion?.username ?: "admin",
                accion = accion,
                modulo = modulo,
                detalle = detalle
            )
            auditoriaMemoria.add(0, item)
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            try {
                ejecutarLlamada<Unit> {
                    client.post("$baseUrl/api/v1/auditoria") {
                        contentType(ContentType.Application.Json)
                        setBody(item)
                    }
                }
            } catch (e: Exception) {
                // Keep local
            }
        }
    }

    override suspend fun listarFacultades(): Result<List<Facultad>> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            try {
                val res: PaginaResponseDto<FacultadResponseDto> = ejecutarLlamada {
                    client.get("$baseUrl/api/v1/facultades") {
                        parameter("pagina", 0)
                        parameter("tamanio", 50)
                    }
                }
                res.contenido.map { Facultad(id = it.id, nombre = it.nombre) }
            } catch (e: Exception) {
                facultadesMemoria.toList()
            }
        }
    }

    override suspend fun guardarFacultad(facultad: Facultad): Result<Unit> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            try {
                if (facultad.id == 0L) {
                    ejecutarLlamada<Unit> {
                        client.post("$baseUrl/api/v1/facultades") {
                            contentType(ContentType.Application.Json)
                            setBody(facultad)
                        }
                    }
                } else {
                    ejecutarLlamada<Unit> {
                        client.put("$baseUrl/api/v1/facultades/${facultad.id}") {
                            contentType(ContentType.Application.Json)
                            setBody(facultad)
                        }
                    }
                }
            } catch (e: Exception) {
                if (facultad.id == 0L) {
                    val nuevoId = (facultadesMemoria.maxOfOrNull { it.id } ?: 0L) + 1
                    facultadesMemoria.add(facultad.copy(id = nuevoId))
                } else {
                    val idx = facultadesMemoria.indexOfFirst { it.id == facultad.id }
                    if (idx != -1) {
                        facultadesMemoria[idx] = facultad
                    }
                }
            }
        }
    }

    override suspend fun eliminarFacultad(id: Long): Result<Unit> {
        return runCatching {
            val tieneProyectos = proyectosMemoria.any { it.facultadId == id }
            if (tieneProyectos) {
                throw Exception("No se puede eliminar la facultad porque tiene proyectos vinculados.")
            }
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            try {
                ejecutarLlamada<Unit> {
                    client.delete("$baseUrl/api/v1/facultades/$id")
                }
            } catch (e: Exception) {
                if (e.message?.contains("vinculados") == true) throw e
                facultadesMemoria.removeAll { it.id == id }
            }
        }
    }

    override suspend fun listarProyectos(facultadId: Long?): Result<List<Proyecto>> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            try {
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
            } catch (e: Exception) {
                proyectosMemoria.filter { p -> facultadId == null || p.facultadId == facultadId }
            }
        }
    }

    override suspend fun guardarProyecto(proyecto: Proyecto): Result<Unit> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            try {
                if (proyecto.id == 0L) {
                    ejecutarLlamada<Unit> {
                        client.post("$baseUrl/api/v1/proyectos") {
                            contentType(ContentType.Application.Json)
                            setBody(proyecto)
                        }
                    }
                } else {
                    ejecutarLlamada<Unit> {
                        client.put("$baseUrl/api/v1/proyectos/${proyecto.id}") {
                            contentType(ContentType.Application.Json)
                            setBody(proyecto)
                        }
                    }
                }
            } catch (e: Exception) {
                if (proyecto.id == 0L) {
                    val nuevoId = (proyectosMemoria.maxOfOrNull { it.id } ?: 0L) + 1
                    proyectosMemoria.add(proyecto.copy(id = nuevoId))
                } else {
                    val idx = proyectosMemoria.indexOfFirst { it.id == proyecto.id }
                    if (idx != -1) {
                        proyectosMemoria[idx] = proyecto
                    }
                }
            }
        }
    }

    override suspend fun eliminarProyecto(id: Long): Result<Unit> {
        return runCatching {
            val tieneTalleres = talleresMemoria.any { it.proyectoId == id }
            if (tieneTalleres) {
                throw Exception("No se puede eliminar el proyecto porque tiene talleres vinculados.")
            }
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            try {
                ejecutarLlamada<Unit> {
                    client.delete("$baseUrl/api/v1/proyectos/$id")
                }
            } catch (e: Exception) {
                if (e.message?.contains("vinculados") == true) throw e
                proyectosMemoria.removeAll { it.id == id }
            }
        }
    }

    override suspend fun listarTalleres(proyectoId: Long?, facultadId: Long?): Result<List<TallerAsignado>> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            try {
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
            } catch (e: Exception) {
                talleresMemoria.filter { t ->
                    (proyectoId == null || t.proyectoId == proyectoId) &&
                            (facultadId == null || t.facultadId == facultadId)
                }
            }
        }
    }

    override suspend fun guardarTaller(taller: TallerAsignado): Result<Unit> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            try {
                if (taller.id == 0L) {
                    ejecutarLlamada<Unit> {
                        client.post("$baseUrl/api/v1/talleres") {
                            contentType(ContentType.Application.Json)
                            setBody(taller)
                        }
                    }
                } else {
                    ejecutarLlamada<Unit> {
                        client.put("$baseUrl/api/v1/talleres/${taller.id}") {
                            contentType(ContentType.Application.Json)
                            setBody(taller)
                        }
                    }
                }
            } catch (e: Exception) {
                if (taller.id == 0L) {
                    val nuevoId = (talleresMemoria.maxOfOrNull { it.id } ?: 0L) + 1
                    val nuevoProjTallerId = (talleresMemoria.maxOfOrNull { it.proyectoTallerId } ?: 100L) + 1
                    talleresMemoria.add(taller.copy(id = nuevoId, proyectoTallerId = nuevoProjTallerId))
                } else {
                    val idx = talleresMemoria.indexOfFirst { it.id == taller.id }
                    if (idx != -1) {
                        talleresMemoria[idx] = taller
                    }
                }
            }
        }
    }

    override suspend fun eliminarTaller(id: Long): Result<Unit> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            try {
                ejecutarLlamada<Unit> {
                    client.delete("$baseUrl/api/v1/talleres/$id")
                }
            } catch (e: Exception) {
                talleresMemoria.removeAll { it.id == id }
            }
        }
    }
}
