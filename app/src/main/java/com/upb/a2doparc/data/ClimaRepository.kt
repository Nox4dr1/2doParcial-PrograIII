package com.upb.a2doparc.data

import com.upb.a2doparc.model.ClimaActual
import com.upb.a2doparc.util.Resultado
import kotlinx.coroutines.flow.Flow

/**
 * Contrato del repositorio del clima: qué se le puede pedir, sin decir cómo lo hace.
 * El ViewModel depende de esta interfaz, no de la implementación.
 */
interface ClimaRepository {

    /**
     * Entrega el último clima conocido y avisa cada vez que cambia. Es `null` si todavía no hay datos.
     */
    fun observarClima(): Flow<ClimaActual?>

    /**
     * Pide el clima a la API.
     *
     * @return [Resultado.Exito] si se obtuvo, o [Resultado.Error] con un mensaje en español.
     */
    suspend fun actualizar(): Resultado<Unit>
}
