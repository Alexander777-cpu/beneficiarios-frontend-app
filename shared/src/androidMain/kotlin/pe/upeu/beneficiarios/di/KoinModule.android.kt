package pe.upeu.beneficiarios.di

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import pe.upeu.beneficiarios.data.local.createDriver
import pe.upeu.beneficiarios.domain.permiso.GestorPermisos
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro
import pe.upeu.beneficiarios.domain.repository.CompartidorCertificado
import pe.upeu.beneficiarios.platform.AlmacenSeguroAndroid
import pe.upeu.beneficiarios.platform.CompartidorCertificadoAndroid
import pe.upeu.beneficiarios.platform.GestorPermisosAndroid

actual val platformModule = module {
    single { createDriver(androidContext()) }
    single<AlmacenSeguro> { AlmacenSeguroAndroid(androidContext()) }
    single<CompartidorCertificado> { CompartidorCertificadoAndroid(androidContext()) }
    single<GestorPermisos> { GestorPermisosAndroid(androidContext()) }
}
