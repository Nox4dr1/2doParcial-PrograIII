package com.upb.a2doparc.ui.comun

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.upb.a2doparc.ui.theme._2doParcTheme

/*
 * Vistas reutilizables para los tres estados "especiales" de una pantalla:
 * cargando, error y sin datos. Todas se muestran centradas y con texto claro.
 */

/** Círculo girando con el texto "Cargando…". */
@Composable
fun IndicadorCargando(modifier: Modifier = Modifier) {
    MensajeCentrado(modifier = modifier) {
        CircularProgressIndicator()
        Text("Cargando…", style = MaterialTheme.typography.titleMedium)
    }
}

/**
 * Mensaje de error con un botón para volver a intentar.
 *
 * @param mensaje explicación del error, en español.
 * @param onReintentar acción del botón "Reintentar".
 */
@Composable
fun MensajeError(mensaje: String, onReintentar: () -> Unit, modifier: Modifier = Modifier) {
    MensajeCentrado(modifier = modifier) {
        Text("⚠", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.error)
        Text(
            text = mensaje,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Button(onClick = onReintentar) { Text("Reintentar") }
    }
}

/**
 * Aviso de que todavía no hay datos, con un botón para pedirlos.
 *
 * @param onActualizar acción del botón "Actualizar".
 */
@Composable
fun MensajeSinDatos(onActualizar: () -> Unit, modifier: Modifier = Modifier) {
    MensajeCentrado(modifier = modifier) {
        Text("ℹ", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
        Text("Todavía no hay datos", style = MaterialTheme.typography.titleMedium)
        Button(onClick = onActualizar) { Text("Actualizar") }
    }
}

/** Columna centrada que usan los tres mensajes anteriores. */
@Composable
private fun MensajeCentrado(
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        contenido()
    }
}

@Preview(showBackground = true)
@Composable
private fun IndicadorCargandoPreview() {
    _2doParcTheme { IndicadorCargando() }
}

@Preview(showBackground = true)
@Composable
private fun MensajeErrorPreview() {
    _2doParcTheme {
        MensajeError(mensaje = "No se pudo conectar. Revisa tu conexión a internet.", onReintentar = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun MensajeSinDatosPreview() {
    _2doParcTheme { MensajeSinDatos(onActualizar = {}) }
}
