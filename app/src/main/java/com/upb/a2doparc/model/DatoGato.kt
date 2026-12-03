package com.upb.a2doparc.model

/**
 * Un dato curioso sobre gatos.
 *
 * @property texto el dato, en inglés, tal como lo entrega la API.
 * @property longitud cantidad de caracteres del texto.
 * @property textoEs el dato traducido al español, o `null` si todavía no se tradujo.
 */
data class DatoGato(
    val texto: String,
    val longitud: Int,
    val textoEs: String? = null
)
