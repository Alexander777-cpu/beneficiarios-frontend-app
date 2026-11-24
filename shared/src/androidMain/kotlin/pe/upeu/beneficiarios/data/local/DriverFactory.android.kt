package pe.upeu.beneficiarios.data.local

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import pe.upeu.beneficiarios.db.BeneficiariosDb

actual fun createDriver(context: Any?): SqlDriver {
    require(context is Context) { "Context must be provided for Android SqlDriver" }
    return try {
        val driver = AndroidSqliteDriver(BeneficiariosDb.Schema, context, "beneficiarios_local.db")
        // Test driver schema query
        driver.execute(null, "SELECT count(*) FROM beneficiario_local", 0)
        driver
    } catch (e: Exception) {
        runCatching { context.deleteDatabase("beneficiarios_local.db") }
        AndroidSqliteDriver(BeneficiariosDb.Schema, context, "beneficiarios_local.db")
    }
}
