package com.pizzeria.app.ui.repartidores

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pizzeria.app.navegacion.Navegacion
import com.pizzeria.app.ui.theme.PizzeriaTheme

/** ACTIVITY de seguimiento de repartidores (también se abre al tocar la notificación del Service). */
class RepartidoresActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val contexto = this
        setContent {
            PizzeriaTheme {
                RepartidoresScreen(
                    onAtras = { finish() },
                    onLlamar = { repartidor -> Navegacion.llamar(contexto, repartidor.telefono) },
                    onVerPedidos = { Navegacion.abrirPedidos(contexto) }
                )
            }
        }
    }
}
