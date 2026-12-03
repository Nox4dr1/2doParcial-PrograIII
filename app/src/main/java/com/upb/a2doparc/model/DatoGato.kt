package com.upb.a2doparc.model

/**
 * Un dato curioso sobre gatos.
 *
 * @property texto el dato, en inglés, tal como lo entrega la API.
 * @property longitud cantidad de caracteres del texto.
 */
data class DatoGato(
    val texto: String,
    val longitud: Int
)
