package com.upb.a2doparc.ui.mascotas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upb.a2doparc.data.DatosGatoRepository
import com.upb.a2doparc.data.DatosGatoRepositoryImpl
import com.upb.a2doparc.data.RazasRepository
import com.upb.a2doparc.data.RazasRepositoryImpl
import com.upb.a2doparc.data.remote.RetrofitClient
import com.upb.a2doparc.model.Raza
import com.upb.a2doparc.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla Mascotas. Usa **dos** repositorios: razas de perros y datos de gatos.
 *
 * @property razasRepositorio razas y favoritos.
 * @property datosRepositorio datos curiosos de gatos.
 */
class MascotasViewModel(
    private val razasRepositorio: RazasRepository = RazasRepositoryImpl(RetrofitClient.dogApi),
    private val datosRepositorio: DatosGatoRepository = DatosGatoRepositoryImpl(RetrofitClient.catApi)
) : ViewModel() {

    private val cargando = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)

    /**
     * Estado de la pantalla: junta razas + favoritos + datos + cargando + error en un solo [MascotasUiState].
     */
    val uiState: StateFlow<MascotasUiState> =
        combine(
            razasRepositorio.observarRazas(),
            razasRepositorio.observarFavoritos(),
            datosRepositorio.observarDatos(),
            cargando,
            error
        ) { razas, favoritos, datos, estaCargando, mensajeError ->
            MascotasUiState(
                razas = razas,
                favoritos = favoritos,
                datos = datos,
                cargando = estaCargando,
                error = mensajeError
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MascotasUiState(cargando = true)
        )

    init {
        // Al abrir: solo se llama a las APIs si falta alguna de las dos listas.
        viewModelScope.launch {
            val faltanRazas = razasRepositorio.observarRazas().first().isEmpty()
            val faltanDatos = datosRepositorio.observarDatos().first().isEmpty()
            if (faltanRazas || faltanDatos) actualizar()
        }
    }

    /** Pide razas y datos de gatos a sus APIs. Si alguna falla, muestra su mensaje. */
    fun actualizar() {
        viewModelScope.launch {
            cargando.value = true
            error.value = null
            val resultadoRazas = razasRepositorio.actualizar()
            val resultadoDatos = datosRepositorio.actualizar()
            error.value = listOf(resultadoRazas, resultadoDatos)
                .filterIsInstance<Resultado.Error>()
                .firstOrNull()
                ?.mensaje
            cargando.value = false
        }
    }

    /** Pone o quita el ❤ de una raza. */
    fun alternarFavorito(raza: Raza) {
        viewModelScope.launch { razasRepositorio.alternarFavorito(raza) }
    }
}
