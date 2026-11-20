package pe.upeu.beneficiarios.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val AzulMarinoUpeu = Color(0xFF003B71)
val AzulProfundoUpeu = Color(0xFF002447)
val AzulSuaveUpeu = Color(0xFFD6E4F5)
val DoradoUpeu = Color(0xFFE5A823)
val FondoClaro = Color(0xFFF5F7FA)
val BlancoSurface = Color(0xFFFFFFFF)
val VerdeExito = Color(0xFF198754)
val RojoError = Color(0xFFDC3545)

private val LightColorScheme = lightColorScheme(
    primary = AzulMarinoUpeu,
    onPrimary = Color.White,
    primaryContainer = AzulSuaveUpeu,
    onPrimaryContainer = AzulProfundoUpeu,
    secondary = DoradoUpeu,
    onSecondary = Color.Black,
    background = FondoClaro,
    onBackground = Color(0xFF1C1B1F),
    surface = BlancoSurface,
    onSurface = Color(0xFF1C1B1F),
    error = RojoError,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8BB8F5),
    onPrimary = AzulProfundoUpeu,
    primaryContainer = AzulMarinoUpeu,
    onPrimaryContainer = AzulSuaveUpeu,
    secondary = DoradoUpeu,
    onSecondary = Color.Black,
    background = Color(0xFF121212),
    onBackground = Color(0xFFE6E1E5),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFE6E1E5),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

@Composable
fun UpeuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
