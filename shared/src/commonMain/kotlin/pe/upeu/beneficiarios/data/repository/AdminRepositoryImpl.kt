package pe.upeu.beneficiarios.data.repository

import pe.upeu.beneficiarios.db.BeneficiariosDb
import pe.upeu.beneficiarios.domain.model.AuditoriaItem
import pe.upeu.beneficiarios.domain.model.DashboardResumen
import pe.upeu.beneficiarios.domain.model.Facultad
import pe.upeu.beneficiarios.domain.model.Proyecto
import pe.upeu.beneficiarios.domain.model.TallerAsignado
import pe.upeu.beneficiarios.domain.model.UsuarioItem
import pe.upeu.beneficiarios.domain.repository.AdminRepository
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro

class AdminRepositoryImpl(
    private val db: BeneficiariosDb,
    private val almacenSeguro: AlmacenSeguro
) : AdminRepository {

    private val dbQueries = db.beneficiariosDbQueries

    init {
        try {
            if (dbQueries.listarFacultadesLocal().executeAsList().isEmpty()) {
                dbQueries.insertarFacultadLocal(1L, "FIA - Facultad de Ingeniería y Arquitectura")
                dbQueries.insertarFacultadLocal(2L, "FCS - Facultad de Ciencias de la Salud")
                dbQueries.insertarFacultadLocal(3L, "FACIHED - Facultad de Ciencias Humanas y Educación")

                dbQueries.insertarProyectoLocal(1L, "Alfabetizacion Digital Comunitaria", 1L, "FIA - Facultad de Ingeniería y Arquitectura")
                dbQueries.insertarProyectoLocal(2L, "Robotica Educativa Escolar", 1L, "FIA - Facultad de Ingeniería y Arquitectura")
                dbQueries.insertarProyectoLocal(3L, "Prevencion y Nutricion Infantil", 2L, "FCS - Facultad de Ciencias de la Salud")

                dbQueries.insertarTallerLocal(1L, 101L, "Ofimatica Basica y Ciudadania Digital", 1L, "Alfabetizacion Digital Comunitaria", 1L, "FIA - Facultad de Ingeniería y Arquitectura")
                dbQueries.insertarTallerLocal(2L, 102L, "Introduccion a la Programacion por Bloques", 2L, "Robotica Educativa Escolar", 1L, "FIA - Facultad de Ingeniería y Arquitectura")
                dbQueries.insertarTallerLocal(3L, 103L, "Alimentacion Saludable en Familia", 3L, "Prevencion y Nutricion Infantil", 2L, "FCS - Facultad de Ciencias de la Salud")

                dbQueries.insertarUsuarioLocal(1L, "admin", "Administrador General", "SUPER_ADMIN", null, "Global", null, "Global", 1L)
                dbQueries.insertarUsuarioLocal(2L, "docente_fia", "Docente Lider FIA", "LIDER_DOCENTE", 1L, "FIA", 1L, "Alfabetizacion Digital Comunitaria", 1L)
                dbQueries.insertarUsuarioLocal(3L, "estudiante1", "Estudiante Lider FCS", "LIDER_ESTUDIANTE", 2L, "FCS", 3L, "Prevencion y Nutricion Infantil", 1L)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun obtenerDashboard(): Result<DashboardResumen> {
        return runCatching {
            val facs = dbQueries.listarFacultadesLocal().executeAsList()
            val proys = dbQueries.listarProyectosLocal(null).executeAsList()
            val tals = dbQueries.listarTalleresLocal(null, null).executeAsList()
            val benes = dbQueries.obtenerTodos().executeAsList()

            DashboardResumen(
                totalBeneficiarios = benes.size.toLong(),
                totalProyectos = proys.size.toLong(),
                totalTalleres = tals.size.toLong(),
                totalFacultades = facs.size.toLong()
            )
        }
    }

    override suspend fun listarUsuarios(): Result<List<UsuarioItem>> {
        return runCatching {
            dbQueries.listarUsuariosLocal().executeAsList().map {
                UsuarioItem(
                    id = it.id,
                    username = it.username,
                    nombreCompleto = it.nombre_completo,
                    rol = it.rol,
                    facultadId = it.facultad_id,
                    facultadNombre = it.facultad_nombre,
                    proyectoId = it.proyecto_id,
                    proyectoNombre = it.proyecto_nombre,
                    activo = it.activo == 1L
                )
            }
        }
    }

    override suspend fun guardarUsuario(usuario: UsuarioItem): Result<Unit> {
        return runCatching {
            val idFinal = if (usuario.id == 0L) {
                val maxId = dbQueries.listarUsuariosLocal().executeAsList().maxOfOrNull { it.id } ?: 0L
                maxId + 1L
            } else {
                usuario.id
            }

            dbQueries.insertarUsuarioLocal(
                id = idFinal,
                username = usuario.username.trim(),
                nombre_completo = usuario.nombreCompleto.trim(),
                rol = usuario.rol,
                facultad_id = usuario.facultadId,
                facultad_nombre = usuario.facultadNombre,
                proyecto_id = usuario.proyectoId,
                proyecto_nombre = usuario.proyectoNombre,
                activo = if (usuario.activo) 1L else 0L
            )
            registrarAuditoriaInternal(if (usuario.id == 0L) "CREO" else "EDITO", "USUARIOS", "Usuario: ${usuario.username}")
        }
    }

    override suspend fun eliminarUsuario(id: Long): Result<Unit> {
        return runCatching {
            val usr = dbQueries.listarUsuariosLocal().executeAsList().find { it.id == id }
            val nombreUsr = usr?.nombre_completo ?: "ID: $id"
            dbQueries.eliminarUsuarioLocal(id)
            registrarAuditoriaInternal("ELIMINO", "USUARIOS", "Usuario: $nombreUsr (@${usr?.username ?: ""})")
        }
    }

    override suspend fun listarAuditoria(): Result<List<AuditoriaItem>> {
        return runCatching {
            dbQueries.listarAuditoriaLocal().executeAsList().map {
                AuditoriaItem(
                    id = it.id,
                    fechaHora = it.fecha_hora,
                    usuarioResponsable = it.usuario_responsable,
                    accion = it.accion,
                    modulo = it.modulo,
                    detalle = it.detalle
                )
            }
        }
    }

    override suspend fun registrarAuditoria(accion: String, modulo: String, detalle: String): Result<Unit> {
        return runCatching {
            registrarAuditoriaInternal(accion, modulo, detalle)
        }
    }

    private fun registrarAuditoriaInternal(accion: String, modulo: String, detalle: String) {
        try {
            val sesion = almacenSeguro.obtenerSesion()
            val usuario = sesion?.username ?: "admin"
            val fechaHora = "Hoy"
            dbQueries.insertarAuditoriaLocal(fechaHora, usuario, accion, modulo, detalle)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun listarFacultades(): Result<List<Facultad>> {
        return runCatching {
            dbQueries.listarFacultadesLocal().executeAsList().map {
                Facultad(id = it.id, nombre = it.nombre)
            }
        }
    }

    override suspend fun guardarFacultad(facultad: Facultad): Result<Unit> {
        return runCatching {
            val nombreLimpio = facultad.nombre.trim()
            val existentes = dbQueries.listarFacultadesLocal().executeAsList()
            val duplicada = existentes.find { it.nombre.equals(nombreLimpio, ignoreCase = true) && it.id != facultad.id }
            if (duplicada != null) {
                throw Exception("Ya existe una facultad registrada con el nombre '$nombreLimpio'.")
            }

            val idFinal = if (facultad.id == 0L) {
                val maxId = existentes.maxOfOrNull { it.id } ?: 0L
                maxId + 1L
            } else {
                facultad.id
            }

            dbQueries.insertarFacultadLocal(idFinal, nombreLimpio)
            registrarAuditoriaInternal(if (facultad.id == 0L) "CREO" else "EDITO", "FACULTADES", "Facultad: $nombreLimpio")
        }
    }

    override suspend fun eliminarFacultad(id: Long): Result<Unit> {
        return runCatching {
            val proyectos = dbQueries.listarProyectosLocal(id).executeAsList()
            if (proyectos.isNotEmpty()) {
                throw Exception("No se puede eliminar la facultad porque tiene proyectos vinculados.")
            }
            val fac = dbQueries.listarFacultadesLocal().executeAsList().find { it.id == id }
            val nombreFac = fac?.nombre ?: "ID: $id"
            dbQueries.eliminarFacultadLocal(id)
            registrarAuditoriaInternal("ELIMINO", "FACULTADES", "Facultad: $nombreFac")
        }
    }

    override suspend fun listarProyectos(facultadId: Long?): Result<List<Proyecto>> {
        return runCatching {
            dbQueries.listarProyectosLocal(facultadId).executeAsList().map {
                Proyecto(
                    id = it.id,
                    nombre = it.nombre,
                    facultadId = it.facultad_id,
                    facultadNombre = it.facultad_nombre
                )
            }
        }
    }

    override suspend fun guardarProyecto(proyecto: Proyecto): Result<Unit> {
        return runCatching {
            val nombreLimpio = proyecto.nombre.trim()
            val existentes = dbQueries.listarProyectosLocal(proyecto.facultadId).executeAsList()
            val duplicado = existentes.find { it.nombre.equals(nombreLimpio, ignoreCase = true) && it.id != proyecto.id }
            if (duplicado != null) {
                throw Exception("Ya existe un proyecto con el nombre '$nombreLimpio' en esta facultad.")
            }

            val idFinal = if (proyecto.id == 0L) {
                val maxId = dbQueries.listarProyectosLocal(null).executeAsList().maxOfOrNull { it.id } ?: 0L
                maxId + 1L
            } else {
                proyecto.id
            }

            dbQueries.insertarProyectoLocal(idFinal, nombreLimpio, proyecto.facultadId, proyecto.facultadNombre)
            registrarAuditoriaInternal(if (proyecto.id == 0L) "CREO" else "EDITO", "PROYECTOS", "Proyecto: $nombreLimpio")
        }
    }

    override suspend fun eliminarProyecto(id: Long): Result<Unit> {
        return runCatching {
            val talleres = dbQueries.listarTalleresLocal(id, null).executeAsList()
            if (talleres.isNotEmpty()) {
                throw Exception("No se puede eliminar el proyecto porque tiene talleres vinculados.")
            }
            val proy = dbQueries.listarProyectosLocal(null).executeAsList().find { it.id == id }
            val nombreProy = proy?.nombre ?: "ID: $id"
            dbQueries.eliminarProyectoLocal(id)
            registrarAuditoriaInternal("ELIMINO", "PROYECTOS", "Proyecto: $nombreProy")
        }
    }

    override suspend fun listarTalleres(proyectoId: Long?, facultadId: Long?): Result<List<TallerAsignado>> {
        return runCatching {
            dbQueries.listarTalleresLocal(proyectoId, facultadId).executeAsList().map {
                TallerAsignado(
                    id = it.id,
                    proyectoTallerId = it.proyecto_taller_id,
                    nombre = it.nombre,
                    proyectoId = it.proyecto_id,
                    proyectoNombre = it.proyecto_nombre,
                    facultadId = it.facultad_id,
                    facultadNombre = it.facultad_nombre
                )
            }
        }
    }

    override suspend fun guardarTaller(taller: TallerAsignado): Result<Unit> {
        return runCatching {
            val nombreLimpio = taller.nombre.trim()
            val existentes = dbQueries.listarTalleresLocal(taller.proyectoId, null).executeAsList()
            val duplicado = existentes.find { it.nombre.equals(nombreLimpio, ignoreCase = true) && it.id != taller.id }
            if (duplicado != null) {
                throw Exception("Ya existe un taller con el nombre '$nombreLimpio' en este proyecto.")
            }

            val idFinal = if (taller.id == 0L) {
                val maxId = dbQueries.listarTalleresLocal(null, null).executeAsList().maxOfOrNull { it.id } ?: 0L
                maxId + 1L
            } else {
                taller.id
            }

            val projTallerIdFinal = if (taller.proyectoTallerId == 0L) {
                val maxPtId = dbQueries.listarTalleresLocal(null, null).executeAsList().maxOfOrNull { it.proyecto_taller_id } ?: 100L
                maxPtId + 1L
            } else {
                taller.proyectoTallerId
            }

            dbQueries.insertarTallerLocal(
                id = idFinal,
                proyecto_taller_id = projTallerIdFinal,
                nombre = nombreLimpio,
                proyecto_id = taller.proyectoId,
                proyecto_nombre = taller.proyectoNombre,
                facultad_id = taller.facultadId,
                facultad_nombre = taller.facultadNombre
            )
            registrarAuditoriaInternal(if (taller.id == 0L) "CREO" else "EDITO", "TALLERES", "Taller: $nombreLimpio")
        }
    }

    override suspend fun eliminarTaller(id: Long): Result<Unit> {
        return runCatching {
            val tal = dbQueries.listarTalleresLocal(null, null).executeAsList().find { it.id == id }
            val nombreTal = tal?.nombre ?: "ID: $id"
            dbQueries.eliminarTallerLocal(id)
            registrarAuditoriaInternal("ELIMINO", "TALLERES", "Taller: $nombreTal")
        }
    }
}
