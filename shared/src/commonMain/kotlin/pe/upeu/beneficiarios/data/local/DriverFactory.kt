package pe.upeu.beneficiarios.data.local

import app.cash.sqldelight.db.SqlDriver

expect fun createDriver(context: Any? = null): SqlDriver
