package pe.upeu.beneficiarios

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import org.koin.android.ext.koin.androidContext
import pe.upeu.beneficiarios.di.initKoin
import pe.upeu.beneficiarios.platform.AndroidActivityHolder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initKoin {
            androidContext(this@MainActivity.applicationContext)
        }
        AndroidActivityHolder.current = this
        setContent {
            App()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (AndroidActivityHolder.current == this) {
            AndroidActivityHolder.current = null
        }
    }
}
