package com.upb.a2doparc.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Esquema de colores claro "Andino natural". */
private val EsquemaAndino = lightColorScheme(
    primary = VerdeBosque,
    onPrimary = Color.White,
    primaryContainer = VerdeClaro,
    onPrimaryContainer = TextoOscuro,
    secondary = AzulCielo,
    onSecondary = Color.White,
    secondaryContainer = AzulClaro,
    onSecondaryContainer = TextoOscuro,
    tertiary = Arena,
    onTertiary = TextoOscuro,
    tertiaryContainer = ArenaClara,
    onTertiaryContainer = TextoOscuro,
    background = Crema,
    onBackground = TextoOscuro,
    surface = Crema,
    onSurface = TextoOscuro,
    surfaceContainer = BlancoTarjeta,
    surfaceContainerHighest = BlancoTarjeta
)

/**
 * Tema de la app. Usa siempre la paleta "Andino natural" (sin colores dinámicos del sistema)
 * y la tipografía grande y legible de [Typography].
 *
 * @param dynamicColor se deja en `false` para que la app siempre tenga sus propios colores.
 */
@Composable
fun _2doParcTheme(
    @Suppress("UNUSED_PARAMETER") dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EsquemaAndino,
        typography = Typography,
        content = content
    )
}
