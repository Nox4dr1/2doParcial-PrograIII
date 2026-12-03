package com.upb.a2doparc.util

/** Milisegundos que tiene un minuto. */
private const val MS_POR_MINUTO = 60_000L

/**
 * Arma el texto «Actualizado hace X min» a partir del momento en que se guardó un dato.
 *
 * Es una función pura (no lee el reloj): recibe `ahora` como parámetro para poder probarla fácil.
 *
 * @param guardadoEn momento del guardado, en milisegundos desde 1970.
 * @param ahora momento actual, en milisegundos desde 1970.
 * @return por ejemplo `"Actualizado recién"`, `"Actualizado hace 5 min"` o `"Actualizado hace 2 h"`.
 */
fun textoActualizadoHace(guardadoEn: Long, ahora: Long): String {
    val minutos = ((ahora - guardadoEn) / MS_POR_MINUTO).coerceAtLeast(0)
    return when {
        minutos < 1 -> "Actualizado recién"
        minutos < 60 -> "Actualizado hace $minutos min"
        minutos < 60 * 24 -> "Actualizado hace ${minutos / 60} h"
        else -> "Actualizado hace ${minutos / (60 * 24)} d"
    }
}
