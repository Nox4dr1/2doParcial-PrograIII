package com.upb.a2doparc.data

import com.upb.a2doparc.data.remote.OpenMeteoApiService
import com.upb.a2doparc.model.ClimaActual
import com.upb.a2doparc.util.Resultado
import com.upb.a2doparc.util.llamarApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Implementación de [ClimaRepository] (Checkpoint 2: solo API).
 *
 * El último clima se guarda **en memoria** en un [MutableStateFlow]. En el Checkpoint 3 esa memoria se
 * reemplaza por Room, sin cambiar la interfaz.
 *
 * @property api fuente de datos remota (Open-Meteo).
 */
class ClimaRepositoryImpl(
    private val api: OpenMeteoApiService
) : ClimaRepository {

    /** Último clima recibido; empieza vacío (`null`). */
    private val climaEnMemoria = MutableStateFlow<ClimaActual?>(null)

    override fun observarClima(): Flow<ClimaActual?> = climaEnMemoria.asStateFlow()

    override suspend fun actualizar(): Resultado<Unit> =
        when (val resultado = llamarApi { api.obtenerClima() }) {
            is Resultado.Exito -> {
                climaEnMemoria.value = resultado.datos.aModelo()
                Resultado.Exito(Unit)
            }
            is Resultado.Error -> resultado
        }
}
