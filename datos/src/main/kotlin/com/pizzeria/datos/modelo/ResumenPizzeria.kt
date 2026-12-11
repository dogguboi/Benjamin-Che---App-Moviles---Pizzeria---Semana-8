package com.pizzeria.datos.modelo

/** Datos del resumen de la pantalla principal. */
data class ResumenPizzeria(
    val totalClientes: Int,
    val totalPedidos: Int,
    val pedidosActivos: Int,
    val pedidosEnCamino: Int,
    val ultimoCliente: String?,
    val repartidoresDisponibles: Int,
    val totalRepartidores: Int
) {
    companion object {
        fun calcular(
            clientes: List<Cliente>,
            pedidos: List<Pedido>,
            repartidores: List<Repartidor>
        ) = ResumenPizzeria(
            totalClientes = clientes.size,
            totalPedidos = pedidos.size,
            pedidosActivos = pedidos.count { !it.estado.finalizado },
            pedidosEnCamino = pedidos.count { it.estado == EstadoPedido.EN_CAMINO },
            ultimoCliente = clientes.lastOrNull()?.nombre,
            repartidoresDisponibles = repartidores.count { it.disponible },
            totalRepartidores = repartidores.size
        )
    }
}
