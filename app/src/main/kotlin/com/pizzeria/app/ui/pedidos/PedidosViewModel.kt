package com.pizzeria.app.ui.pedidos

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.pizzeria.app.componentes.ExportadorPedidos
import com.pizzeria.app.componentes.SeguimientoPedidosService
import com.pizzeria.app.ui.BaseViewModel
import com.pizzeria.datos.modelo.Cliente
import com.pizzeria.datos.modelo.EstadoPedido
import com.pizzeria.datos.modelo.Pedido
import com.pizzeria.datos.modelo.Producto
import com.pizzeria.datos.repositorio.ResultadoDespacho
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

/**
 * ViewModel de pedidos (formulario, listado y confirmación).
 * Conecta la UI con el repositorio, inicia el Service de seguimiento y exporta por el Content Provider.
 */
class PedidosViewModel(aplicacion: Application) : BaseViewModel(aplicacion) {

    val pedidos: StateFlow<List<Pedido>> = repositorio.pedidos
    val clientes: StateFlow<List<Cliente>> = repositorio.clientes
    val catalogo: List<Producto> = repositorio.catalogo

    /** Pedido recién confirmado en el formulario; la pantalla navega al listado y luego lo limpia. */
    var pedidoConfirmado by mutableStateOf<Pedido?>(null)
        private set

    fun registrarPedido(cliente: Cliente, productos: Map<Producto, Int>, direccion: String, notas: String) =
        conProgreso("Registrando pedido...") {
            pedidoConfirmado = repositorio.registrarPedido(cliente, productos, direccion, notas)
        }

    fun confirmacionAtendida() {
        pedidoConfirmado = null
    }

    /** Botón "actualizar" de cada pedido: En preparación -> Listo -> En camino. */
    fun avanzarEstado(pedido: Pedido) {
        when (pedido.estado) {
            EstadoPedido.EN_PREPARACION ->
                repositorio.marcarListo(pedido.id)?.let { avisar("${it.id} está listo para despacho") }
            EstadoPedido.LISTO -> despachar(pedido.id)
            else -> Unit
        }
    }

    /** Asigna el repartidor más cercano e inicia el SERVICE que notifica al cliente. */
    private fun despachar(idPedido: String) = conProgreso("Asignando repartidor...") {
        when (val resultado = repositorio.despacharPedido(idPedido)) {
            is ResultadoDespacho.Despachado -> {
                // El Service se inicia de inmediato, mientras la app sigue en primer plano.
                try {
                    SeguimientoPedidosService.iniciar(getApplication<Application>(), idPedido)
                    avisar("$idPedido va en camino con ${resultado.repartidor.nombre}")
                } catch (e: IllegalStateException) {
                    // Android no permite iniciar un servicio en primer plano desde segundo plano.
                    avisar("No se pudo iniciar el seguimiento automático de $idPedido")
                }
                repositorio.simularCarga()
            }
            ResultadoDespacho.SinRepartidores ->
                avisar("No hay repartidores disponibles. Intenta cuando termine una entrega.")
            is ResultadoDespacho.NoDisponible -> avisar(resultado.motivo)
        }
    }

    fun cancelar(pedido: Pedido) {
        if (repositorio.cancelarPedido(pedido.id) != null) {
            avisar("Pedido ${pedido.id} cancelado")
        } else {
            avisar("El pedido ${pedido.id} ya no se puede cancelar")
        }
    }

    /** Lee los pedidos a través del CONTENT PROVIDER y los entrega en formato CSV. */
    suspend fun exportarPedidos(): ExportadorPedidos.Exportacion {
        val exportacion = withContext(Dispatchers.IO) {
            ExportadorPedidos.exportarCsv(getApplication<Application>().contentResolver)
        }
        avisar("Se exportaron ${exportacion.cantidad} pedidos desde el Content Provider")
        return exportacion
    }
}
