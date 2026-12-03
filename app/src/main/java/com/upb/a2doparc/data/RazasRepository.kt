package com.upb.a2doparc.data

import com.upb.a2doparc.model.Raza
import com.upb.a2doparc.util.Resultado
import kotlinx.coroutines.flow.Flow

/**
 * Contrato del repositorio de razas de perros y de las razas favoritas.
 */
interface RazasRepository {

    /** Entrega la lista de razas (orden alfabético) y avisa cada vez que cambia. */
    fun observarRazas(): Flow<List<Raza>>

    /** Entrega los nombres de las razas marcadas como favoritas y avisa cada vez que cambian. */
    fun observarFavoritos(): Flow<Set<String>>

    /**
     * Pide las razas a la API.
     *
     * @return [Resultado.Exito] con la cantidad de razas recibidas, o [Resultado.Error] con un mensaje.
     */
    suspend fun actualizar(): Resultado<Int>

    /**
     * Traduce al español los nombres de razas y subrazas que todavía no tienen traducción y la guarda.
     * Si el traductor no está disponible (sin modelo y sin internet), se detiene sin error.
     *
     * @return cuántas razas se tradujeron.
     */
    suspend fun traducirPendientes(): Int

    /** Si la raza es favorita, la quita; si no lo es, la agrega. */
    suspend fun alternarFavorito(raza: Raza)
}
