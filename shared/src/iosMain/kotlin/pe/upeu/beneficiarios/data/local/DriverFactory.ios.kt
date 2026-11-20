package pe.upeu.beneficiarios.data.local

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import pe.upeu.beneficiarios.db.BeneficiariosDb

actual fun createDriver(context: Any?): SqlDriver {
    return NativeSqliteDriver(BeneficiariosDb.Schema, "beneficiarios.db")
}
