package pe.upeu.beneficiarios.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.authProvider
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import pe.upeu.beneficiarios.data.remote.dto.ErrorResponseDto
import pe.upeu.beneficiarios.domain.error.ApiException
import pe.upeu.beneficiarios.domain.error.ErrorApi
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro

class CustomKtorLogger : Logger {
    override fun log(message: String) {
        println("[KTOR] $message")
    }
}

fun limpiarCacheToken(client: HttpClient) {
    client.authProvider<BearerAuthProvider>()?.clearToken()
}

fun createHttpClient(almacenSeguro: AlmacenSeguro): HttpClient {
    return HttpClient(createHttpClientEngine()) {
        expectSuccess = false

        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
                encodeDefaults = true
            })
        }

        install(HttpTimeout) {
            connectTimeoutMillis = 12_000
            requestTimeoutMillis = 20_000
            socketTimeoutMillis = 20_000
        }

        install(Logging) {
            logger = CustomKtorLogger()
            level = LogLevel.INFO
            sanitizeHeader { it.equals(HttpHeaders.Authorization, ignoreCase = true) }
        }

        install(Auth) {
            bearer {
                loadTokens {
                    val token = almacenSeguro.obtenerToken()
                    if (!token.isNullOrBlank()) {
                        BearerTokens(token, token)
                    } else null
                }
                sendWithoutRequest { request ->
                    !request.url.pathSegments.contains("login")
                }
            }
        }
    }
}

suspend inline fun <reified T> ejecutarLlamada(bloque: () -> HttpResponse): T {
    val response = try {
        bloque()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        throw ApiException(ErrorApi.SinConexion)
    }

    if (response.status.isSuccess()) {
        if (response.status == HttpStatusCode.NoContent || Unit is T) {
            @Suppress("UNCHECKED_CAST")
            return Unit as T
        }
        return response.body()
    }

    val errorDto = try {
        response.body<ErrorResponseDto>()
    } catch (e: Throwable) {
        null
    }

    val mensaje = errorDto?.message ?: errorDto?.error ?: "Error en la petición"

    val errorApi = when (response.status) {
        HttpStatusCode.BadRequest -> ErrorApi.Validacion(
            mensaje = mensaje,
            campos = errorDto?.validationErrors ?: emptyMap()
        )
        HttpStatusCode.Unauthorized -> ErrorApi.NoAutenticado
        HttpStatusCode.Forbidden -> ErrorApi.SinPermiso(mensaje)
        HttpStatusCode.NotFound -> ErrorApi.NoEncontrado
        HttpStatusCode.Conflict -> ErrorApi.Conflicto(mensaje)
        else -> ErrorApi.Servidor(response.status.value, mensaje)
    }

    throw ApiException(errorApi)
}
