package com.pizzeria.app.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pizzeria.datos.repositorio.RepositorioPizzeria
import kotlinx.coroutines.launch

/**
 * Base de los ViewModel (patrón MVVM, semana 7).
 * Maneja el indicador de progreso y los mensajes para el usuario; cada pantalla agrega su lógica.
 */
abstract class BaseViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {

    protected val repositorio: RepositorioPizzeria = RepositorioPizzeria.instancia

    /** true mientras hay una operación en curso: la UI muestra el indicador de progreso. */
    var cargando by mutableStateOf(false)
        private set

    /** Mensaje que acompaña al indicador ("Cargando datos...", "Registrando pedido..."). */
    var mensajeCarga by mutableStateOf("")
        private set

    /** Aviso para el usuario; la pantalla lo muestra en un Snackbar y luego llama a mensajeMostrado(). */
    var mensajeUsuario by mutableStateOf<String?>(null)
        private set

    fun mensajeMostrado() {
        mensajeUsuario = null
    }

    protected fun avisar(mensaje: String) {
        mensajeUsuario = mensaje
    }

    protected fun cambiarMensajeCarga(mensaje: String) {
        mensajeCarga = mensaje
    }

    /** Ejecuta [bloque] mostrando el progreso. Si los datos son inválidos, lo informa al usuario. */
    protected fun conProgreso(mensaje: String, bloque: suspend () -> Unit) {
        if (cargando) return
        viewModelScope.launch {
            cargando = true
            mensajeCarga = mensaje
            try {
                bloque()
            } catch (e: IllegalArgumentException) {
                avisar(e.message ?: "Los datos ingresados no son válidos")
            } finally {
                cargando = false
            }
        }
    }
}
