package pe.upeu.beneficiarios.platform

import android.os.Build

actual fun obtenerInfoDispositivo(): String {
    return "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) - ${Build.MANUFACTURER} ${Build.MODEL}"
}
