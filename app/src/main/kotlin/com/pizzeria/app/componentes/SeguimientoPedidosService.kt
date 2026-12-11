package com.pizzeria.app.componentes

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.pizzeria.datos.repositorio.RepositorioPizzeria
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * SERVICE (Started Service en primer plano).
 *
 * Sigue los pedidos que salen a reparto y envía notificaciones automáticas al cliente:
 *  1. "Tu pedido va en camino" apenas empieza el seguimiento.
 *  2. "¡Tu pedido llegó!" cuando termina la entrega (simulada con [TIEMPO_DE_ENTREGA_MS]).
 *
 * Es un servicio en primer plano (startForeground + notificación fija): así Android no lo detiene
 * cuando la aplicación pasa a segundo plano, por ejemplo al presionar Inicio.
 * Cuando ya no quedan pedidos en seguimiento, se detiene solo (stopSelf).
 */
class SeguimientoPedidosService : Service() {

    private val repositorio = RepositorioPizzeria.instancia
    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val pedidosEnSeguimiento = mutableSetOf<String>()

    /** No es un servicio enlazado (Bound Service): se inicia con startForegroundService. */
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val idPedido = intent?.getStringExtra(EXTRA_ID_PEDIDO)
        val esNuevo = idPedido != null && pedidosEnSeguimiento.add(idPedido)

        // Android exige llamar a startForeground poco después de startForegroundService.
        pasarAPrimerPlano()

        if (esNuevo && idPedido != null) {
            alcance.launch { seguirPedido(idPedido) }
        } else if (pedidosEnSeguimiento.isEmpty()) {
            detener()
        }
        // Si Android detiene el servicio, no se reinicia solo.
        return START_NOT_STICKY
    }

    private suspend fun seguirPedido(idPedido: String) {
        repositorio.buscarPedido(idPedido)?.let { Notificaciones.pedidoEnCamino(this, it) }

        delay(TIEMPO_DE_ENTREGA_MS)

        // marcarEntregado devuelve null si el pedido ya no estaba en camino.
        repositorio.marcarEntregado(idPedido)?.let { Notificaciones.pedidoEntregado(this, it) }

        pedidosEnSeguimiento.remove(idPedido)
        if (pedidosEnSeguimiento.isEmpty()) detener() else pasarAPrimerPlano()
    }

    private fun pasarAPrimerPlano() {
        val tipo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        } else {
            0
        }
        ServiceCompat.startForeground(
            this,
            Notificaciones.ID_SEGUIMIENTO,
            Notificaciones.seguimientoActivo(this, pedidosEnSeguimiento.size),
            tipo
        )
    }

    private fun detener() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        alcance.cancel()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_ID_PEDIDO = "com.pizzeria.app.extra.ID_PEDIDO"

        /** Tiempo simulado entre "En camino" y "Entregado". */
        const val TIEMPO_DE_ENTREGA_MS = 15_000L

        /** Inicia el seguimiento de un pedido (intent explícito hacia el Service). */
        fun iniciar(context: Context, idPedido: String) {
            val intent = Intent(context, SeguimientoPedidosService::class.java)
                .putExtra(EXTRA_ID_PEDIDO, idPedido)
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
