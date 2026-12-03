package com.upb.a2doparc.data

import com.upb.a2doparc.model.DatoGato
import com.upb.a2doparc.util.Resultado
import kotlinx.coroutines.flow.Flow

/**
 * Contrato del repositorio de datos curiosos sobre gatos.
 */
interface DatosGatoRepository {

    /** Entrega la lista de datos y avisa cada vez que cambia. */
    fun observarDatos(): Flow<List<DatoGato>>

    /**
     * Pide 10 datos a la API.
     *
     * @return [Resultado.Exito] con la cantidad de datos recibidos, o [Resultado.Error] con un mensaje.
     */
    suspend fun actualizar(): Resultado<Int>

    /**
     * Traduce al español los datos que todavía no tienen traducción y la guarda.
     * Si el traductor no está disponible (sin modelo y sin internet), se detiene sin error.
     *
     * @return cuántos datos se tradujeron.
     */
    suspend fun traducirPendientes(): Int
}
