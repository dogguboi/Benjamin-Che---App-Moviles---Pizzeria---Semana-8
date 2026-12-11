package com.pizzeria.app.ui.pedidos

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pizzeria.app.navegacion.Navegacion
import com.pizzeria.app.ui.theme.PizzeriaTheme

/** ACTIVITY del formulario de pedido. Al confirmar, abre el listado con un intent explícito. */
class PedidoFormActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaTheme {
                PedidoFormScreen(
                    onAtras = { finish() },
                    onPedidoConfirmado = { pedido ->
                        Toast.makeText(this@PedidoFormActivity, "Pedido ${pedido.id} confirmado", Toast.LENGTH_SHORT).show()
                        Navegacion.abrirPedidos(this@PedidoFormActivity, resaltarPedido = pedido.id)
                        finish()
                    }
                )
            }
        }
    }
}
