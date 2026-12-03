package com.upb.a2doparc.data

import com.upb.a2doparc.data.remote.DogApiService
import com.upb.a2doparc.model.Raza
import com.upb.a2doparc.util.Resultado
import com.upb.a2doparc.util.llamarApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Implementación de [RazasRepository] (Checkpoint 2: solo API).
 *
 * Las razas y los favoritos se guardan **en memoria**. En el Checkpoint 3 pasan a Room.
 *
 * @property api fuente de datos remota (Dog CEO).
 */
class RazasRepositoryImpl(
    private val api: DogApiService
) : RazasRepository {

    private val razasEnMemoria = MutableStateFlow<List<Raza>>(emptyList())
    private val favoritosEnMemoria = MutableStateFlow<Set<String>>(emptySet())

    override fun observarRazas(): Flow<List<Raza>> = razasEnMemoria.asStateFlow()

    override fun observarFavoritos(): Flow<Set<String>> = favoritosEnMemoria.asStateFlow()

    override suspend fun actualizar(): Resultado<Int> =
        when (val resultado = llamarApi { api.obtenerRazas() }) {
            is Resultado.Exito -> {
                val razas = resultado.datos.aModelos()
                razasEnMemoria.value = razas
                Resultado.Exito(razas.size)
            }
            is Resultado.Error -> resultado
        }

    override suspend fun alternarFavorito(raza: Raza) {
        favoritosEnMemoria.update { favoritos ->
            if (raza.nombre in favoritos) favoritos - raza.nombre else favoritos + raza.nombre
        }
    }
}
