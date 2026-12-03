package com.upb.a2doparc.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Respuesta de Dog CEO (`/api/breeds/list/all`).
 *
 * `message` es un **objeto** JSON: cada clave es el nombre de una raza y su valor es la lista de subrazas.
 * Por eso se lee como un `Map`. Ejemplo: `"bulldog": ["boston", "english", "french"]`.
 *
 * @property message mapa de raza → subrazas (la lista puede venir vacía).
 * @property status estado de la respuesta, `"success"` si todo salió bien.
 */
data class RazasResponseDto(
    @SerializedName("message") val message: Map<String, List<String>>,
    @SerializedName("status") val status: String
)
