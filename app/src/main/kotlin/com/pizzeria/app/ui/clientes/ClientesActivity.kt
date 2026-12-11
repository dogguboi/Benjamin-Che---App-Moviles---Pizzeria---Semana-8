package com.pizzeria.app.ui.clientes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pizzeria.app.navegacion.Navegacion
import com.pizzeria.app.ui.theme.PizzeriaTheme

/** ACTIVITY de gestión de clientes. Llamar y escribir al cliente usan intents implícitos. */
class ClientesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val contexto = this
        setContent {
            PizzeriaTheme {
                ClientesScreen(
                    onAtras = { finish() },
                    onLlamar = { cliente -> Navegacion.llamar(contexto, cliente.telefono) },
                    onEnviarCorreo = { cliente ->
                        Navegacion.enviarCorreo(
                            contexto,
                            destinatario = cliente.correo,
                            asunto = "Saludos de la pizzería",
                            texto = "Hola ${cliente.nombre}, gracias por preferirnos."
                        )
                    }
                )
            }
        }
    }
}
