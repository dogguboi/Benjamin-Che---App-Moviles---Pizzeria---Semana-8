package com.pizzeria.app.ui.repartidores

import android.app.Application
import com.pizzeria.app.ui.BaseViewModel
import com.pizzeria.datos.modelo.Pedido
import com.pizzeria.datos.modelo.Repartidor
import kotlinx.coroutines.flow.StateFlow

/** ViewModel del seguimiento de repartidores: se actualiza solo cuando el Service entrega un pedido. */
class RepartidoresViewModel(aplicacion: Application) : BaseViewModel(aplicacion) {
    val repartidores: StateFlow<List<Repartidor>> = repositorio.repartidores
    val pedidos: StateFlow<List<Pedido>> = repositorio.pedidos
}
