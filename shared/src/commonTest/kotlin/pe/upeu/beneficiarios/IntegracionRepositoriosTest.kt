package pe.upeu.beneficiarios

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import pe.upeu.beneficiarios.data.repository.AsistenciaRepositoryImpl
import pe.upeu.beneficiarios.data.repository.AuthRepositoryImpl
import pe.upeu.beneficiarios.domain.model.Sesion
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro
import kotlin.test.*

class IntegracionRepositoriosTest {
    private class AlmacenPrueba : AlmacenSeguro {
        var sesion: Sesion? = null
        override fun guardarToken(token: String) {}
        override fun obtenerToken(): String? = sesion?.token
        override fun guardarBaseUrl(url: String) {}
        override fun obtenerBaseUrl() = "http://localhost"
        override fun guardarSesion(sesion: Sesion) { this.sesion = sesion }
        override fun obtenerSesion() = sesion
        override fun guardarModoOscuro(esOscuro: Boolean) {}
        override fun obtenerModoOscuro() = false
        override fun limpiar() { sesion = null }
    }

    @Test
    fun falloDeRedImpideCrearSesionAdministrativa() = runTest {
        val almacen = AlmacenPrueba()
        val client = HttpClient(MockEngine { error("Sin conexión") }) {
            install(ContentNegotiation) { json() }
        }
        try {
            assertTrue(AuthRepositoryImpl(client, almacen).login("admin", "cualquier-clave").isFailure)
            assertNull(almacen.sesion)
        } finally { client.close() }
    }

    @Test
    fun asistenciaRechazadaConservaErrorYNoIncrementaTotales() = runTest {
        val client = HttpClient(MockEngine {
            respond("""{"status":403,"message":"Denegado"}""", HttpStatusCode.Forbidden,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }) { install(ContentNegotiation) { json() } }
        try {
            val repo = AsistenciaRepositoryImpl(client, AlmacenPrueba())
            assertTrue(repo.guardarAsistencia(1L, "2026-12-02", listOf(1L to true)).isFailure)
            assertEquals(0L, repo.obtenerAsistenciasAcumuladas(1L))
        } finally { client.close() }
    }
}
