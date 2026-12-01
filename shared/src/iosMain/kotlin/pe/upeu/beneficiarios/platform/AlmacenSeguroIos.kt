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
        val url = userDefaults.stringForKey("base_url")?.trim()
        if (url.isNullOrBlank() || url.contains("172.17.") || url.contains("10.40.53") || url.contains("192.168.18") || url.contains("10.0.2.2")) {
            val nuevaUrl = "https://beneficiarios-backend-app.onrender.com"
            guardarBaseUrl(nuevaUrl)
            return nuevaUrl
        }
        return url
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

    override fun guardarModoOscuro(esOscuro: Boolean) {
        userDefaults.setBool(esOscuro, "modo_oscuro")
    }

    override fun obtenerModoOscuro(): Boolean {
        return userDefaults.boolForKey("modo_oscuro")
    }

    override fun limpiar() {
        userDefaults.removeObjectForKey("jwt_token")
        userDefaults.removeObjectForKey("sesion_usuario")
    }
}
