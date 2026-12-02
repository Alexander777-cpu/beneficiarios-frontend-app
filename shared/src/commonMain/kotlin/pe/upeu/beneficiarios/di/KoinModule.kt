package pe.upeu.beneficiarios.di

import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.koin.mp.KoinPlatformTools
import pe.upeu.beneficiarios.data.firebase.TelemetriaFirebase
import pe.upeu.beneficiarios.data.remote.createHttpClient
import pe.upeu.beneficiarios.data.repository.AdminRepositoryImpl
import pe.upeu.beneficiarios.data.repository.AsistenciaRepositoryImpl
import pe.upeu.beneficiarios.data.repository.AuthRepositoryImpl
import pe.upeu.beneficiarios.data.repository.BeneficiarioRepositoryImpl
import pe.upeu.beneficiarios.data.repository.CatalogoRepositoryImpl
import pe.upeu.beneficiarios.data.repository.CertificadoRepositoryImpl
import pe.upeu.beneficiarios.db.BeneficiariosDb
import pe.upeu.beneficiarios.domain.port.Telemetria
import pe.upeu.beneficiarios.domain.repository.AdminRepository
import pe.upeu.beneficiarios.domain.repository.AsistenciaRepository
import pe.upeu.beneficiarios.domain.repository.AuthRepository
import pe.upeu.beneficiarios.domain.repository.BeneficiarioRepository
import pe.upeu.beneficiarios.domain.repository.CatalogoRepository
import pe.upeu.beneficiarios.domain.repository.CertificadoRepository
import pe.upeu.beneficiarios.presentation.viewmodel.AdminViewModel
import pe.upeu.beneficiarios.presentation.viewmodel.AsistenciaViewModel
import pe.upeu.beneficiarios.presentation.viewmodel.AuthViewModel
import pe.upeu.beneficiarios.presentation.viewmodel.BeneficiariosViewModel
import pe.upeu.beneficiarios.presentation.viewmodel.CatalogoViewModel
import pe.upeu.beneficiarios.presentation.viewmodel.CertificadosViewModel

expect val platformModule: Module

val sharedModule = module {
    single { BeneficiariosDb(get()) }
    single { createHttpClient(get()) }
    single<Telemetria> { TelemetriaFirebase() }

    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<BeneficiarioRepository> { BeneficiarioRepositoryImpl(get(), get(), get()) }
    single<AdminRepository> { AdminRepositoryImpl(get(), get()) }
    single<CatalogoRepository> { CatalogoRepositoryImpl(get(), get(), get()) }
    single<AsistenciaRepository> { AsistenciaRepositoryImpl(get(), get()) }
    single<CertificadoRepository> { CertificadoRepositoryImpl(get(), get()) }

    viewModelOf(::AuthViewModel)
    viewModelOf(::BeneficiariosViewModel)
    viewModelOf(::AsistenciaViewModel)
    viewModelOf(::CertificadosViewModel)
    viewModelOf(::CatalogoViewModel)
    viewModelOf(::AdminViewModel)
}

fun initKoin(appDeclaration: KoinAppDeclaration = {}) {
    if (KoinPlatformTools.defaultContext().getOrNull() == null) {
        startKoin {
            appDeclaration()
            modules(platformModule, sharedModule)
        }
    }
}
