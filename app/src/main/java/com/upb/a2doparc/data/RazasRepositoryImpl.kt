package com.upb.a2doparc.data

import com.upb.a2doparc.data.local.FavoritoRazaDao
import com.upb.a2doparc.data.local.FavoritoRazaEntity
import com.upb.a2doparc.data.local.RazaDao
import com.upb.a2doparc.data.remote.DogApiService
import com.upb.a2doparc.model.Raza
import com.upb.a2doparc.util.Resultado
import com.upb.a2doparc.util.llamarApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * Implementación de [RazasRepository] (cache-first).
 *
 * - Las razas se leen siempre de `razas_cache`; [actualizar] las pide a Dog CEO y las guarda ahí.
 * - Los favoritos viven en otra tabla, `favoritos_razas`. Actualizar la caché **nunca** los borra.
 *
 * @property api fuente de datos remota (Dog CEO).
 * @property razaDao fuente local de las razas.
 * @property favoritoDao fuente local de los favoritos.
 */
class RazasRepositoryImpl(
    private val api: DogApiService,
    private val razaDao: RazaDao,
    private val favoritoDao: FavoritoRazaDao
) : RazasRepository {

    override fun observarRazas(): Flow<List<Raza>> =
        razaDao.observarTodas().map { entidades -> entidades.map { it.aModelo() } }

    override fun observarFavoritos(): Flow<Set<String>> =
        favoritoDao.observarNombres().map { nombres -> nombres.toSet() }

    override suspend fun actualizar(): Resultado<Int> =
        when (val resultado = llamarApi { api.obtenerRazas() }) {
            is Resultado.Exito -> {
                val entidades = resultado.datos.aEntidades()
                razaDao.insertarTodas(entidades)
                Resultado.Exito(entidades.size)
            }
            is Resultado.Error -> resultado
        }

    override suspend fun alternarFavorito(raza: Raza) {
        // first(): toma la lista actual de favoritos una sola vez (no se queda escuchando).
        val favoritosActuales = favoritoDao.observarNombres().first()
        if (raza.nombre in favoritosActuales) {
            favoritoDao.eliminar(raza.nombre)
        } else {
            favoritoDao.insertar(FavoritoRazaEntity(nombre = raza.nombre, agregadoEn = System.currentTimeMillis()))
        }
    }
}
