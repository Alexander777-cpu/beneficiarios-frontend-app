package pe.upeu.beneficiarios.di

import org.koin.dsl.module
import pe.upeu.beneficiarios.data.local.createDriver
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro
import pe.upeu.beneficiarios.domain.repository.CompartidorCertificado
import pe.upeu.beneficiarios.platform.AlmacenSeguroAndroid
import pe.upeu.beneficiarios.platform.CompartidorCertificadoAndroid

actual val platformModule = module {
    single { createDriver(get()) }
    single<AlmacenSeguro> { AlmacenSeguroAndroid(get()) }
    single<CompartidorCertificado> { CompartidorCertificadoAndroid(get()) }
}
