package com.pizzeria.datos.modelo

/**
 * Repartidor de la pizzería.
 * [pedidoAsignado] es el id del pedido que está entregando; si es null, está disponible.
 */
data class Repartidor(
    val id: String,
    val nombre: String,
    val telefono: String,
    val vehiculo: String,
    val distanciaKm: Double,
    val pedidoAsignado: String? = null,
    val entregasHoy: Int = 0
) {
    val disponible: Boolean get() = pedidoAsignado == null
}
