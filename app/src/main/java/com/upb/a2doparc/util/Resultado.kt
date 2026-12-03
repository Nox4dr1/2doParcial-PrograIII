package com.upb.a2doparc.util

/**
 * Resultado de una operación que puede salir bien o mal (por ejemplo, pedir datos a una API).
 *
 * Es una clase `sealed` (sellada): solo puede ser [Exito] o [Error]. Por eso, cuando se usa en un
 * `when`, Kotlin obliga a manejar los dos casos y no se olvida ninguno.
 *
 * @param T tipo de los datos que se obtienen cuando todo sale bien.
 */
sealed class Resultado<out T> {

    /**
     * La operación salió bien.
     *
     * @property datos los datos obtenidos.
     */
    data class Exito<out T>(val datos: T) : Resultado<T>()

    /**
     * La operación falló.
     *
     * Usa `Nothing` como tipo porque un error no trae datos; así un `Error` sirve para cualquier `Resultado<T>`.
     *
     * @property mensaje explicación del problema, en español, lista para mostrarse en la pantalla.
     */
    data class Error(val mensaje: String) : Resultado<Nothing>()
}
