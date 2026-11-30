package pe.upeu.beneficiarios.domain.repository

import kotlinx.coroutines.flow.Flow
import pe.upeu.beneficiarios.domain.model.AsistenciaItem
import pe.upeu.beneficiarios.domain.model.AuditoriaItem
import pe.upeu.beneficiarios.domain.model.Beneficiario
import pe.upeu.beneficiarios.domain.model.BeneficiarioCertificado
import pe.upeu.beneficiarios.domain.model.DashboardResumen
import pe.upeu.beneficiarios.domain.model.EstadoSync
import pe.upeu.beneficiarios.domain.model.Facultad
import pe.upeu.beneficiarios.domain.model.Proyecto
import pe.upeu.beneficiarios.domain.model.Sesion
import pe.upeu.beneficiarios.domain.model.TallerAsignado
import pe.upeu.beneficiarios.domain.model.UsuarioItem

interface AlmacenSeguro {
    fun guardarToken(token: String)
    fun obtenerToken(): String?
    fun guardarBaseUrl(url: String)
    fun obtenerBaseUrl(): String
    fun guardarSesion(sesion: Sesion)
    fun obtenerSesion(): Sesion?
    fun guardarModoOscuro(esOscuro: Boolean)
    fun obtenerModoOscuro(): Boolean
    fun limpiar()
}

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<Sesion>
    suspend fun obtenerPerfil(): Result<Sesion>
    suspend fun logout()
}

interface BeneficiarioRepository {
    fun observarBeneficiarios(proyectoTallerId: Long? = null, buscar: String? = null): Flow<List<Beneficiario>>
    suspend fun guardarBeneficiario(beneficiario: Beneficiario): Result<Unit>
    suspend fun actualizarBeneficiario(beneficiario: Beneficiario): Result<Unit>
    suspend fun eliminarBeneficiario(id: Long): Result<Unit>
    suspend fun sincronizar(): Result<Unit>
    fun observarEstadoSync(): Flow<EstadoSync>
}

interface CatalogoRepository {
    suspend fun listarTalleres(proyectoId: Long? = null, facultadId: Long? = null): Result<List<TallerAsignado>>
    suspend fun listarFacultades(): Result<List<Facultad>>
    suspend fun listarProyectos(facultadId: Long? = null): Result<List<Proyecto>>
}

interface AsistenciaRepository {
    suspend fun obtenerPlanilla(proyectoTallerId: Long, fecha: String): Result<List<AsistenciaItem>>
    suspend fun guardarAsistencia(proyectoTallerId: Long, fecha: String, detalles: List<Pair<Long, Boolean>>): Result<Unit>
    fun obtenerAsistenciasAcumuladas(beneficiarioId: Long): Long
    fun incrementarAsistencias(beneficiarioId: Long)
}

interface CertificadoRepository {
    suspend fun listarCertificados(): Result<List<BeneficiarioCertificado>>
    suspend fun emitirCertificado(beneficiarioId: Long): Result<BeneficiarioCertificado>
}

interface AdminRepository {
    suspend fun obtenerDashboard(): Result<DashboardResumen>
    suspend fun listarUsuarios(): Result<List<UsuarioItem>>
    suspend fun guardarUsuario(usuario: UsuarioItem): Result<Unit>
    suspend fun eliminarUsuario(id: Long): Result<Unit>
    suspend fun listarAuditoria(): Result<List<AuditoriaItem>>
    suspend fun registrarAuditoria(accion: String, modulo: String, detalle: String): Result<Unit>
    suspend fun listarFacultades(): Result<List<Facultad>>
    suspend fun guardarFacultad(facultad: Facultad): Result<Unit>
    suspend fun eliminarFacultad(id: Long): Result<Unit>
    suspend fun listarProyectos(facultadId: Long? = null): Result<List<Proyecto>>
    suspend fun guardarProyecto(proyecto: Proyecto): Result<Unit>
    suspend fun eliminarProyecto(id: Long): Result<Unit>
    suspend fun listarTalleres(proyectoId: Long? = null, facultadId: Long? = null): Result<List<TallerAsignado>>
    suspend fun guardarTaller(taller: TallerAsignado): Result<Unit>
    suspend fun eliminarTaller(id: Long): Result<Unit>
}

interface CompartidorCertificado {
    fun compartirCertificado(certificado: BeneficiarioCertificado)
    fun exportarExcelCsv(nombreModulo: String, cabeceras: List<String>, filas: List<List<String>>)
    fun exportarPdfTabla(nombreModulo: String, cabeceras: List<String>, filas: List<List<String>>)
}

interface GestorPermisos {
    fun tienePermiso(permiso: String): Boolean
}
