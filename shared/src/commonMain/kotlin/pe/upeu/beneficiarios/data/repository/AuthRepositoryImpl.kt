package pe.upeu.beneficiarios.data.repository

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import pe.upeu.beneficiarios.data.remote.dto.LoginRequestDto
import pe.upeu.beneficiarios.data.remote.dto.LoginResponseDto
import pe.upeu.beneficiarios.data.remote.ejecutarLlamada
import pe.upeu.beneficiarios.data.remote.limpiarCacheToken
import pe.upeu.beneficiarios.domain.model.Sesion
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro
import pe.upeu.beneficiarios.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val client: HttpClient,
    private val almacenSeguro: AlmacenSeguro
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<Sesion> {
        return runCatching {
            limpiarCacheToken(client)
            val baseUrl = almacenSeguro.obtenerBaseUrl()
            val responseDto: LoginResponseDto = ejecutarLlamada {
                client.post("$baseUrl/api/v1/auth/login") {
                    contentType(ContentType.Application.Json)
                    setBody(LoginRequestDto(username.trim(), password.trim()))
                }
            }

            val sesion = Sesion(
                token = responseDto.token,
                username = responseDto.username,
                nombreCompleto = responseDto.nombreCompleto ?: responseDto.username,
                facultadId = responseDto.facultadId,
                proyectoId = responseDto.proyectoId,
                roles = responseDto.roles,
                privilegios = responseDto.privilegios
            )

            almacenSeguro.guardarSesion(sesion)
            limpiarCacheToken(client)
            sesion
        }
    }

    override suspend fun obtenerPerfil(): Result<Sesion> {
        return runCatching {
            val sesionActual = almacenSeguro.obtenerSesion()
            if (sesionActual != null) {
                sesionActual
            } else {
                val baseUrl = almacenSeguro.obtenerBaseUrl()
                val responseDto: LoginResponseDto = ejecutarLlamada {
                    client.get("$baseUrl/api/v1/auth/me")
                }
                val sesion = Sesion(
                    token = responseDto.token,
                    username = responseDto.username,
                    nombreCompleto = responseDto.nombreCompleto ?: responseDto.username,
                    facultadId = responseDto.facultadId,
                    proyectoId = responseDto.proyectoId,
                    roles = responseDto.roles,
                    privilegios = responseDto.privilegios
                )
                almacenSeguro.guardarSesion(sesion)
                sesion
            }
        }
    }

    override suspend fun logout() {
        almacenSeguro.limpiar()
        limpiarCacheToken(client)
    }
}
