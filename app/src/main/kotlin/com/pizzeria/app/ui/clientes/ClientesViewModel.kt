package com.pizzeria.app.ui.clientes

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.pizzeria.app.ui.BaseViewModel
import com.pizzeria.datos.modelo.Cliente
import com.pizzeria.datos.modelo.Pedido
import kotlinx.coroutines.flow.StateFlow

/** ViewModel de la gestión de clientes. */
class ClientesViewModel(aplicacion: Application) : BaseViewModel(aplicacion) {

    val clientes: StateFlow<List<Cliente>> = repositorio.clientes
    val pedidos: StateFlow<List<Pedido>> = repositorio.pedidos

    /** Aumenta con cada registro exitoso; la pantalla lo usa para limpiar el formulario. */
    var registrosExitosos by mutableIntStateOf(0)
        private set

    fun registrarCliente(cliente: Cliente) = conProgreso("Guardando cliente...") {
        if (repositorio.registrarCliente(cliente)) {
            registrosExitosos++
            avisar("Cliente ${cliente.nombre} registrado")
        } else {
            avisar("Ese cliente ya existe (mismo nombre y correo)")
        }
    }
}
