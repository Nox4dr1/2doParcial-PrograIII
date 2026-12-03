package com.upb.a2doparc.data

import com.upb.a2doparc.data.local.DatoGatoDao
import com.upb.a2doparc.data.remote.CatFactsApiService
import com.upb.a2doparc.data.traduccion.Traductor
import com.upb.a2doparc.model.DatoGato
import com.upb.a2doparc.util.Resultado
import com.upb.a2doparc.util.llamarApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementación de [DatosGatoRepository] (cache-first): lee siempre de `datos_gato_cache`;
 * [actualizar] pide 10 datos a Cat Facts y los guarda ahí; [traducirPendientes] los pasa al español.
 *
 * @property api fuente de datos remota (Cat Facts).
 * @property dao fuente de datos local (tabla `datos_gato_cache`).
 * @property traductor traduce del inglés al español.
 */
class DatosGatoRepositoryImpl(
    private val api: CatFactsApiService,
    private val dao: DatoGatoDao,
    private val traductor: Traductor
) : DatosGatoRepository {

    override fun observarDatos(): Flow<List<DatoGato>> =
        dao.observarTodos().map { entidades -> entidades.map { it.aModelo() } }

    override suspend fun actualizar(): Resultado<Int> =
        when (val resultado = llamarApi { api.obtenerDatos(limite = 10) }) {
            is Resultado.Exito -> {
                // REPLACE reescribe la fila entera: se copia la traducción que ya había para ese dato.
                val traducciones = dao.obtenerTodos().associate { it.texto to it.textoEs }
                val entidades = resultado.datos.data.map { dto ->
                    dto.aEntidad().let { it.copy(textoEs = traducciones[it.texto]) }
                }
                dao.insertarTodos(entidades)
                Resultado.Exito(entidades.size)
            }
            is Resultado.Error -> resultado
        }

    override suspend fun traducirPendientes(): Int {
        var traducidos = 0
        for (dato in dao.obtenerSinTraducir()) {
            val textoEs = traductor.traducir(dato.texto) ?: return traducidos // sin traductor: se intenta luego
            dao.guardarTraduccion(dato.texto, textoEs)
            traducidos++
        }
        return traducidos
    }
}
