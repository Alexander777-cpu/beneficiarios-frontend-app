package pe.upeu.beneficiarios.platform

actual fun fechaActual(): String = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT).format(java.util.Date())
