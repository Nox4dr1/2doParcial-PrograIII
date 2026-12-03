package com.upb.a2doparc.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** Esquema claro "Andino". */
private val EsquemaClaro = lightColorScheme(
    primary = LagunaClaro,
    onPrimary = SobreLagunaClaro,
    primaryContainer = LagunaContClaro,
    onPrimaryContainer = SobreLagunaContClaro,
    secondary = CieloClaro,
    onSecondary = SobreCieloClaro,
    secondaryContainer = CieloContClaro,
    onSecondaryContainer = SobreCieloContClaro,
    tertiary = AdobeClaro,
    onTertiary = SobreAdobeClaro,
    tertiaryContainer = AdobeContClaro,
    onTertiaryContainer = SobreAdobeContClaro,
    background = FondoClaro,
    onBackground = TextoClaro,
    surface = FondoClaro,
    onSurface = TextoClaro,
    surfaceVariant = VarianteClaro,
    onSurfaceVariant = SobreVarianteClaro,
    outline = ContornoClaro,
    outlineVariant = ContornoSuaveClaro,
    surfaceContainerLowest = ContenedorMinClaro,
    surfaceContainerLow = ContenedorBajoClaro,
    surfaceContainer = ContenedorClaro,
    surfaceContainerHigh = ContenedorAltoClaro,
    surfaceContainerHighest = ContenedorMaxClaro
)

/** Esquema oscuro "Andino". */
private val EsquemaOscuro = darkColorScheme(
    primary = LagunaOscuro,
    onPrimary = SobreLagunaOscuro,
    primaryContainer = LagunaContOscuro,
    onPrimaryContainer = SobreLagunaContOscuro,
    secondary = CieloOscuro,
    onSecondary = SobreCieloOscuro,
    secondaryContainer = CieloContOscuro,
    onSecondaryContainer = SobreCieloContOscuro,
    tertiary = AdobeOscuro,
    onTertiary = SobreAdobeOscuro,
    tertiaryContainer = AdobeContOscuro,
    onTertiaryContainer = SobreAdobeContOscuro,
    background = FondoOscuro,
    onBackground = TextoOscuro,
    surface = FondoOscuro,
    onSurface = TextoOscuro,
    surfaceVariant = VarianteOscuro,
    onSurfaceVariant = SobreVarianteOscuro,
    outline = ContornoOscuro,
    outlineVariant = ContornoSuaveOscuro,
    surfaceContainerLowest = ContenedorMinOscuro,
    surfaceContainerLow = ContenedorBajoOscuro,
    surfaceContainer = ContenedorOscuro,
    surfaceContainerHigh = ContenedorAltoOscuro,
    surfaceContainerHighest = ContenedorMaxOscuro
)

/** Esquinas redondeadas generosas, como en el diseño actual de Material 3. */
private val Formas = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

/**
 * Tema de la app: paleta "Andino" en modo claro u oscuro (sigue la configuración del teléfono),
 * tipografía legible de [Typography] y esquinas redondeadas de [Formas].
 *
 * @param temaOscuro `true` para usar el esquema oscuro; por defecto, el que tenga el teléfono.
 * @param colorDinamico `true` para tomar los colores del fondo de pantalla (Material You, Android 12+).
 * Se deja en `false` para que la app conserve su identidad visual.
 */
@Composable
fun _2doParcTheme(
    temaOscuro: Boolean = isSystemInDarkTheme(),
    colorDinamico: Boolean = false,
    content: @Composable () -> Unit
) {
    val esquema = when {
        colorDinamico && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val contexto = LocalContext.current
            if (temaOscuro) dynamicDarkColorScheme(contexto) else dynamicLightColorScheme(contexto)
        }
        temaOscuro -> EsquemaOscuro
        else -> EsquemaClaro
    }
    MaterialTheme(
        colorScheme = esquema,
        typography = Typography,
        shapes = Formas,
        content = content
    )
}
