package pe.upeu.beneficiarios.data.repository

import pe.upeu.beneficiarios.domain.model.AuditoriaItem
import pe.upeu.beneficiarios.domain.model.DashboardResumen
import pe.upeu.beneficiarios.domain.model.Facultad
import pe.upeu.beneficiarios.domain.model.Proyecto
import pe.upeu.beneficiarios.domain.model.TallerAsignado
import pe.upeu.beneficiarios.domain.model.UsuarioItem
import pe.upeu.beneficiarios.domain.repository.AdminRepository
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro

class AdminRepositoryImpl(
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
        return Result.success(
            DashboardResumen(
                totalBeneficiarios = 0,
                totalProyectos = proyectosMemoria.size.toLong(),
                totalTalleres = talleresMemoria.size.toLong(),
                totalFacultades = facultadesMemoria.size.toLong()
            )
        )
    }

    override suspend fun listarUsuarios(): Result<List<UsuarioItem>> {
        return Result.success(usuariosMemoria.toList())
    }

    override suspend fun guardarUsuario(usuario: UsuarioItem): Result<Unit> {
        return runCatching {
            if (usuario.id == 0L) {
                val nuevoId = (usuariosMemoria.maxOfOrNull { it.id } ?: 0L) + 1
                usuariosMemoria.add(usuario.copy(id = nuevoId))
            } else {
                val idx = usuariosMemoria.indexOfFirst { it.id == usuario.id }
                if (idx != -1) {
                    usuariosMemoria[idx] = usuario
                } else {
                    usuariosMemoria.add(usuario)
                }
            }
        }
    }

    override suspend fun eliminarUsuario(id: Long): Result<Unit> {
        return runCatching {
            usuariosMemoria.removeAll { it.id == id }
        }
    }

    override suspend fun listarAuditoria(): Result<List<AuditoriaItem>> {
        return Result.success(auditoriaMemoria.toList())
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
        }
    }

    override suspend fun listarFacultades(): Result<List<Facultad>> {
        return Result.success(facultadesMemoria.toList())
    }

    override suspend fun guardarFacultad(facultad: Facultad): Result<Unit> {
        return runCatching {
            if (facultad.id == 0L) {
                val nuevoId = (facultadesMemoria.maxOfOrNull { it.id } ?: 0L) + 1
                facultadesMemoria.add(facultad.copy(id = nuevoId))
            } else {
                val idx = facultadesMemoria.indexOfFirst { it.id == facultad.id }
                if (idx != -1) {
                    facultadesMemoria[idx] = facultad
                } else {
                    facultadesMemoria.add(facultad)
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
            facultadesMemoria.removeAll { it.id == id }
        }
    }

    override suspend fun listarProyectos(facultadId: Long?): Result<List<Proyecto>> {
        val list = if (facultadId == null) proyectosMemoria.toList() else proyectosMemoria.filter { it.facultadId == facultadId }
        return Result.success(list)
    }

    override suspend fun guardarProyecto(proyecto: Proyecto): Result<Unit> {
        return runCatching {
            if (proyecto.id == 0L) {
                val nuevoId = (proyectosMemoria.maxOfOrNull { it.id } ?: 0L) + 1
                proyectosMemoria.add(proyecto.copy(id = nuevoId))
            } else {
                val idx = proyectosMemoria.indexOfFirst { it.id == proyecto.id }
                if (idx != -1) {
                    proyectosMemoria[idx] = proyecto
                } else {
                    proyectosMemoria.add(proyecto)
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
            proyectosMemoria.removeAll { it.id == id }
        }
    }

    override suspend fun listarTalleres(proyectoId: Long?, facultadId: Long?): Result<List<TallerAsignado>> {
        val list = talleresMemoria.filter { t ->
            (proyectoId == null || t.proyectoId == proyectoId) &&
                    (facultadId == null || t.facultadId == facultadId)
        }
        return Result.success(list)
    }

    override suspend fun guardarTaller(taller: TallerAsignado): Result<Unit> {
        return runCatching {
            if (taller.id == 0L) {
                val nuevoId = (talleresMemoria.maxOfOrNull { it.id } ?: 0L) + 1
                val nuevoProjTallerId = (talleresMemoria.maxOfOrNull { it.proyectoTallerId } ?: 100L) + 1
                talleresMemoria.add(taller.copy(id = nuevoId, proyectoTallerId = nuevoProjTallerId))
            } else {
                val idx = talleresMemoria.indexOfFirst { it.id == taller.id }
                if (idx != -1) {
                    talleresMemoria[idx] = taller
                } else {
                    talleresMemoria.add(taller)
                }
            }
        }
    }

    override suspend fun eliminarTaller(id: Long): Result<Unit> {
        return runCatching {
            talleresMemoria.removeAll { it.id == id }
        }
    }
}
