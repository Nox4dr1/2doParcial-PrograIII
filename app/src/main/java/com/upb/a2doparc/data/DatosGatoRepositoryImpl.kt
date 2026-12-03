package com.upb.a2doparc.data

import com.upb.a2doparc.data.remote.CatFactsApiService
import com.upb.a2doparc.model.DatoGato
import com.upb.a2doparc.util.Resultado
import com.upb.a2doparc.util.llamarApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Implementación de [DatosGatoRepository] (Checkpoint 2: solo API).
 *
 * Los datos se guardan **en memoria**. En el Checkpoint 3 pasan a Room.
 *
 * @property api fuente de datos remota (Cat Facts).
 */
class DatosGatoRepositoryImpl(
    private val api: CatFactsApiService
) : DatosGatoRepository {

    private val datosEnMemoria = MutableStateFlow<List<DatoGato>>(emptyList())

    override fun observarDatos(): Flow<List<DatoGato>> = datosEnMemoria.asStateFlow()

    override suspend fun actualizar(): Resultado<Int> =
        when (val resultado = llamarApi { api.obtenerDatos(limite = 10) }) {
            is Resultado.Exito -> {
                val datos = resultado.datos.data.map { it.aModelo() }
                datosEnMemoria.value = datos
                Resultado.Exito(datos.size)
            }
            is Resultado.Error -> resultado
        }
}
