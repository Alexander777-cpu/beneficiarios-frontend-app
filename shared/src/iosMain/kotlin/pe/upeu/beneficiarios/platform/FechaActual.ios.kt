package pe.upeu.beneficiarios.platform

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter

actual fun fechaActual(): String = NSDateFormatter().apply { dateFormat = "yyyy-MM-dd" }.stringFromDate(NSDate())
