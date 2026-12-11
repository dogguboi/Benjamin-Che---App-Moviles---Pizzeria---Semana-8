package com.pizzeria.datos.modelo

/**
 * Ciclo de vida de un pedido:
 * EN_PREPARACION -> LISTO -> EN_CAMINO -> ENTREGADO, o CANCELADO antes de salir a reparto.
 */
enum class EstadoPedido(val etiqueta: String) {
    EN_PREPARACION("En preparación"),
    LISTO("Listo para despacho"),
    EN_CAMINO("En camino"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado");

    /** Solo se puede cancelar mientras el pedido no ha salido del local. */
    val puedeCancelarse: Boolean get() = this == EN_PREPARACION || this == LISTO

    /** Un pedido entregado o cancelado ya no cambia de estado. */
    val finalizado: Boolean get() = this == ENTREGADO || this == CANCELADO
}
