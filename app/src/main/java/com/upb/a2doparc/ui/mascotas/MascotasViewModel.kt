package com.upb.a2doparc.ui.mascotas

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
 * Es un [AndroidViewModel] porque necesita el `Application` para abrir la base de datos Room.
 */
class MascotasViewModel(application: Application) : AndroidViewModel(application) {

    private val baseDeDatos = AppDatabase.obtener(application)

    /** Razas y favoritos (API Dog CEO + tablas `razas_cache` y `favoritos_razas`). */
    private val razasRepositorio: RazasRepository = RazasRepositoryImpl(
        api = RetrofitClient.dogApi,
        razaDao = baseDeDatos.razaDao(),
        favoritoDao = baseDeDatos.favoritoRazaDao()
    )

    /** Datos de gatos (API Cat Facts + tabla `datos_gato_cache`). */
    private val datosRepositorio: DatosGatoRepository = DatosGatoRepositoryImpl(
        api = RetrofitClient.catApi,
        dao = baseDeDatos.datoGatoDao()
    )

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
        // Al abrir: si Room ya tiene razas y datos, NO se llama a las APIs.
        viewModelScope.launch {
            val faltanRazas = razasRepositorio.observarRazas().first().isEmpty()
            val faltanDatos = datosRepositorio.observarDatos().first().isEmpty()
            if (faltanRazas || faltanDatos) actualizar()
        }
    }

    /** Pide razas y datos de gatos a sus APIs y los guarda en Room. Si alguna falla, muestra su mensaje. */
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

    /** Pone o quita el ❤ de una raza (se guarda en la tabla `favoritos_razas`). */
    fun alternarFavorito(raza: Raza) {
        viewModelScope.launch { razasRepositorio.alternarFavorito(raza) }
    }
}
