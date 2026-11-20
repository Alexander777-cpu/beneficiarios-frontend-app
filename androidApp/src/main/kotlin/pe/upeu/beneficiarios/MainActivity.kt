package pe.upeu.beneficiarios

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import pe.upeu.beneficiarios.platform.AndroidActivityHolder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
