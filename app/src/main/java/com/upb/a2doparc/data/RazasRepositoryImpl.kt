package com.upb.a2doparc.data

import com.upb.a2doparc.data.local.FavoritoRazaDao
import com.upb.a2doparc.data.local.FavoritoRazaEntity
import com.upb.a2doparc.data.local.RazaDao
import com.upb.a2doparc.data.remote.DogApiService
import com.upb.a2doparc.data.traduccion.DiccionarioRazas
import com.upb.a2doparc.data.traduccion.Traductor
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
 * - [traducirPendientes] pone los nombres en español: primero busca en [DiccionarioRazas] y,
 *   si la palabra no está, usa el [Traductor].
 *
 * @property api fuente de datos remota (Dog CEO).
 * @property razaDao fuente local de las razas.
 * @property favoritoDao fuente local de los favoritos.
 * @property traductor traduce del inglés al español.
 */
class RazasRepositoryImpl(
    private val api: DogApiService,
    private val razaDao: RazaDao,
    private val favoritoDao: FavoritoRazaDao,
    private val traductor: Traductor
) : RazasRepository {

    override fun observarRazas(): Flow<List<Raza>> =
        razaDao.observarTodas().map { entidades -> entidades.map { it.aModelo() } }

    override fun observarFavoritos(): Flow<Set<String>> =
        favoritoDao.observarNombres().map { nombres -> nombres.toSet() }

    override suspend fun actualizar(): Resultado<Int> =
        when (val resultado = llamarApi { api.obtenerRazas() }) {
            is Resultado.Exito -> {
                // REPLACE reescribe la fila entera: se copian las traducciones que ya había
                // para no tener que traducir todo de nuevo (solo si las subrazas no cambiaron).
                val guardadas = razaDao.obtenerTodas().associateBy { it.nombre }
                val entidades = resultado.datos.aEntidades().map { nueva ->
                    val vieja = guardadas[nueva.nombre]
                    if (vieja != null && vieja.subrazas == nueva.subrazas) {
                        nueva.copy(nombreEs = vieja.nombreEs, subrazasEs = vieja.subrazasEs)
                    } else {
                        nueva
                    }
                }
                razaDao.insertarTodas(entidades)
                Resultado.Exito(entidades.size)
            }
            is Resultado.Error -> resultado
        }

    override suspend fun traducirPendientes(): Int {
        // Muchas subrazas se repiten ("english", "indian"…): se traducen una sola vez.
        val yaTraducidas = mutableMapOf<String, String>()

        suspend fun traducirPalabra(palabra: String): String? =
            yaTraducidas[palabra]
                ?: (DiccionarioRazas.buscar(palabra) ?: traductor.traducir(palabra)?.lowercase())
                    ?.also { yaTraducidas[palabra] = it }

        var traducidas = 0
        for (raza in razaDao.obtenerSinTraducir()) {
            val nombreEs = traducirPalabra(raza.nombre) ?: return traducidas // sin traductor: se intenta luego
            val subrazas = separarLista(raza.subrazas)
            val subrazasEs = if (subrazas.isEmpty()) {
                null
            } else {
                unirLista(subrazas.map { traducirPalabra(it) ?: return traducidas })
            }
            razaDao.guardarTraduccion(raza.nombre, nombreEs, subrazasEs)
            traducidas++
        }
        return traducidas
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
