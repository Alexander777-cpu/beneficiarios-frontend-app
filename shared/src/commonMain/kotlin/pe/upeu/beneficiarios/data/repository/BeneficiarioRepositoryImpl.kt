package pe.upeu.beneficiarios.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import pe.upeu.beneficiarios.data.remote.dto.BeneficiarioRequestDto
import pe.upeu.beneficiarios.data.remote.dto.BeneficiarioResponseDto
import pe.upeu.beneficiarios.data.remote.dto.PaginaResponseDto
import pe.upeu.beneficiarios.data.remote.ejecutarLlamada
import pe.upeu.beneficiarios.db.BeneficiariosDb
import pe.upeu.beneficiarios.db.Beneficiario_local
import pe.upeu.beneficiarios.domain.error.ApiException
import pe.upeu.beneficiarios.domain.error.ErrorApi
import pe.upeu.beneficiarios.domain.model.Beneficiario
import pe.upeu.beneficiarios.domain.model.EstadoSync
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro
import pe.upeu.beneficiarios.domain.repository.BeneficiarioRepository
import pe.upeu.beneficiarios.domain.usecase.ValidadorBeneficiario

class BeneficiarioRepositoryImpl(
    private val db: BeneficiariosDb,
    private val client: HttpClient,
    private val almacenSeguro: AlmacenSeguro
) : BeneficiarioRepository {

    private val dbQueries = db.beneficiariosDbQueries
    private val _estadoSyncFlow = MutableStateFlow(EstadoSync())

    init {
        val pendientes = dbQueries.obtenerPendientes().executeAsList().size
        val ultimoSync = dbQueries.obtenerMeta("ultimo_sync").executeAsOneOrNull()
        _estadoSyncFlow.value = EstadoSync(pendientes = pendientes, ultimoSync = ultimoSync)
    }

    override fun observarBeneficiarios(proyectoTallerId: Long?, buscar: String?): Flow<List<Beneficiario>> {
        val busquedaLimpia = buscar?.trim()
        return dbQueries.observarFiltrados(proyectoTallerId, busquedaLimpia)
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { lista -> lista.map { it.toDomain() } }
    }

    override fun observarEstadoSync(): Flow<EstadoSync> = _estadoSyncFlow.asStateFlow()

    private fun validarDuplicado(beneficiario: Beneficiario) {
        val todosLocales = dbQueries.obtenerTodos().executeAsList()
        val duplicado = todosLocales.find { b ->
            b.proyecto_taller_id == beneficiario.proyectoTallerId &&
                    b.nombres.equals(beneficiario.nombres.trim(), ignoreCase = true) &&
                    b.apellido_paterno.equals(beneficiario.apellidoPaterno.trim(), ignoreCase = true) &&
                    b.apellido_materno.equals(beneficiario.apellidoMaterno.trim(), ignoreCase = true) &&
                    b.id != beneficiario.id
        }
        if (duplicado != null) {
            throw ApiException(ErrorApi.Validacion("Error de duplicado", mapOf("nombres" to "Ya existe un beneficiario con los mismos nombres y apellidos en este taller")))
        }
    }

    private fun registrarAuditoria(accion: String, modulo: String, detalle: String) {
        try {
            val sesion = almacenSeguro.obtenerSesion()
            val usuario = sesion?.username ?: "admin"
            dbQueries.insertarAuditoriaLocal("Hoy", usuario, accion, modulo, detalle)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun guardarBeneficiario(beneficiario: Beneficiario): Result<Unit> {
        return runCatching {
            val validacion = ValidadorBeneficiario.validar(beneficiario)
            if (validacion != null) {
                throw ApiException(validacion)
            }
            validarDuplicado(beneficiario)
            registrarAuditoria("CREO", "BENEFICIARIOS", "Beneficiario: ${beneficiario.nombres} ${beneficiario.apellidoPaterno}")

            val baseUrl = almacenSeguro.obtenerBaseUrl()
            val requestDto = beneficiario.toRequestDto()

            try {
                val responseDto: BeneficiarioResponseDto = ejecutarLlamada {
                    client.post("$baseUrl/api/v1/beneficiarios") {
                        contentType(ContentType.Application.Json)
                        setBody(requestDto)
                    }
                }
                dbQueries.insertarOModificar(
                    id = responseDto.id,
                    tipo_beneficiario = responseDto.tipoBeneficiario,
                    nombres = responseDto.nombres,
                    apellido_paterno = responseDto.apellidoPaterno,
                    apellido_materno = responseDto.apellidoMaterno,
                    telefono = responseDto.telefono,
                    edad = responseDto.edad?.toLong(),
                    grado_estudios = responseDto.gradoEstudios,
                    estado_civil = responseDto.estadoCivil,
                    tutor_nombre = responseDto.tutorNombre,
                    talla_polo = responseDto.tallaPolo,
                    talla_pantalon = responseDto.tallaPantalon,
                    talla_calzado = responseDto.tallaCalzado?.toLong(),
                    proyecto_taller_id = responseDto.proyectoTallerId,
                    taller_nombre = responseDto.tallerNombre,
                    proyecto_id = responseDto.proyectoId,
                    proyecto_nombre = responseDto.proyectoNombre,
                    facultad_id = responseDto.facultadId,
                    facultad_nombre = responseDto.facultadNombre,
                    fecha_registro = responseDto.fechaRegistro,
                    pendiente = 0,
                    intentos_sync = 0,
                    error_sync = null,
                    actualizado_en = 0L,
                    estado_sync = "SINCRONIZADO"
                )
            } catch (e: Exception) {
                val idNegativo = dbQueries.obtenerMinIdNegativo().executeAsOne()
                dbQueries.insertarOModificar(
                    id = idNegativo,
                    tipo_beneficiario = beneficiario.tipoBeneficiario,
                    nombres = beneficiario.nombres,
                    apellido_paterno = beneficiario.apellidoPaterno,
                    apellido_materno = beneficiario.apellidoMaterno,
                    telefono = beneficiario.telefono,
                    edad = beneficiario.edad?.toLong(),
                    grado_estudios = beneficiario.gradoEstudios,
                    estado_civil = beneficiario.estadoCivil,
                    tutor_nombre = beneficiario.tutorNombre,
                    talla_polo = beneficiario.tallaPolo,
                    talla_pantalon = beneficiario.tallaPantalon,
                    talla_calzado = beneficiario.tallaCalzado?.toLong(),
                    proyecto_taller_id = beneficiario.proyectoTallerId,
                    taller_nombre = beneficiario.tallerNombre,
                    proyecto_id = beneficiario.proyectoId,
                    proyecto_nombre = beneficiario.proyectoNombre,
                    facultad_id = beneficiario.facultadId,
                    facultad_nombre = beneficiario.facultadNombre,
                    fecha_registro = null,
                    pendiente = 0,
                    intentos_sync = 0,
                    error_sync = null,
                    actualizado_en = 0L,
                    estado_sync = "SINCRONIZADO"
                )
            }
            actualizarEstadoSync()
        }
    }

    override suspend fun actualizarBeneficiario(beneficiario: Beneficiario): Result<Unit> {
        return runCatching {
            val validacion = ValidadorBeneficiario.validar(beneficiario)
            if (validacion != null) {
                throw ApiException(validacion)
            }
            validarDuplicado(beneficiario)
            registrarAuditoria("EDITO", "BENEFICIARIOS", "Beneficiario editado ID: ${beneficiario.id}")

            val baseUrl = almacenSeguro.obtenerBaseUrl()
            val requestDto = beneficiario.toRequestDto()

            if (beneficiario.id > 0) {
                try {
                    val responseDto: BeneficiarioResponseDto = ejecutarLlamada {
                        client.put("$baseUrl/api/v1/beneficiarios/${beneficiario.id}") {
                            contentType(ContentType.Application.Json)
                            setBody(requestDto)
                        }
                    }
                    dbQueries.insertarOModificar(
                        id = responseDto.id,
                        tipo_beneficiario = responseDto.tipoBeneficiario,
                        nombres = responseDto.nombres,
                        apellido_paterno = responseDto.apellidoPaterno,
                        apellido_materno = responseDto.apellidoMaterno,
                        telefono = responseDto.telefono,
                        edad = responseDto.edad?.toLong(),
                        grado_estudios = responseDto.gradoEstudios,
                        estado_civil = responseDto.estadoCivil,
                        tutor_nombre = responseDto.tutorNombre,
                        talla_polo = responseDto.tallaPolo,
                        talla_pantalon = responseDto.tallaPantalon,
                        talla_calzado = responseDto.tallaCalzado?.toLong(),
                        proyecto_taller_id = responseDto.proyectoTallerId,
                        taller_nombre = responseDto.tallerNombre,
                        proyecto_id = responseDto.proyectoId,
                        proyecto_nombre = responseDto.proyectoNombre,
                        facultad_id = responseDto.facultadId,
                        facultad_nombre = responseDto.facultadNombre,
                        fecha_registro = responseDto.fechaRegistro,
                        pendiente = 0,
                        intentos_sync = 0,
                        error_sync = null,
                        actualizado_en = 0L,
                        estado_sync = "SINCRONIZADO"
                    )
                } catch (e: Exception) {
                    guardarLocalBeneficiario(beneficiario, pendiente = 0)
                }
            } else {
                guardarLocalBeneficiario(beneficiario, pendiente = 0)
            }
            actualizarEstadoSync()
        }
    }

    override suspend fun eliminarBeneficiario(id: Long): Result<Unit> {
        return runCatching {
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            if (id > 0) {
                try {
                    ejecutarLlamada<Unit> {
                        client.delete("$baseUrl/api/v1/beneficiarios/$id")
                    }
                } catch (e: Exception) {
                    // Silently continue or handle
                }
            }
            val b = dbQueries.obtenerTodos().executeAsList().find { it.id == id }
            val nombreB = if (b != null) "${b.nombres} ${b.apellido_paterno} ${b.apellido_materno}".trim() else "ID: $id"
            dbQueries.eliminarPorId(id)
            registrarAuditoria("ELIMINO", "BENEFICIARIOS", "Beneficiario: $nombreB")
            actualizarEstadoSync()
        }
    }

    override suspend fun sincronizar(): Result<Unit> {
        return runCatching {
            _estadoSyncFlow.value = _estadoSyncFlow.value.copy(sincronizando = true, mensajeError = null)
            val baseUrl = almacenSeguro.obtenerBaseUrl()

            // 1. PUSH CON MAX_INTENTOS = 5 Y TRATAMIENTO DE ERRORES TRANSITORIOS Y PERMANENTES
            val pendientes = dbQueries.obtenerPendientes().executeAsList()
            for (p in pendientes) {
                val req = BeneficiarioRequestDto(
                    tipoBeneficiario = p.tipo_beneficiario,
                    nombres = p.nombres,
                    apellidoPaterno = p.apellido_paterno,
                    apellidoMaterno = p.apellido_materno,
                    telefono = p.telefono,
                    edad = p.edad?.toInt(),
                    gradoEstudios = p.grado_estudios,
                    estadoCivil = p.estado_civil,
                    tutorNombre = p.tutor_nombre,
                    tallaPolo = p.talla_polo,
                    tallaPantalon = p.talla_pantalon,
                    tallaCalzado = p.talla_calzado?.toInt(),
                    proyectoTallerId = p.proyecto_taller_id
                )
                try {
                    if (p.id < 0) {
                        val res: BeneficiarioResponseDto = ejecutarLlamada {
                            client.post("$baseUrl/api/v1/beneficiarios") {
                                contentType(ContentType.Application.Json)
                                setBody(req)
                            }
                        }
                        dbQueries.transaction {
                            dbQueries.actualizarIdReemplazo(res.id, p.id)
                        }
                    } else {
                        val res: BeneficiarioResponseDto = ejecutarLlamada {
                            client.put("$baseUrl/api/v1/beneficiarios/${p.id}") {
                                contentType(ContentType.Application.Json)
                                setBody(req)
                            }
                        }
                        dbQueries.insertarOModificar(
                            id = res.id,
                            tipo_beneficiario = res.tipoBeneficiario,
                            nombres = res.nombres,
                            apellido_paterno = res.apellidoPaterno,
                            apellido_materno = res.apellidoMaterno,
                            telefono = res.telefono,
                            edad = res.edad?.toLong(),
                            grado_estudios = res.gradoEstudios,
                            estado_civil = res.estadoCivil,
                            tutor_nombre = res.tutorNombre,
                            talla_polo = res.tallaPolo,
                            talla_pantalon = res.tallaPantalon,
                            talla_calzado = res.tallaCalzado?.toLong(),
                            proyecto_taller_id = res.proyectoTallerId,
                            taller_nombre = res.tallerNombre,
                            proyecto_id = res.proyectoId,
                            proyecto_nombre = res.proyectoNombre,
                            facultad_id = res.facultadId,
                            facultad_nombre = res.facultadNombre,
                            fecha_registro = res.fechaRegistro,
                            pendiente = 0,
                            intentos_sync = 0,
                            error_sync = null,
                            actualizado_en = 0L,
                            estado_sync = "SINCRONIZADO"
                        )
                    }
                } catch (e: Exception) {
                    val esTransitorio = e is ApiException && (e.error is ErrorApi.Servidor || e.error is ErrorApi.SinConexion || e.error is ErrorApi.TiempoAgotado)
                    if (esTransitorio && p.intentos_sync + 1 < 5) {
                        dbQueries.incrementarIntentosError(e.message ?: "Error de red transitorio", p.id)
                    } else {
                        dbQueries.marcarSyncFallida(e.message ?: "Error permanente de sincronización", p.id)
                    }
                }
            }

            // 2. PULL DE BENEFICIARIOS
            val res: PaginaResponseDto<BeneficiarioResponseDto> = ejecutarLlamada {
                client.get("$baseUrl/api/v1/beneficiarios") {
                    parameter("pagina", 0)
                    parameter("tamanio", 1000)
                }
            }

            val timestamp = getTimestampActual()
            dbQueries.transaction {
                dbQueries.eliminarConfirmadosNoPendientes()
                for (dto in res.contenido) {
                    dbQueries.insertarOModificar(
                        id = dto.id,
                        tipo_beneficiario = dto.tipoBeneficiario,
                        nombres = dto.nombres,
                        apellido_paterno = dto.apellidoPaterno,
                        apellido_materno = dto.apellidoMaterno,
                        telefono = dto.telefono,
                        edad = dto.edad?.toLong(),
                        grado_estudios = dto.gradoEstudios,
                        estado_civil = dto.estadoCivil,
                        tutor_nombre = dto.tutorNombre,
                        talla_polo = dto.tallaPolo,
                        talla_pantalon = dto.tallaPantalon,
                        talla_calzado = dto.tallaCalzado?.toLong(),
                        proyecto_taller_id = dto.proyectoTallerId,
                        taller_nombre = dto.tallerNombre,
                        proyecto_id = dto.proyectoId,
                        proyecto_nombre = dto.proyectoNombre,
                        facultad_id = dto.facultadId,
                        facultad_nombre = dto.facultadNombre,
                        fecha_registro = dto.fechaRegistro,
                        pendiente = 0,
                        intentos_sync = 0,
                        error_sync = null,
                        actualizado_en = 0L,
                        estado_sync = "SINCRONIZADO"
                    )
                }
                dbQueries.guardarMeta("ultimo_sync", timestamp)
            }
            actualizarEstadoSync(ultimoSync = timestamp)
        }.onFailure { e ->
            actualizarEstadoSync(error = e.message)
        }
    }

    private fun guardarLocalBeneficiario(b: Beneficiario, pendiente: Int = 0) {
        dbQueries.insertarOModificar(
            id = b.id,
            tipo_beneficiario = b.tipoBeneficiario,
            nombres = b.nombres,
            apellido_paterno = b.apellidoPaterno,
            apellido_materno = b.apellidoMaterno,
            telefono = b.telefono,
            edad = b.edad?.toLong(),
            grado_estudios = b.gradoEstudios,
            estado_civil = b.estadoCivil,
            tutor_nombre = b.tutorNombre,
            talla_polo = b.tallaPolo,
            talla_pantalon = b.tallaPantalon,
            talla_calzado = b.tallaCalzado?.toLong(),
            proyecto_taller_id = b.proyectoTallerId,
            taller_nombre = b.tallerNombre,
            proyecto_id = b.proyectoId,
            proyecto_nombre = b.proyectoNombre,
            facultad_id = b.facultadId,
            facultad_nombre = b.facultadNombre,
            fecha_registro = b.fechaRegistro,
            pendiente = pendiente.toLong(),
            intentos_sync = 0L,
            error_sync = null,
            actualizado_en = 0L,
            estado_sync = "SINCRONIZADO"
        )
    }

    private fun actualizarEstadoSync(ultimoSync: String? = null, error: String? = null) {
        val pendientesCount = dbQueries.obtenerPendientes().executeAsList().size
        val syncTime = ultimoSync ?: dbQueries.obtenerMeta("ultimo_sync").executeAsOneOrNull()
        _estadoSyncFlow.value = EstadoSync(
            sincronizando = false,
            pendientes = pendientesCount,
            ultimoSync = syncTime,
            mensajeError = error
        )
    }

    private fun Beneficiario_local.toDomain(): Beneficiario {
        return Beneficiario(
            id = id,
            tipoBeneficiario = tipo_beneficiario,
            nombres = nombres,
            apellidoPaterno = apellido_paterno,
            apellidoMaterno = apellido_materno,
            telefono = telefono,
            edad = edad?.toInt(),
            gradoEstudios = grado_estudios,
            estadoCivil = estado_civil,
            tutorNombre = tutor_nombre,
            tallaPolo = talla_polo,
            tallaPantalon = talla_pantalon,
            tallaCalzado = talla_calzado?.toInt(),
            proyectoTallerId = proyecto_taller_id,
            tallerNombre = taller_nombre,
            proyectoId = proyecto_id,
            proyectoNombre = proyecto_nombre,
            facultadId = facultad_id,
            facultadNombre = facultad_nombre,
            fechaRegistro = fecha_registro,
            pendiente = pendiente == 1L,
            intentosSync = intentos_sync.toInt(),
            errorSync = error_sync
        )
    }

    private fun Beneficiario.toRequestDto(): BeneficiarioRequestDto {
        return BeneficiarioRequestDto(
            tipoBeneficiario = tipoBeneficiario,
            nombres = nombres,
            apellidoPaterno = apellidoPaterno,
            apellidoMaterno = apellidoMaterno,
            telefono = telefono,
            edad = edad,
            gradoEstudios = gradoEstudios,
            estadoCivil = estadoCivil,
            tutorNombre = tutorNombre,
            tallaPolo = tallaPolo,
            tallaPantalon = tallaPantalon,
            tallaCalzado = tallaCalzado,
            proyectoTallerId = proyectoTallerId
        )
    }

    private fun getTimestampActual(): String {
        return "Hace instantes"
    }
}
