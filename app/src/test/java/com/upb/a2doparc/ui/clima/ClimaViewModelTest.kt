package com.upb.a2doparc.ui.clima

import com.upb.a2doparc.data.ClimaRepository
import com.upb.a2doparc.model.ClimaActual
import com.upb.a2doparc.util.Resultado
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Pruebas del [ClimaViewModel] con un repositorio FALSO: sin internet ni Room.
 * Esto es posible porque el ViewModel recibe la interfaz [ClimaRepository] por el constructor.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ClimaViewModelTest {

    /** Repositorio de mentira: devuelve lo que le digamos y cuenta cuántas veces se llamó a la "API". */
    private class RepositorioFalso(climaInicial: ClimaActual?) : ClimaRepository {
        val clima = MutableStateFlow(climaInicial)
        var llamadasApi = 0
        var respuesta: Resultado<Unit> = Resultado.Exito(Unit)

        override fun observarClima(): Flow<ClimaActual?> = clima
        override suspend fun actualizar(): Resultado<Unit> {
            llamadasApi++
            return respuesta
        }
    }

    private val ahora = 10_000_000_000L

    private fun climaGuardadoHace(ms: Long) = ClimaActual(
        hora = "2026-12-03T08:00",
        temperatura = 9.3,
        humedad = 87,
        viento = 6.6,
        unidadTemperatura = "°C",
        unidadViento = "km/h",
        guardadoEn = ahora - ms
    )

    @Before
    fun prepararMain() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun restaurarMain() {
        Dispatchers.resetMain()
    }

    @Test
    fun sinClimaGuardado_llamaALaApi() = runTest {
        val repo = RepositorioFalso(climaInicial = null)
        ClimaViewModel(repo, reloj = { ahora })
        assertEquals(1, repo.llamadasApi)
    }

    @Test
    fun climaReciente_noLlamaALaApi() = runTest {
        val repo = RepositorioFalso(climaGuardadoHace(5 * 60_000L))
        ClimaViewModel(repo, reloj = { ahora })
        assertEquals(0, repo.llamadasApi)
    }

    @Test
    fun climaViejo_llamaALaApi() = runTest {
        val repo = RepositorioFalso(climaGuardadoHace(ClimaViewModel.VIGENCIA_MS + 1))
        ClimaViewModel(repo, reloj = { ahora })
        assertEquals(1, repo.llamadasApi)
    }

    @Test
    fun errorDeLaApi_seMuestraEnElEstado() = runTest {
        val repo = RepositorioFalso(climaGuardadoHace(0)).apply { respuesta = Resultado.Error("Sin internet") }
        val viewModel = ClimaViewModel(repo, reloj = { ahora })
        val recolector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.actualizar()

        assertEquals("Sin internet", viewModel.uiState.value.error)
        recolector.cancel()
    }
}
