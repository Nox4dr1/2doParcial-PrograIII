package com.upb.a2doparc.ui.navegacion

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.upb.a2doparc.R
import com.upb.a2doparc.ui.clima.ClimaScreen
import com.upb.a2doparc.ui.mascotas.MascotasScreen

/**
 * Destinos de la barra inferior.
 *
 * @property ruta texto que identifica la pantalla dentro del NavHost.
 * @property etiqueta texto que se ve bajo el ícono.
 * @property icono ícono vectorial (se pinta con el color del tema).
 */
enum class Destino(val ruta: String, val etiqueta: String, @param:DrawableRes val icono: Int) {
    CLIMA("clima", "Clima", R.drawable.ic_clima),
    MASCOTAS("mascotas", "Mascotas", R.drawable.ic_mascotas)
}

/**
 * Estructura principal de la app: barra superior con el nombre, barra inferior con Clima y Mascotas,
 * y en el centro el [NavHost], que muestra la pantalla de la ruta actual.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavegacionApp() {
    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val destinoActual = entradaActual?.destination

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Explorador Andino",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar {
                Destino.entries.forEach { destino ->
                    NavigationBarItem(
                        selected = destinoActual?.hierarchy?.any { it.route == destino.ruta } == true,
                        onClick = {
                            navController.navigate(destino.ruta) {
                                // Vuelve al inicio sin apilar pantallas repetidas y recuerda el estado de cada una.
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(painterResource(destino.icono), contentDescription = null) },
                        label = { Text(destino.etiqueta) }
                    )
                }
            }
        }
    ) { espacioInterno ->
        NavHost(
            navController = navController,
            startDestination = Destino.CLIMA.ruta,
            modifier = Modifier.padding(espacioInterno)
        ) {
            composable(Destino.CLIMA.ruta) { ClimaScreen() }
            composable(Destino.MASCOTAS.ruta) { MascotasScreen() }
        }
    }
}
