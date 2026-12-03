package com.upb.a2doparc.ui.clima

import com.upb.a2doparc.model.ClimaActual

/**
 * Todo lo que la pantalla Clima necesita saber para dibujarse.
 *
 * @property clima el clima a mostrar; `null` si todavía no hay datos.
 * @property cargando `true` mientras se piden datos a la API.
 * @property error mensaje en español si la última actualización falló; `null` si no hubo error.
 */
data class ClimaUiState(
    val clima: ClimaActual? = null,
    val cargando: Boolean = false,
    val error: String? = null
)
