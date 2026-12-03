package com.upb.a2doparc.ui.mascotas

import com.upb.a2doparc.model.DatoGato
import com.upb.a2doparc.model.Raza

/**
 * Todo lo que la pantalla Mascotas (pestañas Perros y Gatos) necesita para dibujarse.
 *
 * @property razas razas de perros en orden alfabético.
 * @property favoritos nombres de las razas marcadas con ❤.
 * @property datos datos curiosos sobre gatos.
 * @property cargando `true` mientras se piden datos a las APIs.
 * @property error mensaje en español si la última actualización falló; `null` si no hubo error.
 * @property traduciendo `true` mientras se traducen razas y datos al español.
 */
data class MascotasUiState(
    val razas: List<Raza> = emptyList(),
    val favoritos: Set<String> = emptySet(),
    val datos: List<DatoGato> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val traduciendo: Boolean = false
)
