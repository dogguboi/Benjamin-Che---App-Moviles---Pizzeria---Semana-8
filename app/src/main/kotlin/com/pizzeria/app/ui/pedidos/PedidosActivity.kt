package com.pizzeria.app.ui.pedidos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pizzeria.app.navegacion.Navegacion
import com.pizzeria.app.ui.theme.PizzeriaTheme

/**
 * ACTIVITY del listado de pedidos.
 * - Intent explícito: botón "Nuevo pedido" hacia el formulario.
 * - Intents implícitos: compartir, enviar por correo, abrir el enlace de confirmación y exportar.
 */
class PedidosActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val pedidoResaltado = intent.getStringExtra(Navegacion.EXTRA_RESALTAR_PEDIDO)
        val contexto = this

        setContent {
            PizzeriaTheme {
                PedidosScreen(
                    pedidoResaltado = pedidoResaltado,
                    onAtras = { finish() },
                    onNuevoPedido = { Navegacion.abrirFormularioPedido(contexto) },
                    onCompartir = { pedido ->
                        val texto = pedido.textoParaCompartir() +
                            "\nVer confirmación: ${Navegacion.uriConfirmacion(pedido.id)}"
                        Navegacion.compartirTexto(contexto, "Pedido ${pedido.id}", texto)
                    },
                    onEnviarCorreo = { pedido ->
                        Navegacion.enviarCorreo(
                            contexto,
                            destinatario = pedido.cliente.correo,
                            asunto = "Tu pedido ${pedido.id} en la pizzería",
                            texto = "Hola ${pedido.cliente.nombre},\n\n${pedido.textoParaCompartir()}"
                        )
                    },
                    onVerConfirmacion = { pedido -> Navegacion.abrirEnlaceConfirmacion(contexto, pedido.id) },
                    onExportar = { exportacion ->
                        Navegacion.compartirTexto(
                            contexto,
                            asunto = "Pedidos exportados (${exportacion.cantidad})",
                            texto = exportacion.csv
                        )
                    }
                )
            }
        }
    }
}
