package com.upb.a2doparc.ui.mascotas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upb.a2doparc.R
import com.upb.a2doparc.model.DatoGato
import com.upb.a2doparc.model.Raza
import com.upb.a2doparc.ui.comun.IndicadorCargando
import com.upb.a2doparc.ui.comun.MensajeError
import com.upb.a2doparc.ui.comun.MensajeSinDatos
import com.upb.a2doparc.ui.theme._2doParcTheme

/**
 * Pantalla Mascotas. Obtiene el [MascotasViewModel], lee su estado y se lo pasa a [MascotasContenido].
 */
@Composable
fun MascotasScreen(
    modifier: Modifier = Modifier,
    viewModel: MascotasViewModel = viewModel(factory = MascotasViewModel.Factory)
) {
    val estado by viewModel.uiState.collectAsState()
    MascotasContenido(
        estado = estado,
        onActualizar = viewModel::actualizar,
        onAlternarFavorito = viewModel::alternarFavorito,
        modifier = modifier
    )
}

/**
 * Pestañas Perros y Gatos. `pestana` recuerda cuál está elegida (también al girar la pantalla,
 * gracias a `rememberSaveable`). Deslizar hacia abajo sobre una lista la actualiza (pull-to-refresh).
 * Mientras se traduce al español, una barra fina bajo las pestañas lo avisa.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MascotasContenido(
    estado: MascotasUiState,
    onActualizar: () -> Unit,
    onAlternarFavorito: (Raza) -> Unit,
    modifier: Modifier = Modifier
) {
    var pestana by rememberSaveable { mutableIntStateOf(0) }
    val avisos = remember { SnackbarHostState() }
    val hayDatos = estado.razas.isNotEmpty() || estado.datos.isNotEmpty()

    // Con datos ya visibles, un error se avisa abajo (Snackbar) en vez de tapar la lista.
    LaunchedEffect(estado.error, hayDatos) {
        val mensaje = estado.error
        if (mensaje != null && hayDatos) {
            val respuesta = avisos.showSnackbar(mensaje, actionLabel = "Reintentar")
            if (respuesta == SnackbarResult.ActionPerformed) onActualizar()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            PrimaryTabRow(selectedTabIndex = pestana) {
                Tab(selected = pestana == 0, onClick = { pestana = 0 }, text = { Text("🐶 Perros") })
                Tab(selected = pestana == 1, onClick = { pestana = 1 }, text = { Text("🐱 Gatos") })
            }
            if (estado.traduciendo) AvisoTraduciendo()
            val listaVacia = if (pestana == 0) estado.razas.isEmpty() else estado.datos.isEmpty()
            PullToRefreshBox(
                isRefreshing = estado.cargando && !listaVacia,
                onRefresh = onActualizar,
                modifier = Modifier.weight(1f)
            ) {
                when {
                    !listaVacia && pestana == 0 -> ListaRazas(
                        razas = estado.razas,
                        favoritos = estado.favoritos,
                        onAlternarFavorito = onAlternarFavorito
                    )
                    !listaVacia -> ListaDatosGato(datos = estado.datos)
                    estado.cargando -> IndicadorCargando()
                    estado.error != null -> MensajeError(mensaje = estado.error, onReintentar = onActualizar)
                    else -> MensajeSinDatos(onActualizar = onActualizar)
                }
            }
        }
        SnackbarHost(hostState = avisos, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

/** Barra de progreso fina con el texto «Traduciendo al español…». */
@Composable
private fun AvisoTraduciendo() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            "Traduciendo al español…",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
    }
}

/**
 * Lista de razas en orden alfabético (por el nombre que se ve, en español si ya está traducido)
 * con el filtro "Solo favoritas". `soloFavoritas` es un estado propio de la pantalla.
 */
@Composable
private fun ListaRazas(
    razas: List<Raza>,
    favoritos: Set<String>,
    onAlternarFavorito: (Raza) -> Unit
) {
    var soloFavoritas by rememberSaveable { mutableStateOf(false) }
    val ordenadas = remember(razas) { razas.sortedBy { (it.nombreEs ?: it.nombre).lowercase() } }
    val visibles = if (soloFavoritas) ordenadas.filter { it.nombre in favoritos } else ordenadas

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            FilterChip(
                selected = soloFavoritas,
                onClick = { soloFavoritas = !soloFavoritas },
                label = { Text("Solo favoritas (${favoritos.size})") }
            )
        }
        if (visibles.isEmpty()) {
            item { Text("Todavía no marcaste razas favoritas.", style = MaterialTheme.typography.bodyLarge) }
        }
        items(visibles, key = { it.nombre }) { raza ->
            TarjetaRaza(
                raza = raza,
                esFavorita = raza.nombre in favoritos,
                onAlternarFavorito = { onAlternarFavorito(raza) }
            )
        }
    }
}

/**
 * Tarjeta de una raza: inicial en un círculo, nombre en español (grande) con el original en inglés debajo,
 * chips de subrazas en español con sus originales abajo, y el ❤ de favorito.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaRaza(raza: Raza, esFavorita: Boolean, onAlternarFavorito: () -> Unit) {
    val nombreVisible = (raza.nombreEs ?: raza.nombre).replaceFirstChar { it.uppercase() }
    val subrazasVisibles = raza.subrazasEs ?: raza.subrazas

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    nombreVisible.take(1),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = nombreVisible, style = MaterialTheme.typography.titleLarge)
                if (raza.nombreEs != null && raza.nombreEs != raza.nombre) {
                    TextoOriginal(raza.nombre)
                }
                if (raza.tieneSubrazas()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        subrazasVisibles.forEach { subraza ->
                            SuggestionChip(onClick = {}, label = { Text(subraza) })
                        }
                    }
                    if (raza.subrazasEs != null && raza.subrazasEs != raza.subrazas) {
                        TextoOriginal(raza.subrazas.joinToString(" · "))
                    }
                } else {
                    Text(
                        "Sin subrazas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconToggleButton(checked = esFavorita, onCheckedChange = { onAlternarFavorito() }) {
                Icon(
                    painter = painterResource(if (esFavorita) R.drawable.ic_favorito else R.drawable.ic_favorito_borde),
                    contentDescription = if (esFavorita) "Quitar de favoritas" else "Marcar como favorita",
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

/** Texto original en inglés, pequeño y en cursiva, que acompaña a una traducción. */
@Composable
private fun TextoOriginal(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.bodyMedium,
        fontStyle = FontStyle.Italic,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

/**
 * Lista de datos de gatos: en español (grande) y el original en inglés debajo.
 * Si un dato todavía no se tradujo, se ve solo en inglés.
 */
@Composable
private fun ListaDatosGato(datos: List<DatoGato>) {
    val hayTraducciones = datos.any { it.textoEs != null }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (hayTraducciones) {
                    "Traducidos en el teléfono con ML Kit. Debajo, el original en inglés."
                } else {
                    "Datos en inglés, tal como los entrega Cat Facts. Se traducen con la primera conexión."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(datos, key = { it.texto }) { dato ->
            TarjetaDatoGato(dato)
        }
    }
}

/** Tarjeta de un dato de gato: traducción arriba, línea divisoria y original abajo. */
@Composable
private fun TarjetaDatoGato(dato: DatoGato) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = dato.textoEs ?: dato.texto,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            if (dato.textoEs != null) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                TextoOriginal(dato.texto)
            }
        }
    }
}

private val estadoEjemplo = MascotasUiState(
    razas = listOf(
        Raza("affenpinscher", emptyList()),
        Raza(
            nombre = "bulldog",
            subrazas = listOf("boston", "english", "french"),
            nombreEs = "bulldog",
            subrazasEs = listOf("boston", "inglés", "francés")
        ),
        Raza("hound", listOf("afghan", "basset"), nombreEs = "sabueso", subrazasEs = listOf("afgano", "basset"))
    ),
    favoritos = setOf("bulldog"),
    datos = listOf(
        DatoGato(
            texto = "A group of cats is called a “clowder.”",
            longitud = 38,
            textoEs = "Un grupo de gatos se llama «clowder»."
        )
    ),
    traduciendo = true
)

@Preview(showBackground = true)
@Composable
private fun MascotasContenidoPreview() {
    _2doParcTheme {
        MascotasContenido(estado = estadoEjemplo, onActualizar = {}, onAlternarFavorito = {})
    }
}
