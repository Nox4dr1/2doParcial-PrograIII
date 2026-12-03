package com.upb.a2doparc.ui.clima

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.upb.a2doparc.data.ClimaRepository
import com.upb.a2doparc.data.ClimaRepositoryImpl
import com.upb.a2doparc.data.local.AppDatabase
import com.upb.a2doparc.data.remote.RetrofitClient
import com.upb.a2doparc.model.ClimaActual
import com.upb.a2doparc.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla Clima. Prepara el [ClimaUiState] y sobrevive a los giros de pantalla.
 *
 * Recibe el repositorio **por el constructor** (inversión de dependencias, la "D" de SOLID): solo conoce la
 * interfaz [ClimaRepository], no sabe nada de Retrofit ni de Room. Así, en una prueba se le puede pasar un
 * repositorio falso. La versión real se arma en [Factory].
 *
 * @param repositorio de dónde salen los datos del clima.
 * @param reloj devuelve la hora actual en milisegundos; se puede reemplazar en pruebas.
 */
class ClimaViewModel(
    private val repositorio: ClimaRepository,
    private val reloj: () -> Long = System::currentTimeMillis
) : ViewModel() {

    /** `true` mientras se espera la respuesta de la API. */
    private val cargando = MutableStateFlow(false)

    /** Mensaje de la última falla, o `null`. */
    private val error = MutableStateFlow<String?>(null)

    /**
     * Estado de la pantalla. Junta (`combine`) el clima guardado en Room con `cargando` y `error`:
     * si cualquiera de los tres cambia, se arma un [ClimaUiState] nuevo y la pantalla se redibuja.
     */
    val uiState: StateFlow<ClimaUiState> =
        combine(repositorio.observarClima(), cargando, error) { clima, estaCargando, mensajeError ->
            ClimaUiState(clima = clima, cargando = estaCargando, error = mensajeError)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ClimaUiState(cargando = true)
        )

    init {
        // Al abrir: Room muestra enseguida lo guardado y, si no hay nada o está viejo, se pide uno nuevo.
        viewModelScope.launch {
            if (estaViejo(repositorio.observarClima().first())) actualizar()
        }
    }

    /** Pide el clima a la API y lo guarda en Room (Actualizar, Reintentar y deslizar hacia abajo). */
    fun actualizar() {
        if (cargando.value) return // evita dos pedidos a la vez
        viewModelScope.launch {
            cargando.value = true
            error.value = null
            val resultado = repositorio.actualizar()
            if (resultado is Resultado.Error) error.value = resultado.mensaje
            cargando.value = false
        }
    }

    /** `true` si no hay clima guardado o si se guardó hace más de [VIGENCIA_MS]. */
    private fun estaViejo(clima: ClimaActual?): Boolean {
        val guardadoEn = clima?.guardadoEn ?: return true
        return reloj() - guardadoEn > VIGENCIA_MS
    }

    companion object {
        /** Cuánto tiempo se considera "fresco" un clima guardado: 15 minutos. */
        const val VIGENCIA_MS = 15 * 60 * 1000L

        /**
         * Fábrica que sabe crear el [ClimaViewModel] real: toma el `Application` que entrega Android,
         * abre Room y le pasa el [ClimaRepositoryImpl] por el constructor.
         *
         * Uso en la pantalla: `viewModel(factory = ClimaViewModel.Factory)`.
         */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY])
                ClimaViewModel(
                    repositorio = ClimaRepositoryImpl(
                        api = RetrofitClient.openMeteoApi,
                        dao = AppDatabase.obtener(application).climaDao()
                    )
                )
            }
        }
    }
}
