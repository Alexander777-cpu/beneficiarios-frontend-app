package pe.upeu.beneficiarios.data.local

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import pe.upeu.beneficiarios.db.BeneficiariosDb

actual fun createDriver(context: Any?): SqlDriver {
    require(context is Context) { "Context must be provided for Android SqlDriver" }
    return AndroidSqliteDriver(BeneficiariosDb.Schema, context, "beneficiarios_local.db")
}
