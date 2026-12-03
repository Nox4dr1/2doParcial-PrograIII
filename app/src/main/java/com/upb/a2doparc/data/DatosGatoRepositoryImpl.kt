package com.upb.a2doparc.data

import com.upb.a2doparc.data.local.DatoGatoDao
import com.upb.a2doparc.data.remote.CatFactsApiService
import com.upb.a2doparc.model.DatoGato
import com.upb.a2doparc.util.Resultado
import com.upb.a2doparc.util.llamarApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementación de [DatosGatoRepository] (cache-first): lee siempre de `datos_gato_cache`;
 * [actualizar] pide 10 datos a Cat Facts y los guarda ahí.
 *
 * @property api fuente de datos remota (Cat Facts).
 * @property dao fuente de datos local (tabla `datos_gato_cache`).
 */
class DatosGatoRepositoryImpl(
    private val api: CatFactsApiService,
    private val dao: DatoGatoDao
) : DatosGatoRepository {

    override fun observarDatos(): Flow<List<DatoGato>> =
        dao.observarTodos().map { entidades -> entidades.map { it.aModelo() } }

    override suspend fun actualizar(): Resultado<Int> =
        when (val resultado = llamarApi { api.obtenerDatos(limite = 10) }) {
            is Resultado.Exito -> {
                val entidades = resultado.datos.data.map { it.aEntidad() }
                dao.insertarTodos(entidades)
                Resultado.Exito(entidades.size)
            }
            is Resultado.Error -> resultado
        }
}
