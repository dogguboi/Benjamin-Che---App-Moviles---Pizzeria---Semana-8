package com.pizzeria.datos.repositorio

import com.pizzeria.datos.modelo.Categoria
import com.pizzeria.datos.modelo.Cliente
import com.pizzeria.datos.modelo.EstadoPedido
import com.pizzeria.datos.modelo.Pedido
import com.pizzeria.datos.modelo.Producto
import com.pizzeria.datos.modelo.Repartidor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Única fuente de datos de la pizzería (patrón Repository, semana 7).
 *
 * Expone clientes, pedidos y repartidores como StateFlow: las pantallas, el Service,
 * el Content Provider y el Broadcast Receiver leen y modifican los mismos datos, y cualquier
 * cambio (por ejemplo, el Service marcando un pedido como entregado) se ve de inmediato en la UI.
 *
 * Los datos viven en memoria mientras la aplicación está abierta.
 */
class RepositorioPizzeria(
    private val retardoMs: Long = 700,
    private val reloj: () -> String = { horaActual() }
) {
    /** Protege los cambios que tocan pedidos y repartidores a la vez (UI y Service en paralelo). */
    private val candado = Any()

    val catalogo: List<Producto> = listOf(
        Producto("Cuatro Quesos", Categoria.PIZZA, 12990, listOf("mozzarella", "gorgonzola", "parmesano", "provolone")),
        Producto("Pepperoni Especial", Categoria.PIZZA, 11990, listOf("mozzarella", "pepperoni")),
        Producto("Pizza Margarita", Categoria.PIZZA, 8990, listOf("mozzarella", "tomate", "albahaca")),
        Producto("Combo Familiar", Categoria.PIZZA, 24990, listOf("2 pizzas medianas", "bebida 1.5 L")),
        Producto("Bebida 1.5 L", Categoria.BEBIDA, 2500),
        Producto("Queso Extra", Categoria.INGREDIENTE, 1500)
    )

    private val _clientes = MutableStateFlow(
        listOf(
            Cliente("Juanito Pérez", "juan.perez@yahoo.com", "+56 9 1234 5678"),
            Cliente("Enrique Fuentealba", "kike@gmail.cl", "+56 9 8765 4321")
        )
    )
    val clientes: StateFlow<List<Cliente>> = _clientes.asStateFlow()

    private val _repartidores = MutableStateFlow(
        listOf(
            Repartidor("R-1", "Carlos Rojas", "+56 9 4455 6677", "Moto", 1.2),
            Repartidor("R-2", "Valentina Soto", "+56 9 3322 1100", "Bicicleta", 0.8),
            Repartidor("R-3", "Matías Herrera", "+56 9 7788 9900", "Auto", 2.5)
        )
    )
    val repartidores: StateFlow<List<Repartidor>> = _repartidores.asStateFlow()

    private val _pedidos = MutableStateFlow(
        listOf(
            Pedido(
                id = "P-001",
                cliente = _clientes.value[0],
                productos = mapOf(catalogo[0] to 2, catalogo[4] to 1),
                direccion = "Los Aromos 245, Illapel",
                hora = reloj()
            ),
            Pedido(
                id = "P-002",
                cliente = _clientes.value[1],
                productos = mapOf(catalogo[1] to 1, catalogo[2] to 1),
                direccion = "Pasaje El Molle 1180, Illapel",
                hora = reloj(),
                estado = EstadoPedido.LISTO
            )
        )
    )
    val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    private val _ultimaSincronizacion = MutableStateFlow<String?>(null)
    /** Hora de la última sincronización automática (la registra el Broadcast Receiver al conectarse a Wi-Fi). */
    val ultimaSincronizacion: StateFlow<String?> = _ultimaSincronizacion.asStateFlow()

    private val _estadoRed = MutableStateFlow("Detectando conexión...")
    /** Estado de la red informado por el Broadcast Receiver. */
    val estadoRed: StateFlow<String> = _estadoRed.asStateFlow()

    private var ultimoNumeroPedido = 2

    /** Simula el tiempo de una consulta real (red o base de datos) para mostrar el progreso. */
    suspend fun simularCarga() = delay(retardoMs)

    fun buscarPedido(id: String): Pedido? = _pedidos.value.find { it.id.equals(id, ignoreCase = true) }

    /** Registra un cliente. Devuelve false si ya existe uno igual (mismo nombre y correo). */
    suspend fun registrarCliente(cliente: Cliente): Boolean {
        delay(retardoMs)
        return synchronized(candado) { agregarClienteSiNoExiste(cliente) }
    }

    /**
     * Crea un pedido nuevo en estado "En preparación". Si el cliente no estaba registrado,
     * se registra automáticamente. Lanza IllegalArgumentException si los datos no son válidos.
     */
    suspend fun registrarPedido(
        cliente: Cliente,
        productos: Map<Producto, Int>,
        direccion: String,
        notas: String?
    ): Pedido {
        delay(retardoMs)
        return synchronized(candado) {
            val pedido = Pedido(
                id = "P-%03d".format(Locale.ROOT, ultimoNumeroPedido + 1),
                cliente = cliente,
                productos = productos.filterValues { it > 0 },
                direccion = direccion.trim(),
                hora = reloj(),
                notas = notas?.trim()?.takeIf { it.isNotEmpty() }
            )
            ultimoNumeroPedido++
            agregarClienteSiNoExiste(cliente)
            _pedidos.value = _pedidos.value + pedido
            pedido
        }
    }

    /** En preparación -> Listo. Devuelve null si el pedido no estaba en preparación. */
    fun marcarListo(id: String): Pedido? = actualizarPedido(id) {
        if (it.estado == EstadoPedido.EN_PREPARACION) it.copy(estado = EstadoPedido.LISTO) else null
    }

    /** Cancela el pedido si todavía no salió a reparto. */
    fun cancelarPedido(id: String): Pedido? = actualizarPedido(id) {
        if (it.estado.puedeCancelarse) it.copy(estado = EstadoPedido.CANCELADO) else null
    }

    /**
     * Envía un pedido "Listo" a reparto: le asigna el repartidor disponible MÁS CERCANO
     * (menor distancia) y lo deja "En camino".
     */
    fun despacharPedido(id: String): ResultadoDespacho = synchronized(candado) {
        val pedido = buscarPedido(id) ?: return ResultadoDespacho.NoDisponible("No existe el pedido $id.")
        if (pedido.estado != EstadoPedido.LISTO) {
            return ResultadoDespacho.NoDisponible(
                "El pedido ${pedido.id} debe estar listo para despacharse (estado actual: ${pedido.estado.etiqueta})."
            )
        }
        val repartidor = _repartidores.value
            .filter { it.disponible }
            .minByOrNull { it.distanciaKm }
            ?: return ResultadoDespacho.SinRepartidores

        val repartidorAsignado = repartidor.copy(pedidoAsignado = pedido.id)
        val pedidoEnCamino = pedido.copy(estado = EstadoPedido.EN_CAMINO, repartidor = repartidor.nombre)
        _repartidores.value = _repartidores.value.map { if (it.id == repartidor.id) repartidorAsignado else it }
        _pedidos.value = _pedidos.value.map { if (it.id == pedido.id) pedidoEnCamino else it }
        ResultadoDespacho.Despachado(pedidoEnCamino, repartidorAsignado)
    }

    /** En camino -> Entregado, y deja libre al repartidor. Devuelve null si el pedido no estaba en camino. */
    fun marcarEntregado(id: String): Pedido? = synchronized(candado) {
        val pedido = buscarPedido(id)?.takeIf { it.estado == EstadoPedido.EN_CAMINO } ?: return null
        val entregado = pedido.copy(estado = EstadoPedido.ENTREGADO)
        _pedidos.value = _pedidos.value.map { if (it.id == pedido.id) entregado else it }
        _repartidores.value = _repartidores.value.map {
            if (it.pedidoAsignado == pedido.id) it.copy(pedidoAsignado = null, entregasHoy = it.entregasHoy + 1) else it
        }
        entregado
    }

    /** Registra una sincronización y devuelve cuántos pedidos activos (no finalizados) se sincronizaron. */
    fun registrarSincronizacion(): Int {
        _ultimaSincronizacion.value = reloj()
        return _pedidos.value.count { !it.estado.finalizado }
    }

    fun registrarEstadoRed(descripcion: String) {
        _estadoRed.value = descripcion
    }

    private fun agregarClienteSiNoExiste(cliente: Cliente): Boolean {
        if (cliente in _clientes.value) return false
        _clientes.value = _clientes.value + cliente
        return true
    }

    private fun actualizarPedido(id: String, cambio: (Pedido) -> Pedido?): Pedido? = synchronized(candado) {
        val actual = buscarPedido(id) ?: return null
        val nuevo = cambio(actual) ?: return null
        _pedidos.value = _pedidos.value.map { if (it.id == actual.id) nuevo else it }
        nuevo
    }

    companion object {
        /** Instancia compartida por toda la aplicación (pantallas, Service, Provider y Receiver). */
        val instancia: RepositorioPizzeria by lazy { RepositorioPizzeria() }

        fun horaActual(): String =
            SimpleDateFormat("HH:mm:ss", Locale.forLanguageTag("es-CL")).format(Date())
    }
}
