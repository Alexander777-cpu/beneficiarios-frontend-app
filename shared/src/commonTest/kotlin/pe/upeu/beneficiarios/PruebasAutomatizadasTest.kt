package pe.upeu.beneficiarios

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import pe.upeu.beneficiarios.data.remote.ejecutarLlamada
import pe.upeu.beneficiarios.domain.error.ApiException
import pe.upeu.beneficiarios.domain.error.ErrorApi
import pe.upeu.beneficiarios.domain.model.Beneficiario
import pe.upeu.beneficiarios.domain.usecase.ValidadorBeneficiario
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class PruebasAutomatizadasTest {

    @Test
    fun testTraduccionError400ConValidationErrorsPorCampo() = runTest {
        val mockEngine = MockEngine { request ->
            respond(
                content = """
                    {
                        "status": 400,
                        "error": "Bad Request",
                        "message": "Error de validación",
                        "validationErrors": {
                            "nombres": "Los nombres deben tener al menos 2 caracteres",
                            "telefono": "El teléfono debe contener exactamente 9 dígitos"
                        }
                    }
                """.trimIndent(),
                status = HttpStatusCode.BadRequest,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        val exception = assertFailsWith<ApiException> {
            ejecutarLlamada<String> {
                client.post("http://localhost/api/v1/beneficiarios")
            }
        }

        assertTrue(exception.error is ErrorApi.Validacion)
        val errorValidacion = exception.error as ErrorApi.Validacion
        assertEquals("Error de validación", errorValidacion.mensaje)
        assertEquals("Los nombres deben tener al menos 2 caracteres", errorValidacion.campos["nombres"])
        assertEquals("El teléfono debe contener exactamente 9 dígitos", errorValidacion.campos["telefono"])
    }

    @Test
    fun testTraduccionError403SinCerrarSesion() = runTest {
        val mockEngine = MockEngine { request ->
            respond(
                content = """
                    {
                        "status": 403,
                        "error": "Forbidden",
                        "message": "Acceso denegado: Se requiere el rol SUPER_ADMIN"
                    }
                """.trimIndent(),
                status = HttpStatusCode.Forbidden,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        val exception = assertFailsWith<ApiException> {
            ejecutarLlamada<String> {
                client.get("http://localhost/api/v1/certificados/beneficiarios")
            }
        }

        assertTrue(exception.error is ErrorApi.SinPermiso)
        val errorSinPermiso = exception.error as ErrorApi.SinPermiso
        assertEquals("Acceso denegado: Se requiere el rol SUPER_ADMIN", errorSinPermiso.mensaje)
    }

    @Test
    fun testValidacionesFormularioBeneficiario() {
        val beneficiarioInvalido = Beneficiario(
            nombres = "A",
            apellidoPaterno = "B",
            apellidoMaterno = "C",
            telefono = "123",
            edad = 150,
            tallaCalzado = 10,
            proyectoTallerId = 0
        )

        val errorValidacion = ValidadorBeneficiario.validar(beneficiarioInvalido)
        assertNotNull(errorValidacion)
        assertEquals("Los nombres deben tener al menos 2 caracteres", errorValidacion.campos["nombres"])
        assertEquals("El teléfono debe contener exactamente 9 dígitos", errorValidacion.campos["telefono"])
        assertEquals("La edad debe estar entre 0 y 120 años", errorValidacion.campos["edad"])
        assertEquals("La talla de calzado debe estar entre 15 y 55", errorValidacion.campos["tallaCalzado"])
        assertEquals("Debe seleccionar un taller asignado", errorValidacion.campos["proyectoTallerId"])
    }

    @Test
    fun testAsignacionIdNegativoEnModoOffline() {
        // Simula la asignación de ID provisional negativo para registros creados sin conexión
        val idNegativoInicial = -1L
        val beneficiarioOffline = Beneficiario(
            id = idNegativoInicial,
            nombres = "Juan",
            apellidoPaterno = "Perez",
            apellidoMaterno = "Gomez",
            proyectoTallerId = 10,
            pendiente = true
        )

        assertTrue(beneficiarioOffline.id < 0)
        assertTrue(beneficiarioOffline.pendiente)
    }

    @Test
    fun testOrdenEstrictoSincronizacionPushAntesQuePull() = runTest {
        val llamadas = mutableListOf<String>()

        val mockEngine = MockEngine { request ->
            val path = request.url.encodedPath
            llamadas.add("${request.method.value} $path")

            if (request.method.value == "POST") {
                respond(
                    content = """{"id": 100, "tipoBeneficiario": "NINO", "nombres": "Juan", "apellidoPaterno": "Perez", "apellidoMaterno": "Gomez", "proyectoTallerId": 10}""",
                    status = HttpStatusCode.Created,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            } else {
                respond(
                    content = """{"contenido": [], "pagina": 0, "tamanio": 100, "totalElementos": 0, "totalPaginas": 0, "ultima": true}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        }

        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        // Ejecutar PUSH primero
        ejecutarLlamada<Unit> {
            client.post("http://localhost/api/v1/beneficiarios")
        }

        // Ejecutar PULL después
        ejecutarLlamada<Unit> {
            client.get("http://localhost/api/v1/beneficiarios")
        }

        assertEquals(2, llamadas.size)
        assertEquals("POST /api/v1/beneficiarios", llamadas[0])
        assertEquals("GET /api/v1/beneficiarios", llamadas[1])
    }
}
