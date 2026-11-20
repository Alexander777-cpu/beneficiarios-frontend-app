package pe.upeu.beneficiarios

import android.app.Application
import org.koin.android.ext.koin.androidContext
import pe.upeu.beneficiarios.di.initKoin

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@MainApplication)
        }
    }
}
