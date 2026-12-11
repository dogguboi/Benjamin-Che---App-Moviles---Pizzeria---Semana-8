package com.pizzeria.app.ui.confirmacion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pizzeria.app.navegacion.Navegacion
import com.pizzeria.app.ui.theme.PizzeriaTheme

/**
 * ACTIVITY que se abre desde un enlace externo gracias al INTENT FILTER del manifest:
 * pizzeria://pedido/P-001  ->  muestra la confirmación del pedido P-001.
 */
class ConfirmacionPedidoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Datos que trae el Intent: el enlace completo y el id del pedido (último segmento de la ruta).
        val enlace = intent?.data
        val idPedido = enlace?.takeIf { it.host == Navegacion.HOST_PEDIDO }?.lastPathSegment
        val contexto = this

        setContent {
            PizzeriaTheme {
                ConfirmacionScreen(
                    idPedido = idPedido,
                    enlace = enlace?.toString(),
                    onAtras = { finish() },
                    onVerPedidos = { Navegacion.abrirPedidos(contexto, resaltarPedido = idPedido) },
                    onIrAlInicio = {
                        Navegacion.abrirInicio(contexto)
                        finish()
                    },
                    onCompartir = { pedido ->
                        Navegacion.compartirTexto(
                            contexto,
                            asunto = "Confirmación del pedido ${pedido.id}",
                            texto = pedido.textoParaCompartir()
                        )
                    }
                )
            }
        }
    }
}
