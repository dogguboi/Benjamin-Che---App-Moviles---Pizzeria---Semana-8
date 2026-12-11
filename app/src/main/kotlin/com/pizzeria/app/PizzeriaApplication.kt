package com.pizzeria.app

import android.app.Application
import com.pizzeria.app.componentes.ConectividadReceiver
import com.pizzeria.app.componentes.Notificaciones
import com.pizzeria.app.componentes.PedidosProvider
import com.pizzeria.app.componentes.TipoRed
import com.pizzeria.datos.repositorio.RepositorioPizzeria
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

/**
 * Se crea una vez al iniciar el proceso de la app, antes que cualquier Activity:
 *  - crea los canales de notificación,
 *  - registra el Broadcast Receiver de conectividad,
 *  - avisa a quienes leen el Content Provider cada vez que cambian los pedidos.
 */
class PizzeriaApplication : Application() {

    private val alcance = MainScope()

    override fun onCreate() {
        super.onCreate()
        val repositorio = RepositorioPizzeria.instancia

        Notificaciones.crearCanales(this)
        repositorio.registrarEstadoRed(TipoRed.actual(this).descripcion)
        ConectividadReceiver.registrar(this)

        alcance.launch {
            repositorio.pedidos.collect {
                contentResolver.notifyChange(PedidosProvider.CONTENT_URI, null)
            }
        }
    }
}
