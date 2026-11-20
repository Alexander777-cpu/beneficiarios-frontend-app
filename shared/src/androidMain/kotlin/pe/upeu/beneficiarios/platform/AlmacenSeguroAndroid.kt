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
        } catch (e: Exception) {
            context.getSharedPreferences("beneficiarios_prefs", Context.MODE_PRIVATE)
        }
    }

    override fun guardarToken(token: String) {
        prefs.edit().putString("jwt_token", token).apply()
    }

    override fun obtenerToken(): String? {
        return prefs.getString("jwt_token", null)
    }

    override fun guardarBaseUrl(url: String) {
        prefs.edit().putString("base_url", url).apply()
    }

    override fun obtenerBaseUrl(): String {
        return prefs.getString("base_url", null) ?: "http://10.0.2.2:8080"
    }

    override fun guardarSesion(sesion: Sesion) {
        val jsonString = json.encodeToString(Sesion.serializer(), sesion)
        prefs.edit().putString("sesion_usuario", jsonString).apply()
        guardarToken(sesion.token)
    }

    override fun obtenerSesion(): Sesion? {
        val jsonString = prefs.getString("sesion_usuario", null) ?: return null
        return try {
            json.decodeFromString(Sesion.serializer(), jsonString)
        } catch (e: Exception) {
            null
        }
    }

    override fun limpiar() {
        prefs.edit().remove("jwt_token").remove("sesion_usuario").apply()
    }
}
