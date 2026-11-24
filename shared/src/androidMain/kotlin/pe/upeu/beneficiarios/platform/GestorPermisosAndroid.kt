package pe.upeu.beneficiarios.platform

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import pe.upeu.beneficiarios.domain.permiso.EstadoPermiso
import pe.upeu.beneficiarios.domain.permiso.GestorPermisos
import pe.upeu.beneficiarios.domain.permiso.Permiso

class GestorPermisosAndroid(private val context: Context) : GestorPermisos {

    override suspend fun estado(p: Permiso): EstadoPermiso {
        val permisoManifest = when (p) {
            Permiso.NOTIFICACIONES -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.POST_NOTIFICATIONS
            } else null
            Permiso.ALMACENAMIENTO -> if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            } else null
        }

        if (permisoManifest == null) return EstadoPermiso.Concedido

        val concedido = ContextCompat.checkSelfPermission(context, permisoManifest) == PackageManager.PERMISSION_GRANTED
        return if (concedido) EstadoPermiso.Concedido else EstadoPermiso.Denegado
    }

    override suspend fun solicitar(p: Permiso): EstadoPermiso {
        val estadoActual = estado(p)
        if (estadoActual is EstadoPermiso.Concedido) return EstadoPermiso.Concedido
        return estadoActual
    }

    override fun abrirAjustes() {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
