package com.upb.a2doparc.data.traduccion

/**
 * Contrato de un traductor de inglés a español. Los repositorios dependen de esta interfaz,
 * no de ML Kit, así en una prueba se puede usar un traductor falso.
 */
interface Traductor {

    /**
     * Traduce un texto del inglés al español.
     *
     * @return el texto traducido, o `null` si no se pudo (por ejemplo, el modelo todavía no se descargó
     * y no hay internet). Con `null` se sigue mostrando el original y se vuelve a intentar más tarde.
     */
    suspend fun traducir(texto: String): String?
}
