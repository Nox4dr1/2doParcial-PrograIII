package com.upb.a2doparc.ui.mascotas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.upb.a2doparc.data.DatosGatoRepository
import com.upb.a2doparc.data.DatosGatoRepositoryImpl
import com.upb.a2doparc.data.RazasRepository
import com.upb.a2doparc.data.RazasRepositoryImpl
import com.upb.a2doparc.data.local.AppDatabase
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
 * ViewModel de la pantalla Mascotas. Usa **dos** repositorios: razas de perros (con favoritos) y datos de gatos.
 *
 * Los recibe **por el constructor** como interfaces (inversión de dependencias): en una prueba se le pueden
 * pasar repositorios falsos. La versión real se arma en [Factory].
 *
 * @param razasRepositorio razas y favoritos (API Dog CEO + tablas `razas_cache` y `favoritos_razas`).
 * @param datosRepositorio datos de gatos (API Cat Facts + tabla `datos_gato_cache`).
 */
class MascotasViewModel(
    private val razasRepositorio: RazasRepository,
    private val datosRepositorio: DatosGatoRepository
) : ViewModel() {

    private val cargando = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)

    /**
     * Estado de la pantalla: combina razas + favoritos + datos (los tres desde Room) con cargando y error.
     * Cuando Room cambia (por ejemplo, al tocar un ❤), el estado se recalcula solo.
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
        // Al abrir: si Room ya tiene razas y datos, NO se llama a las APIs (las razas casi nunca cambian;
        // para traer datos nuevos está el gesto de deslizar hacia abajo).
        viewModelScope.launch {
            val faltanRazas = razasRepositorio.observarRazas().first().isEmpty()
            val faltanDatos = datosRepositorio.observarDatos().first().isEmpty()
            if (faltanRazas || faltanDatos) actualizar()
        }
    }

    /** Pide razas y datos de gatos a sus APIs y los guarda en Room. Si alguna falla, muestra su mensaje. */
    fun actualizar() {
        if (cargando.value) return // evita dos pedidos a la vez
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

    /** Pone o quita el ❤ de una raza (se guarda en la tabla `favoritos_razas`). */
    fun alternarFavorito(raza: Raza) {
        viewModelScope.launch { razasRepositorio.alternarFavorito(raza) }
    }

    companion object {
        /**
         * Fábrica que sabe crear el [MascotasViewModel] real: abre Room con el `Application` que entrega
         * Android y le pasa los dos repositorios por el constructor.
         *
         * Uso en la pantalla: `viewModel(factory = MascotasViewModel.Factory)`.
         */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val baseDeDatos = AppDatabase.obtener(checkNotNull(this[APPLICATION_KEY]))
                MascotasViewModel(
                    razasRepositorio = RazasRepositoryImpl(
                        api = RetrofitClient.dogApi,
                        razaDao = baseDeDatos.razaDao(),
                        favoritoDao = baseDeDatos.favoritoRazaDao()
                    ),
                    datosRepositorio = DatosGatoRepositoryImpl(
                        api = RetrofitClient.catApi,
                        dao = baseDeDatos.datoGatoDao()
                    )
                )
            }
        }
    }
}
