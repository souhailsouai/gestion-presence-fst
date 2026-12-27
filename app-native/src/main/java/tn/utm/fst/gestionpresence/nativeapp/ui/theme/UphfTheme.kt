package tn.utm.fst.gestionpresence.nativeapp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Palette du laboratoire 2MSiPI (choix B) : indigo, titres bleu nuit, fond lavande, bandeau bleu nuit en haut ; mode sombre automatique. */
object Uphf {
    /** Suit le thème du téléphone (réglé par [UphfTheme]). Lecture observée : tout se redessine au changement. */
    var dark by mutableStateOf(false)
    private fun c(light: Long, night: Long) = Color(if (dark) night else light)
    val Teal get() = c(0xFF354A95, 0xFF9AACEB)
    val TealDark get() = c(0xFF27377A, 0xFFB8C5F2)
    val TealSoft get() = c(0xFFE8EAF6, 0xFF222B57)
    /** Texte posé sur un fond Teal. */
    val OnTeal get() = c(0xFFFFFFFF, 0xFF0E1220)
    val Ochre get() = c(0xFF9A7333, 0xFFE2C08A)
    val OchreDark get() = c(0xFF82602A, 0xFFE9CC9C)
    val OchreSoft get() = c(0xFFF6F0E6, 0xFF3A2F1C)
    val Title get() = c(0xFF192448, 0xFFE8EAF4)
    val Text get() = c(0xFF515B75, 0xFFC5CADA)
    val Muted get() = c(0xFF5F6883, 0xFF9CA3BA)
    val Line get() = c(0xFFDEDEE9, 0xFF2A3150)
    /** Fond gris clair des écrans et blocs blancs arrondis (One UI). */
    val Background get() = c(0xFFF5F5FC, 0xFF0E1220)
    val Surface get() = c(0xFFFFFFFF, 0xFF1A2033)
    /** Bandeau bleu nuit du haut (comme l'application du laboratoire) et texte posé dessus. */
    val Band get() = c(0xFF1D2751, 0xFF151B36)
    val OnBand get() = Color(0xFFFFFFFF)
    val OnBandMuted get() = Color(0xFFC9CDEA)
    val Good get() = Teal
    val Mid get() = c(0xFFB08A45, 0xFFE2C08A)
    val Bad get() = c(0xFFAD3526, 0xFFF09A8F)
    val BadSoft get() = c(0xFFF9ECEA, 0xFF3A1F1C)
    val Late get() = Mid
    val Justified get() = c(0xFF6E8FB0, 0xFF9DB8D4)

    fun rateColor(rate: Float): Color = when {
        rate >= 85f -> Good
        rate >= 70f -> Mid
        else -> Bad
    }
}

private fun uphfColors() = (if (Uphf.dark) darkColorScheme(
    primary = Uphf.Teal, onPrimary = Uphf.OnTeal, primaryContainer = Uphf.TealSoft, onPrimaryContainer = Uphf.TealDark,
    secondary = Uphf.Ochre, onSecondary = Color(0xFF1D1A14), secondaryContainer = Uphf.OchreSoft, onSecondaryContainer = Uphf.OchreDark,
    tertiary = Uphf.Title, background = Uphf.Background, onBackground = Uphf.Title, surface = Uphf.Surface, onSurface = Uphf.Title,
    surfaceVariant = Color(0xFF242B45), onSurfaceVariant = Uphf.Text, outline = Uphf.Line, outlineVariant = Uphf.Line, error = Uphf.Bad, errorContainer = Uphf.BadSoft,
    surfaceContainer = Uphf.Surface, surfaceContainerHigh = Color(0xFF242B45), surfaceContainerLow = Uphf.Surface
) else lightColorScheme(
    primary = Uphf.Teal,
    onPrimary = Color.White,
    primaryContainer = Uphf.TealSoft,
    onPrimaryContainer = Uphf.TealDark,
    secondary = Uphf.Ochre,
    onSecondary = Color(0xFF1D1A14),
    secondaryContainer = Uphf.OchreSoft,
    onSecondaryContainer = Uphf.OchreDark,
    tertiary = Uphf.Title,
    background = Uphf.Background,
    onBackground = Uphf.Title,
    surface = Color.White,
    onSurface = Uphf.Title,
    surfaceVariant = Color(0xFFF0F0F8),
    onSurfaceVariant = Uphf.Text,
    outline = Uphf.Line,
    outlineVariant = Uphf.Line,
    error = Uphf.Bad,
    errorContainer = Uphf.BadSoft,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerLow = Color.White
))

private val UphfType = Typography(
    displaySmall = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.3).sp),
    headlineSmall = TextStyle(fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
    titleSmall = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
)

private val UphfShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun UphfTheme(content: @Composable () -> Unit) {
    Uphf.dark = isSystemInDarkTheme()
    MaterialTheme(colorScheme = uphfColors(), typography = UphfType, shapes = UphfShapes, content = content)
}
