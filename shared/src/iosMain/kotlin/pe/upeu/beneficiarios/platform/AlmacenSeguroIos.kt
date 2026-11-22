package pe.upeu.beneficiarios.platform

import kotlinx.serialization.json.Json
import platform.Foundation.NSUserDefaults
import pe.upeu.beneficiarios.domain.model.Sesion
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro

class AlmacenSeguroIos : AlmacenSeguro {
    private val userDefaults = NSUserDefaults.standardUserDefaults
    private val json = Json { ignoreUnknownKeys = true }

    override fun guardarToken(token: String) {
        userDefaults.setObject(token, "jwt_token")
    }

    override fun obtenerToken(): String? {
        return userDefaults.stringForKey("jwt_token")
    }

    override fun guardarBaseUrl(url: String) {
        userDefaults.setObject(url, "base_url")
    }

    override fun obtenerBaseUrl(): String {
        return userDefaults.stringForKey("base_url") ?: "http://172.17.26.5:8080"
    }

    override fun guardarSesion(sesion: Sesion) {
        val jsonString = json.encodeToString(Sesion.serializer(), sesion)
        userDefaults.setObject(jsonString, "sesion_usuario")
        guardarToken(sesion.token)
    }

    override fun obtenerSesion(): Sesion? {
        val jsonString = userDefaults.stringForKey("sesion_usuario") ?: return null
        return try {
            json.decodeFromString(Sesion.serializer(), jsonString)
        } catch (e: Exception) {
            null
        }
    }

    override fun limpiar() {
        userDefaults.removeObjectForKey("jwt_token")
        userDefaults.removeObjectForKey("sesion_usuario")
    }
}
