package com.upb.a2doparc.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TiempoTranscurridoTest {

    private val minuto = 60_000L
    private val ahora = 1_000_000_000L

    @Test
    fun menosDeUnMinuto_diceRecien() {
        assertEquals("Actualizado recién", textoActualizadoHace(ahora - 30_000, ahora))
    }

    @Test
    fun minutos() {
        assertEquals("Actualizado hace 5 min", textoActualizadoHace(ahora - 5 * minuto, ahora))
    }

    @Test
    fun horas() {
        assertEquals("Actualizado hace 2 h", textoActualizadoHace(ahora - 125 * minuto, ahora))
    }

    @Test
    fun dias() {
        assertEquals("Actualizado hace 3 d", textoActualizadoHace(ahora - 3 * 24 * 60 * minuto, ahora))
    }

    @Test
    fun relojAtrasado_noDaNegativos() {
        assertEquals("Actualizado recién", textoActualizadoHace(ahora + 5 * minuto, ahora))
    }
}
