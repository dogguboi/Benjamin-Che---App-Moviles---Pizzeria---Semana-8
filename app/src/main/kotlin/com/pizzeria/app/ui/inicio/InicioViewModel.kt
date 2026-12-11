package com.pizzeria.app.ui.inicio

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.pizzeria.app.ui.BaseViewModel
import com.pizzeria.datos.modelo.ResumenPizzeria
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** ViewModel de la pantalla principal: resumen dinámico, estado de la red y sincronización. */
class InicioViewModel(aplicacion: Application) : BaseViewModel(aplicacion) {

    /** Se recalcula solo cada vez que cambian clientes, pedidos o repartidores. */
    val resumen: StateFlow<ResumenPizzeria> =
        combine(repositorio.clientes, repositorio.pedidos, repositorio.repartidores) { clientes, pedidos, repartidores ->
            ResumenPizzeria.calcular(clientes, pedidos, repartidores)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ResumenPizzeria.calcular(
                repositorio.clientes.value, repositorio.pedidos.value, repositorio.repartidores.value
            )
        )

    /** Valores que actualiza el Broadcast Receiver. */
    val estadoRed: StateFlow<String> = repositorio.estadoRed
    val ultimaSincronizacion: StateFlow<String?> = repositorio.ultimaSincronizacion

    init {
        actualizar()
    }

    fun actualizar() = conProgreso("Cargando datos...") {
        repositorio.simularCarga()
        cambiarMensajeCarga("Generando resumen...")
        repositorio.simularCarga()
    }

    /** Id del pedido más reciente, para probar el enlace de confirmación. */
    fun idUltimoPedido(): String? = repositorio.pedidos.value.lastOrNull()?.id
}
