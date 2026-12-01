package pe.upeu.beneficiarios.platform

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.serialization.json.Json
import pe.upeu.beneficiarios.domain.model.Sesion
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro

class AlmacenSeguroAndroid(private val context: Context) : AlmacenSeguro {
    private val json = Json { ignoreUnknownKeys = true }
    private val prefs: SharedPreferences by lazy {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                "beneficiarios_secure_prefs",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Throwable) {
            context.getSharedPreferences("beneficiarios_prefs", Context.MODE_PRIVATE)
        }
    }

    override fun guardarToken(token: String) {
        runCatching { prefs.edit().putString("jwt_token", token).apply() }
    }

    override fun obtenerToken(): String? {
        return runCatching { prefs.getString("jwt_token", null) }.getOrNull()
    }

    override fun guardarBaseUrl(url: String) {
        runCatching { prefs.edit().putString("base_url", url).apply() }
    }

    override fun obtenerBaseUrl(): String {
        val url = runCatching { prefs.getString("base_url", null) }.getOrNull()?.trim()
        if (url.isNullOrBlank() || url.contains("172.17.") || url.contains("10.40.53") || url.contains("192.168.18") || url.contains("10.0.2.2")) {
            val nuevaUrl = "https://beneficiarios-backend-app.onrender.com"
            guardarBaseUrl(nuevaUrl)
            return nuevaUrl
        }
        return url
    }

    override fun guardarSesion(sesion: Sesion) {
        runCatching {
            val jsonString = json.encodeToString(Sesion.serializer(), sesion)
            prefs.edit().putString("sesion_usuario", jsonString).apply()
            guardarToken(sesion.token)
        }
    }

    override fun obtenerSesion(): Sesion? {
        return runCatching {
            val jsonString = prefs.getString("sesion_usuario", null) ?: return null
            json.decodeFromString(Sesion.serializer(), jsonString)
        }.getOrNull()
    }

    override fun guardarModoOscuro(esOscuro: Boolean) {
        runCatching { prefs.edit().putBoolean("modo_oscuro", esOscuro).apply() }
    }

    override fun obtenerModoOscuro(): Boolean {
        return runCatching { prefs.getBoolean("modo_oscuro", false) }.getOrDefault(false)
    }

    override fun limpiar() {
        runCatching { prefs.edit().remove("jwt_token").remove("sesion_usuario").apply() }
    }
}
