package pe.upeu.beneficiarios.data.firebase

import pe.upeu.beneficiarios.domain.port.Telemetria

class TelemetriaFirebase : Telemetria {
    override fun registrarError(error: Throwable, contexto: Map<String, String>) {
        runCatching {
            println("[Telemetria Error] ${error.message} - Contexto: $contexto")
        }
    }

    override fun registrarEvento(nombre: String, datos: Map<String, String>) {
        runCatching {
            println("[Telemetria Evento] $nombre - Datos: $datos")
        }
    }
}
