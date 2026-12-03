package pe.upeu.beneficiarios.data.repository

import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import pe.upeu.beneficiarios.data.remote.dto.LoginRequestDto
import pe.upeu.beneficiarios.data.remote.dto.LoginResponseDto
import pe.upeu.beneficiarios.data.remote.ejecutarLlamada
import pe.upeu.beneficiarios.data.remote.limpiarCacheToken
import pe.upeu.beneficiarios.domain.error.ApiException
import pe.upeu.beneficiarios.domain.error.ErrorApi
import pe.upeu.beneficiarios.domain.model.Sesion
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro
import pe.upeu.beneficiarios.domain.repository.AuthRepository

class AuthRepositoryImpl(private val client: HttpClient, private val almacenSeguro: AlmacenSeguro) : AuthRepository {
    override suspend fun login(username: String, password: String): Result<Sesion> = runCatching {
        almacenSeguro.limpiar()
        limpiarCacheToken(client)
        val dto: LoginResponseDto = ejecutarLlamada {
            client.post(almacenSeguro.obtenerBaseUrl() + "/api/v1/auth/login") {
                contentType(ContentType.Application.Json)
                setBody(LoginRequestDto(username.trim(), password))
            }
        }
        val sesion = Sesion(dto.token, dto.username, dto.nombreCompleto, dto.facultadId,
            dto.proyectoId, dto.roles, dto.privilegios)
        almacenSeguro.guardarSesion(sesion)
        limpiarCacheToken(client)
        sesion
    }

    override suspend fun obtenerPerfil(): Result<Sesion> = runCatching {
        val sesion = almacenSeguro.obtenerSesion()
        if (sesion == null || sesion.token == "local_demo_token_sgb") {
            throw ApiException(ErrorApi.NoAutenticado)
        }
        sesion
    }

    override suspend fun logout() {
        almacenSeguro.limpiar()
        limpiarCacheToken(client)
    }
}
