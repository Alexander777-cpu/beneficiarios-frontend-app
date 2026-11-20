package pe.upeu.beneficiarios.platform

import platform.UIKit.UIDevice

actual fun obtenerInfoDispositivo(): String {
    return "iOS ${UIDevice.currentDevice.systemVersion} - ${UIDevice.currentDevice.model}"
}
