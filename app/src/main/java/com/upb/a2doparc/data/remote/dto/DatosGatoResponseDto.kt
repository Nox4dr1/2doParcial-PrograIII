package com.upb.a2doparc.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Respuesta de Cat Facts (`/facts?limit=10`). Solo se leen los campos que la app necesita.
 *
 * @property currentPage número de página devuelta (en el JSON: `current_page`).
 * @property data lista de datos curiosos de esta página.
 * @property total cantidad total de datos que tiene la API.
 */
data class DatosGatoResponseDto(
    @SerializedName("current_page") val currentPage: Int,
    @SerializedName("data") val data: List<DatoGatoDto>,
    @SerializedName("total") val total: Int
)

/**
 * Un dato curioso sobre gatos (viene en inglés).
 *
 * @property fact el texto del dato.
 * @property length cantidad de caracteres del texto.
 */
data class DatoGatoDto(
    @SerializedName("fact") val fact: String,
    @SerializedName("length") val length: Int
)
