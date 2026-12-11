package com.pizzeria.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pizzeria.app.navegacion.Navegacion
import com.pizzeria.app.ui.inicio.InicioScreen
import com.pizzeria.app.ui.inicio.PedirPermisoNotificaciones
import com.pizzeria.app.ui.theme.PizzeriaTheme

/**
 * ACTIVITY principal. Cada botón abre otra Activity mediante un intent EXPLÍCITO (ver Navegacion).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaTheme {
                PedirPermisoNotificaciones()
                InicioScreen(
                    onNuevoPedido = { Navegacion.abrirFormularioPedido(this@MainActivity) },
                    onPedidos = { Navegacion.abrirPedidos(this@MainActivity) },
                    onClientes = { Navegacion.abrirClientes(this@MainActivity) },
                    onRepartidores = { Navegacion.abrirRepartidores(this@MainActivity) },
                    onProbarEnlace = { idPedido -> Navegacion.abrirEnlaceConfirmacion(this@MainActivity, idPedido) }
                )
            }
        }
    }
}
