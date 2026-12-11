package com.pizzeria.app.componentes

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.pizzeria.app.MainActivity
import com.pizzeria.app.R
import com.pizzeria.app.navegacion.Navegacion
import com.pizzeria.app.ui.repartidores.RepartidoresActivity
import com.pizzeria.datos.modelo.Pedido

/** Canales y notificaciones de la aplicación (las usan el Service y el Broadcast Receiver). */
object Notificaciones {

    const val CANAL_PEDIDOS = "pedidos"
    const val CANAL_SEGUIMIENTO = "seguimiento"
    const val CANAL_RED = "red"

    /** Id de la notificación fija del servicio en primer plano. */
    const val ID_SEGUIMIENTO = 1
    private const val ID_RED = 2

    private val BANDERAS = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

    /** Crea los canales de notificación (obligatorios desde Android 8). Se llama al iniciar la app. */
    fun crearCanales(context: Context) {
        NotificationManagerCompat.from(context).createNotificationChannelsCompat(
            listOf(
                NotificationChannelCompat.Builder(CANAL_PEDIDOS, NotificationManagerCompat.IMPORTANCE_HIGH)
                    .setName("Estado de los pedidos")
                    .setDescription("Avisos cuando un pedido va en camino o fue entregado")
                    .build(),
                NotificationChannelCompat.Builder(CANAL_SEGUIMIENTO, NotificationManagerCompat.IMPORTANCE_LOW)
                    .setName("Seguimiento en segundo plano")
                    .setDescription("Notificación fija mientras hay repartos en curso")
                    .build(),
                NotificationChannelCompat.Builder(CANAL_RED, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                    .setName("Sincronización")
                    .setDescription("Avisos al conectarse a una red Wi-Fi")
                    .build()
            )
        )
    }

    /** En Android 13+ las notificaciones requieren que el usuario haya concedido el permiso. */
    fun puedeNotificar(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    /** Notificación fija del servicio en primer plano. Al tocarla abre el seguimiento de repartidores. */
    fun seguimientoActivo(context: Context, pedidosEnCamino: Int): Notification {
        val abrirRepartidores = PendingIntent.getActivity(
            context, ID_SEGUIMIENTO, Intent(context, RepartidoresActivity::class.java), BANDERAS
        )
        val texto = if (pedidosEnCamino == 1) "1 pedido en camino" else "$pedidosEnCamino pedidos en camino"
        return NotificationCompat.Builder(context, CANAL_SEGUIMIENTO)
            .setSmallIcon(R.drawable.ic_notificacion_pizza)
            .setContentTitle("Seguimiento de repartos activo")
            .setContentText(texto)
            .setContentIntent(abrirRepartidores)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    fun pedidoEnCamino(context: Context, pedido: Pedido) = notificarPedido(
        context, pedido,
        titulo = "Tu pedido ${pedido.id} va en camino",
        texto = "${pedido.cliente.nombre}: ${pedido.repartidor ?: "un repartidor"} lo lleva a ${pedido.direccion}."
    )

    fun pedidoEntregado(context: Context, pedido: Pedido) = notificarPedido(
        context, pedido,
        titulo = "¡Tu pedido ${pedido.id} llegó!",
        texto = "Entregado a ${pedido.cliente.nombre} por ${pedido.repartidor ?: "un repartidor"}. ¡Buen provecho!"
    )

    fun wifiConectado(context: Context, pedidosSincronizados: Int) {
        val abrirInicio = PendingIntent.getActivity(
            context, ID_RED, Intent(context, MainActivity::class.java), BANDERAS
        )
        val notificacion = NotificationCompat.Builder(context, CANAL_RED)
            .setSmallIcon(R.drawable.ic_notificacion_pizza)
            .setContentTitle("Conectado a Wi-Fi")
            .setContentText("Se sincronizaron $pedidosSincronizados pedidos activos.")
            .setContentIntent(abrirInicio)
            .setAutoCancel(true)
            .build()
        mostrar(context, ID_RED, notificacion)
    }

    /** Al tocar la notificación de un pedido se abre su confirmación (enlace pizzeria://pedido/ID). */
    private fun notificarPedido(context: Context, pedido: Pedido, titulo: String, texto: String) {
        val abrirConfirmacion = PendingIntent.getActivity(
            context, pedido.id.hashCode(), Navegacion.intentConfirmacion(context, pedido.id), BANDERAS
        )
        val notificacion = NotificationCompat.Builder(context, CANAL_PEDIDOS)
            .setSmallIcon(R.drawable.ic_notificacion_pizza)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setContentIntent(abrirConfirmacion)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()
        // Mismo id para "en camino" y "entregado": la segunda reemplaza a la primera.
        mostrar(context, pedido.id.hashCode(), notificacion)
    }

    @SuppressLint("MissingPermission") // El permiso se comprueba en puedeNotificar().
    private fun mostrar(context: Context, id: Int, notificacion: Notification) {
        if (puedeNotificar(context)) {
            NotificationManagerCompat.from(context).notify(id, notificacion)
        }
    }
}
