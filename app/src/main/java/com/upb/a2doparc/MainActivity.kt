package com.upb.a2doparc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.upb.a2doparc.ui.navegacion.NavegacionApp
import com.upb.a2doparc.ui.theme._2doParcTheme

/**
 * Única Activity de la app. Aplica el tema y muestra [NavegacionApp] (barra inferior Clima / Mascotas).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            _2doParcTheme {
                NavegacionApp()
            }
        }
    }
}
