package pe.upeu.beneficiarios.data.repository

import io.ktor.client.HttpClient
import io.ktor.client.request.*
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.*
import pe.upeu.beneficiarios.data.remote.dto.PaginaResponseDto
import pe.upeu.beneficiarios.data.remote.ejecutarLlamada
import pe.upeu.beneficiarios.domain.model.*
import pe.upeu.beneficiarios.domain.repository.AdminRepository
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro

class AdminRepositoryImpl(private val client: HttpClient, private val almacenSeguro: AlmacenSeguro) : AdminRepository {
    private val json = Json { ignoreUnknownKeys = true }
    private fun url(recurso: String) = almacenSeguro.obtenerBaseUrl() + "/api/v1/" + recurso

    private suspend fun listar(recurso: String, filtros: Map<String, Long?> = emptyMap()): List<JsonObject> {
        val filas = mutableListOf<JsonObject>()
        var pagina = 0
        do {
            val respuesta: PaginaResponseDto<JsonObject> = ejecutarLlamada {
                client.get(url(recurso)) {
                    parameter("pagina", pagina)
                    parameter("tamanio", 100)
                    filtros.forEach { (nombre, valor) -> if (valor != null) parameter(nombre, valor) }
                }
            }
            filas.addAll(respuesta.contenido)
            pagina++
        } while (!respuesta.ultima)
        return filas
    }

    private suspend fun guardar(recurso: String, id: Long, datos: JsonObject) {
        ejecutarLlamada<Unit> {
            if (id == 0L) client.post(url(recurso)) {
                contentType(ContentType.Application.Json)
                setBody(datos)
            } else client.put(url(recurso) + "/" + id) {
                contentType(ContentType.Application.Json)
                setBody(datos)
            }
        }
    }

    private suspend fun eliminar(recurso: String, id: Long) {
        ejecutarLlamada<Unit> { client.delete(url(recurso) + "/" + id) }
    }

    override suspend fun obtenerDashboard(): Result<DashboardResumen> = runCatching {
        DashboardResumen(listar("beneficiarios").size.toLong(), listar("proyectos").size.toLong(),
            listar("talleres").size.toLong(), listar("facultades").size.toLong())
    }

    override suspend fun listarFacultades(): Result<List<Facultad>> = runCatching {
        listar("facultades").map { json.decodeFromJsonElement<Facultad>(it) }
    }

    override suspend fun guardarFacultad(facultad: Facultad): Result<Unit> = runCatching {
        guardar("facultades", facultad.id, buildJsonObject { put("nombre", facultad.nombre.trim()) })
    }

    override suspend fun eliminarFacultad(id: Long): Result<Unit> = runCatching { eliminar("facultades", id) }

    override suspend fun listarProyectos(facultadId: Long?): Result<List<Proyecto>> = runCatching {
        listar("proyectos", mapOf("facultadId" to facultadId)).map { json.decodeFromJsonElement<Proyecto>(it) }
    }

    override suspend fun guardarProyecto(proyecto: Proyecto): Result<Unit> = runCatching {
        guardar("proyectos", proyecto.id, buildJsonObject {
            put("nombre", proyecto.nombre.trim())
            put("facultadId", proyecto.facultadId)
        })
    }

    override suspend fun eliminarProyecto(id: Long): Result<Unit> = runCatching { eliminar("proyectos", id) }

    override suspend fun listarTalleres(proyectoId: Long?, facultadId: Long?): Result<List<TallerAsignado>> = runCatching {
        listar("talleres", mapOf("proyectoId" to proyectoId, "facultadId" to facultadId))
            .map { json.decodeFromJsonElement<TallerAsignado>(it) }
    }

    override suspend fun guardarTaller(taller: TallerAsignado): Result<Unit> = runCatching {
        guardar("talleres", taller.proyectoTallerId.takeIf { it > 0 } ?: 0, buildJsonObject {
            put("nombre", taller.nombre.trim())
            put("proyectoId", taller.proyectoId)
        })
    }

    override suspend fun eliminarTaller(id: Long): Result<Unit> = runCatching { eliminar("talleres", id) }

    override suspend fun listarUsuarios(): Result<List<UsuarioItem>> = runCatching {
        listar("usuarios").map { fila ->
            UsuarioItem(
                id = fila.getValue("id").jsonPrimitive.long,
                username = fila.getValue("username").jsonPrimitive.content,
                nombreCompleto = fila["nombreCompleto"]?.jsonPrimitive?.contentOrNull ?: "",
                rol = fila.getValue("roles").jsonArray.firstOrNull()?.jsonPrimitive?.content ?: "",
                activo = fila["estado"]?.jsonPrimitive?.booleanOrNull ?: false,
                facultadId = fila["facultadId"]?.jsonPrimitive?.longOrNull,
                facultadNombre = fila["facultadNombre"]?.jsonPrimitive?.contentOrNull,
                proyectoId = fila["proyectoId"]?.jsonPrimitive?.longOrNull,
                proyectoNombre = fila["proyectoNombre"]?.jsonPrimitive?.contentOrNull
            )
        }
    }

    override suspend fun guardarUsuario(usuario: UsuarioItem): Result<Unit> = runCatching {
        val rolId = when (usuario.rol) {
            "SUPER_ADMIN" -> 1L
            "PROGRAMADOR" -> 2L
            "LIDER_DOCENTE" -> 3L
            "LIDER_ESTUDIANTE" -> 4L
            else -> error("Selecciona un rol válido")
        }
        guardar("usuarios", usuario.id, buildJsonObject {
            put("username", usuario.username.trim())
            put("nombreCompleto", usuario.nombreCompleto.trim())
            put("estado", usuario.activo)
            put("facultadId", usuario.facultadId)
            put("proyectoId", usuario.proyectoId)
            put("rolIds", buildJsonArray { add(rolId) })
            if (usuario.password.isNotBlank()) put("password", usuario.password)
        })
    }

    override suspend fun eliminarUsuario(id: Long): Result<Unit> = runCatching { eliminar("usuarios", id) }

    override suspend fun listarAuditoria(): Result<List<AuditoriaItem>> = runCatching {
        listar("auditorias").map { fila ->
            AuditoriaItem(fila.getValue("id").jsonPrimitive.long,
                fila["fecha"]?.jsonPrimitive?.contentOrNull ?: "",
                fila["usuarioAccion"]?.jsonPrimitive?.contentOrNull ?: "",
                fila["accion"]?.jsonPrimitive?.contentOrNull ?: "",
                fila["modulo"]?.jsonPrimitive?.contentOrNull ?: "",
                fila["descripcion"]?.jsonPrimitive?.contentOrNull ?: "")
        }
    }

    override suspend fun registrarAuditoria(accion: String, modulo: String, detalle: String): Result<Unit> =
        Result.success(Unit) // La API registra la auditoría dentro de cada operación confirmada.
}
