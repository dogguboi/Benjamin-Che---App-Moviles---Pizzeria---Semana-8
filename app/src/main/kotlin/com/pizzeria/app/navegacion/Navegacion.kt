package com.pizzeria.app.navegacion

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.pizzeria.app.MainActivity
import com.pizzeria.app.ui.clientes.ClientesActivity
import com.pizzeria.app.ui.confirmacion.ConfirmacionPedidoActivity
import com.pizzeria.app.ui.pedidos.PedidoFormActivity
import com.pizzeria.app.ui.pedidos.PedidosActivity
import com.pizzeria.app.ui.repartidores.RepartidoresActivity

/**
 * Todos los Intents de la aplicación en un solo lugar.
 *
 * - EXPLÍCITOS: indican la clase exacta de la Activity de destino (navegación interna).
 * - IMPLÍCITOS: describen una acción (compartir, enviar correo, llamar, abrir un enlace)
 *   y Android elige qué aplicación la realiza.
 */
object Navegacion {

    /** Enlace de confirmación de pedido: pizzeria://pedido/P-001 (lo atiende el Intent Filter del manifest). */
    const val ESQUEMA = "pizzeria"
    const val HOST_PEDIDO = "pedido"

    /** Extra que indica qué pedido resaltar al abrir el listado. */
    const val EXTRA_RESALTAR_PEDIDO = "com.pizzeria.app.extra.RESALTAR_PEDIDO"

    fun uriConfirmacion(idPedido: String): Uri =
        Uri.Builder().scheme(ESQUEMA).authority(HOST_PEDIDO).appendPath(idPedido).build()

    // ------------------------------------------------------------------
    // Intents EXPLÍCITOS
    // ------------------------------------------------------------------

    fun abrirInicio(context: Context) {
        val intent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        context.startActivity(intent)
    }

    fun abrirFormularioPedido(context: Context) {
        context.startActivity(Intent(context, PedidoFormActivity::class.java))
    }

    fun abrirPedidos(context: Context, resaltarPedido: String? = null) {
        val intent = Intent(context, PedidosActivity::class.java)
        if (resaltarPedido != null) intent.putExtra(EXTRA_RESALTAR_PEDIDO, resaltarPedido)
        context.startActivity(intent)
    }

    fun abrirClientes(context: Context) {
        context.startActivity(Intent(context, ClientesActivity::class.java))
    }

    fun abrirRepartidores(context: Context) {
        context.startActivity(Intent(context, RepartidoresActivity::class.java))
    }

    /** Intent explícito hacia la confirmación (lo usan las notificaciones del Service). */
    fun intentConfirmacion(context: Context, idPedido: String): Intent =
        Intent(context, ConfirmacionPedidoActivity::class.java)
            .setAction(Intent.ACTION_VIEW)
            .setData(uriConfirmacion(idPedido))

    // ------------------------------------------------------------------
    // Intents IMPLÍCITOS
    // ------------------------------------------------------------------

    /** Abre el enlace pizzeria://pedido/ID. Android busca qué app lo atiende: nuestro Intent Filter. */
    fun abrirEnlaceConfirmacion(context: Context, idPedido: String) {
        iniciar(
            context,
            Intent(Intent.ACTION_VIEW, uriConfirmacion(idPedido)),
            "No hay una aplicación para abrir el enlace"
        )
    }

    /** Comparte texto con cualquier app que lo acepte (mensajería, correo, notas...). */
    fun compartirTexto(context: Context, asunto: String, texto: String) {
        val envio = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_SUBJECT, asunto)
            .putExtra(Intent.EXTRA_TEXT, texto)
        iniciar(context, Intent.createChooser(envio, "Compartir con..."), "No hay aplicaciones para compartir")
    }

    /** Abre la app de correo con el destinatario, asunto y texto ya escritos. */
    fun enviarCorreo(context: Context, destinatario: String, asunto: String, texto: String) {
        val correo = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
            .putExtra(Intent.EXTRA_EMAIL, arrayOf(destinatario))
            .putExtra(Intent.EXTRA_SUBJECT, asunto)
            .putExtra(Intent.EXTRA_TEXT, texto)
        iniciar(context, correo, "No hay una aplicación de correo instalada")
    }

    /** Abre el marcador telefónico con el número escrito (no llama directamente; no requiere permisos). */
    fun llamar(context: Context, telefono: String) {
        val numero = telefono.filter { it.isDigit() || it == '+' }
        iniciar(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:$numero")), "No hay una aplicación de teléfono")
    }

    private fun iniciar(context: Context, intent: Intent, mensajeSiFalla: String) {
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, mensajeSiFalla, Toast.LENGTH_LONG).show()
        }
    }
}
