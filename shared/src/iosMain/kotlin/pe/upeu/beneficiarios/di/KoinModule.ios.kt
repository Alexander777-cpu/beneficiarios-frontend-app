package pe.upeu.beneficiarios.di

import org.koin.dsl.module
import pe.upeu.beneficiarios.data.local.createDriver
import pe.upeu.beneficiarios.domain.permiso.GestorPermisos
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro
import pe.upeu.beneficiarios.domain.repository.CompartidorCertificado
import pe.upeu.beneficiarios.platform.AlmacenSeguroIos
import pe.upeu.beneficiarios.platform.CompartidorCertificadoIos
import pe.upeu.beneficiarios.platform.GestorPermisosIos

actual val platformModule = module {
    single { createDriver() }
    single<AlmacenSeguro> { AlmacenSeguroIos() }
    single<CompartidorCertificado> { CompartidorCertificadoIos() }
    single<GestorPermisos> { GestorPermisosIos() }
}
