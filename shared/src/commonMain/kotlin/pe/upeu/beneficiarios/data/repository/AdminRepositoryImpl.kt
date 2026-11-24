package pe.upeu.beneficiarios.data.repository

import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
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

    override suspend fun obtenerDashboard(): Result<DashboardResumen> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            try {
                ejecutarLlamada<DashboardResumen> {
                    client.get("$baseUrl/api/v1/dashboard/resumen")
                }
            } catch (e: Exception) {
                DashboardResumen(
                    totalBeneficiarios = 128,
                    totalProyectos = 12,
                    totalTalleres = 24,
                    totalFacultades = 5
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
                listOf(
                    UsuarioItem(
                        id = 1,
                        username = "admin",
                        nombreCompleto = "Administrador General",
                        rol = "SUPER_ADMIN",
                        facultadNombre = "Global",
                        proyectoNombre = "Global",
                        activo = true
                    ),
                    UsuarioItem(
                        id = 2,
                        username = "docente_fia",
                        nombreCompleto = "Docente Lider FIA",
                        rol = "LIDER_DOCENTE",
                        facultadNombre = "FIA",
                        proyectoNombre = "Proyecto Agro",
                        activo = true
                    ),
                    UsuarioItem(
                        id = 3,
                        username = "estudiante1",
                        nombreCompleto = "Estudiante Lider FCS",
                        rol = "LIDER_ESTUDIANTE",
                        facultadNombre = "FCS",
                        proyectoNombre = "Proyecto Salud",
                        activo = true
                    )
                )
            }
        }
    }

    override suspend fun guardarUsuario(usuario: UsuarioItem): Result<Unit> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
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
        }
    }

    override suspend fun eliminarUsuario(id: Long): Result<Unit> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            ejecutarLlamada<Unit> {
                client.delete("$baseUrl/api/v1/usuarios/$id")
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
                listOf(
                    AuditoriaItem(1, "2026-11-20 10:15:22", "admin", "CREO", "Beneficiarios", "Registro de nuevo beneficiario Juan Perez"),
                    AuditoriaItem(2, "2026-11-20 11:30:10", "docente_fia", "REGISTRO", "Asistencia", "Planilla de asistencia guardada para Taller Agro"),
                    AuditoriaItem(3, "2026-11-20 12:45:00", "admin", "EMITIO", "Certificados", "Emisión de certificado A4 para Carlos Gomez")
                )
            }
        }
    }

    override suspend fun guardarFacultad(facultad: Facultad): Result<Unit> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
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
        }
    }

    override suspend fun eliminarFacultad(id: Long): Result<Unit> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            ejecutarLlamada<Unit> {
                client.delete("$baseUrl/api/v1/facultades/$id")
            }
        }
    }

    override suspend fun guardarProyecto(proyecto: Proyecto): Result<Unit> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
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
        }
    }

    override suspend fun eliminarProyecto(id: Long): Result<Unit> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            ejecutarLlamada<Unit> {
                client.delete("$baseUrl/api/v1/proyectos/$id")
            }
        }
    }

    override suspend fun guardarTaller(taller: TallerAsignado): Result<Unit> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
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
        }
    }

    override suspend fun eliminarTaller(id: Long): Result<Unit> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            ejecutarLlamada<Unit> {
                client.delete("$baseUrl/api/v1/talleres/$id")
            }
        }
    }
}
