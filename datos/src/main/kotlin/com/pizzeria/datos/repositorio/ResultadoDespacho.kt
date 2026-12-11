package com.pizzeria.datos.repositorio

import com.pizzeria.datos.modelo.Pedido
import com.pizzeria.datos.modelo.Repartidor

/** Resultado de intentar enviar un pedido a reparto. */
sealed class ResultadoDespacho {
    /** Se asignó el repartidor disponible más cercano y el pedido quedó "En camino". */
    data class Despachado(val pedido: Pedido, val repartidor: Repartidor) : ResultadoDespacho()

    /** Todos los repartidores están ocupados. */
    data object SinRepartidores : ResultadoDespacho()

    /** El pedido no existe o no está en un estado que permita despacharlo. */
    data class NoDisponible(val motivo: String) : ResultadoDespacho()
}
