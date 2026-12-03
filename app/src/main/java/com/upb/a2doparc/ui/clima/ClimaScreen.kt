package com.upb.a2doparc.ui.clima

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upb.a2doparc.model.ClimaActual
import com.upb.a2doparc.ui.comun.IndicadorCargando
import com.upb.a2doparc.ui.comun.MensajeError
import com.upb.a2doparc.ui.comun.MensajeSinDatos
import com.upb.a2doparc.ui.theme._2doParcTheme
import com.upb.a2doparc.util.textoActualizadoHace
import kotlinx.coroutines.delay

/**
 * Pantalla Clima. Obtiene el [ClimaViewModel], lee su estado y se lo pasa a [ClimaContenido].
 */
@Composable
fun ClimaScreen(
    modifier: Modifier = Modifier,
    viewModel: ClimaViewModel = viewModel(factory = ClimaViewModel.Factory)
) {
    val estado by viewModel.uiState.collectAsState()
    ClimaContenido(estado = estado, onActualizar = viewModel::actualizar, modifier = modifier)
}

/**
 * Dibuja la pantalla según el estado (no conoce al ViewModel, por eso se puede previsualizar):
 * - hay clima → datos (y si además hubo error, un aviso abajo con "Reintentar");
 * - cargando → círculo; error → mensaje + Reintentar; nada → "Todavía no hay datos".
 * Deslizar hacia abajo sobre los datos también actualiza (pull-to-refresh).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClimaContenido(
    estado: ClimaUiState,
    onActualizar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val avisos = remember { SnackbarHostState() }

    // Si ya se ven datos guardados y falla la actualización, el error se muestra en un aviso (Snackbar).
    LaunchedEffect(estado.error, estado.clima) {
        val mensaje = estado.error
        if (mensaje != null && estado.clima != null) {
            val respuesta = avisos.showSnackbar(mensaje, actionLabel = "Reintentar")
            if (respuesta == SnackbarResult.ActionPerformed) onActualizar()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Solo se muestra el círculo de "deslizar" cuando ya hay datos; sin datos se usa IndicadorCargando.
        PullToRefreshBox(
            isRefreshing = estado.cargando && estado.clima != null,
            onRefresh = onActualizar,
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                estado.clima != null -> ClimaDatos(
                    clima = estado.clima,
                    cargando = estado.cargando,
                    onActualizar = onActualizar
                )
                estado.cargando -> IndicadorCargando()
                estado.error != null -> MensajeError(mensaje = estado.error, onReintentar = onActualizar)
                else -> MensajeSinDatos(onActualizar = onActualizar)
            }
        }
        SnackbarHost(hostState = avisos, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

/**
 * Hora actual que se renueva cada minuto, para que «Actualizado hace X min» avance solo
 * mientras la pantalla está abierta.
 */
@Composable
private fun horaActualCadaMinuto(): Long {
    var ahora by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            ahora = System.currentTimeMillis()
        }
    }
    return ahora
}

/** Tarjeta principal con degradado, tarjetas de humedad y viento, y el botón Actualizar. */
@Composable
private fun ClimaDatos(clima: ClimaActual, cargando: Boolean, onActualizar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TarjetaPrincipal(clima)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaDato(
                icono = "💧",
                titulo = "Humedad",
                valor = "${clima.humedad} %",
                modifier = Modifier.weight(1f)
            )
            TarjetaDato(
                icono = "🌬",
                titulo = "Viento",
                valor = "${clima.viento} ${clima.unidadViento}",
                modifier = Modifier.weight(1f)
            )
        }
        FilledTonalButton(
            onClick = onActualizar,
            enabled = !cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(if (cargando) "Actualizando…" else "Actualizar")
        }
    }
}

/**
 * Tarjeta grande con un degradado de laguna (primary) a cielo (secondary): ciudad, temperatura,
 * hora de medición y hace cuánto se actualizó. El texto usa `onPrimary`, que contrasta con ambos colores
 * tanto en modo claro como en oscuro.
 */
@Composable
private fun TarjetaPrincipal(clima: ClimaActual) {
    val colores = MaterialTheme.colorScheme
    val colorTexto = colores.onPrimary
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(Brush.linearGradient(listOf(colores.primary, colores.secondary)))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text("La Paz, Bolivia", style = MaterialTheme.typography.titleLarge, color = colorTexto)
        Text(
            text = "Medido a las ${clima.hora.substringAfter('T')}",
            style = MaterialTheme.typography.bodyMedium,
            color = colorTexto.copy(alpha = 0.85f)
        )
        Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 8.dp)) {
            Text(
                text = "${clima.temperatura}",
                style = MaterialTheme.typography.displayLarge,
                color = colorTexto
            )
            Text(
                text = clima.unidadTemperatura,
                style = MaterialTheme.typography.headlineMedium,
                color = colorTexto,
                modifier = Modifier.padding(start = 4.dp, top = 6.dp)
            )
        }
        clima.guardadoEn?.let { guardadoEn ->
            Text(
                text = textoActualizadoHace(guardadoEn, horaActualCadaMinuto()),
                style = MaterialTheme.typography.labelLarge,
                color = colorTexto,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colorTexto.copy(alpha = 0.18f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

/** Tarjeta pequeña con un ícono en círculo, un título y un valor grande. */
@Composable
private fun TarjetaDato(icono: String, titulo: String, valor: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(icono, style = MaterialTheme.typography.titleMedium)
            }
            Text(
                titulo,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(valor, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

private val climaEjemplo = ClimaActual(
    hora = "2026-12-03T08:00",
    temperatura = 9.3,
    humedad = 87,
    viento = 6.6,
    unidadTemperatura = "°C",
    unidadViento = "km/h",
    guardadoEn = System.currentTimeMillis() - 5 * 60_000
)

@Preview(showBackground = true)
@Composable
private fun ClimaContenidoPreview() {
    _2doParcTheme { ClimaContenido(estado = ClimaUiState(clima = climaEjemplo), onActualizar = {}) }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1513)
@Composable
private fun ClimaContenidoOscuroPreview() {
    _2doParcTheme(temaOscuro = true) {
        ClimaContenido(estado = ClimaUiState(clima = climaEjemplo), onActualizar = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ClimaContenidoErrorPreview() {
    _2doParcTheme {
        ClimaContenido(estado = ClimaUiState(error = "No se pudo conectar."), onActualizar = {})
    }
}
