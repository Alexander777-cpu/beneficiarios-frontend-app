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
val FondoClaro = Color(0xFFF4F6F9)
val BlancoSurface = Color(0xFFFFFFFF)
val VerdeEsmeralda = Color(0xFF15803D)
val AmbarSuave = Color(0xFFD97706)
val RojoCarmesi = Color(0xFFDC2626)
val CianAzul = Color(0xFF0284C7)
val BordeGris = Color(0xFFE2E8F0)

// Dark Mode UPeU Colors
val FondoOscuroNoche = Color(0xFF0B1320)
val SuperficieOscura = Color(0xFF152238)
val BordeOscuro = Color(0xFF334155)
val TextoClaroOscuro = Color(0xFFFFFFFF)
val AzulAdaptadoOscuro = Color(0xFF60A5FA)
val DoradoAdaptadoOscuro = Color(0xFFFBBF24)

val VerdeExito = VerdeEsmeralda
val RojoPeligro = RojoCarmesi
val AmbarEdicion = AmbarSuave

private val LightColorScheme = lightColorScheme(
    primary = AzulMarinoUpeu,
    onPrimary = Color.White,
    primaryContainer = AzulSuaveUpeu,
    onPrimaryContainer = AzulProfundoUpeu,
    secondary = DoradoUpeu,
    onSecondary = Color.Black,
    background = FondoClaro,
    onBackground = Color(0xFF0F172A),
    surface = BlancoSurface,
    onSurface = Color(0xFF0F172A),
    onSurfaceVariant = Color(0xFF334155),
    outlineVariant = Color(0xFFCBD5E1),
    error = RojoCarmesi,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = AzulAdaptadoOscuro,
    onPrimary = Color.White,
    primaryContainer = SuperficieOscura,
    onPrimaryContainer = TextoClaroOscuro,
    secondary = DoradoAdaptadoOscuro,
    onSecondary = Color.Black,
    background = FondoOscuroNoche,
    onBackground = TextoClaroOscuro,
    surface = SuperficieOscura,
    onSurface = TextoClaroOscuro,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outlineVariant = BordeOscuro,
    error = Color(0xFFF87171),
    onError = Color.White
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
