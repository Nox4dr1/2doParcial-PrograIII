package com.upb.a2doparc.ui.clima

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upb.a2doparc.data.ClimaRepository
import com.upb.a2doparc.data.ClimaRepositoryImpl
import com.upb.a2doparc.data.remote.RetrofitClient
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
 * Solo conoce la interfaz [ClimaRepository]; no sabe nada de Retrofit.
 *
 * @property repositorio de dónde salen los datos del clima. Tiene un valor por defecto para que
 * `viewModel()` pueda crearlo sin una fábrica.
 */
class ClimaViewModel(
    private val repositorio: ClimaRepository = ClimaRepositoryImpl(RetrofitClient.openMeteoApi)
) : ViewModel() {

    /** `true` mientras se espera la respuesta de la API. */
    private val cargando = MutableStateFlow(false)

    /** Mensaje de la última falla, o `null`. */
    private val error = MutableStateFlow<String?>(null)

    /**
     * Estado de la pantalla. Junta (`combine`) el clima del repositorio con `cargando` y `error`:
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
        // Al abrir: solo se llama a la API si todavía no hay un clima guardado.
        viewModelScope.launch {
            if (repositorio.observarClima().first() == null) actualizar()
        }
    }

    /** Pide el clima a la API (botones Actualizar y Reintentar). */
    fun actualizar() {
        viewModelScope.launch {
            cargando.value = true
            error.value = null
            val resultado = repositorio.actualizar()
            if (resultado is Resultado.Error) error.value = resultado.mensaje
            cargando.value = false
        }
    }
}
