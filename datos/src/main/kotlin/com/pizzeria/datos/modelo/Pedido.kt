package com.pizzeria.datos.modelo

import com.pizzeria.utilidades.Formato
import com.pizzeria.utilidades.Validaciones

/**
 * Pedido de la pizzería. Es inmutable: cada cambio de estado crea una copia con copy(),
 * lo que permite que las pantallas observen la lista de pedidos y se redibujen solas.
 */
data class Pedido(
    val id: String,
    val cliente: Cliente,
    val productos: Map<Producto, Int>,
    val direccion: String,
    val hora: String,
    val estado: EstadoPedido = EstadoPedido.EN_PREPARACION,
    val repartidor: String? = null,
    val notas: String? = null
) {
    init {
        require(productos.isNotEmpty()) { "El pedido $id debe tener al menos un producto." }
        require(Validaciones.esDireccionValida(direccion)) { "La dirección del pedido $id no es válida." }
        productos.forEach { (producto, cantidad) ->
            require(Validaciones.cantidadValida(cantidad)) {
                "Cantidad inválida para '${producto.nombre}' en el pedido $id: $cantidad " +
                    "(permitido: ${Validaciones.RANGO_CANTIDAD})."
            }
        }
    }

    val subtotal: Int get() = Precios.subtotal(productos)
    val descuento: Int get() = Precios.descuento(productos)
    val total: Int get() = Precios.total(productos)

    /** "Cuatro Quesos x2, Bebida 1.5 L x1" */
    fun resumenProductos(): String =
        productos.entries.joinToString { (producto, cantidad) -> "${producto.nombre} x$cantidad" }

    /** Descripción breve del estado, para mostrar bajo el nombre del cliente. */
    fun descripcionEstado(): String = when (estado) {
        EstadoPedido.EN_PREPARACION -> "Estamos preparando el pedido"
        EstadoPedido.LISTO -> "Listo, esperando repartidor"
        EstadoPedido.EN_CAMINO -> "En camino con ${repartidor ?: "un repartidor"}"
        EstadoPedido.ENTREGADO -> "Entregado por ${repartidor ?: "un repartidor"}"
        EstadoPedido.CANCELADO -> "Pedido cancelado"
    }

    /** Texto con los datos del pedido, para compartirlo con otra aplicación. */
    fun textoParaCompartir(): String = buildString {
        appendLine("Pedido $id - ${estado.etiqueta}")
        appendLine("Cliente: ${cliente.nombre} (${cliente.telefono})")
        appendLine("Dirección: $direccion")
        appendLine("Productos: ${resumenProductos()}")
        if (descuento > 0) appendLine("Descuento: -${Formato.clp(descuento)}")
        appendLine("Total: ${Formato.clp(total)}")
        notas?.let { appendLine("Notas: $it") }
    }.trimEnd()
}
