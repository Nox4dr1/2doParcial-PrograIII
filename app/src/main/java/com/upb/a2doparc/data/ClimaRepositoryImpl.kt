package com.upb.a2doparc.data

import com.upb.a2doparc.data.local.ClimaDao
import com.upb.a2doparc.data.remote.OpenMeteoApiService
import com.upb.a2doparc.model.ClimaActual
import com.upb.a2doparc.util.Resultado
import com.upb.a2doparc.util.llamarApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementación de [ClimaRepository] con estrategia **cache-first (offline-first)**:
 * - La pantalla **siempre lee de Room** ([observarClima]).
 * - [actualizar] pide el clima a la API y lo **guarda en Room**; Room avisa sola y la pantalla se redibuja.
 * - Si la API falla, no se toca Room: el último clima guardado se sigue viendo.
 *
 * @property api fuente de datos remota (Open-Meteo).
 * @property dao fuente de datos local (tabla `clima_cache`).
 */
class ClimaRepositoryImpl(
    private val api: OpenMeteoApiService,
    private val dao: ClimaDao
) : ClimaRepository {

    override fun observarClima(): Flow<ClimaActual?> =
        dao.observar().map { entidad -> entidad?.aModelo() }

    override suspend fun actualizar(): Resultado<Unit> =
        when (val resultado = llamarApi { api.obtenerClima() }) {
            is Resultado.Exito -> {
                dao.guardar(resultado.datos.aEntidad())
                Resultado.Exito(Unit)
            }
            is Resultado.Error -> resultado
        }
}
