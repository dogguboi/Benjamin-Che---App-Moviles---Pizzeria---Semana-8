package com.pizzeria.app.ui.pedidos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pizzeria.app.componentes.ExportadorPedidos
import com.pizzeria.app.ui.componentes.ChipEstado
import com.pizzeria.app.ui.componentes.FilaConIcono
import com.pizzeria.app.ui.componentes.MostrarMensajes
import com.pizzeria.app.ui.componentes.PantallaBase
import com.pizzeria.app.ui.componentes.ProgresoCarga
import com.pizzeria.datos.modelo.EstadoPedido
import com.pizzeria.datos.modelo.Pedido
import com.pizzeria.utilidades.Formato
import kotlinx.coroutines.launch

/**
 * Listado de pedidos con LazyColumn. Cada tarjeta muestra el nombre del cliente (título),
 * el estado (descripción breve) y botones para actualizar o cancelar el pedido.
 * Se actualiza sola cuando el Service cambia un pedido a "Entregado".
 */
@Composable
fun PedidosScreen(
    pedidoResaltado: String?,
    onAtras: () -> Unit,
    onNuevoPedido: () -> Unit,
    onCompartir: (Pedido) -> Unit,
    onEnviarCorreo: (Pedido) -> Unit,
    onVerConfirmacion: (Pedido) -> Unit,
    onExportar: (ExportadorPedidos.Exportacion) -> Unit,
    viewModel: PedidosViewModel = viewModel()
) {
    val pedidos by viewModel.pedidos.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val alcance = rememberCoroutineScope()
    MostrarMensajes(viewModel, snackbarHostState)

    PantallaBase(
        titulo = "Pedidos",
        onAtras = onAtras,
        snackbarHostState = snackbarHostState,
        acciones = {
            IconButton(onClick = { alcance.launch { onExportar(viewModel.exportarPedidos()) } }) {
                Icon(Icons.Default.Share, contentDescription = "Exportar pedidos")
            }
        },
        botonFlotante = {
            ExtendedFloatingActionButton(
                onClick = onNuevoPedido,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nuevo pedido") }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            ProgresoCarga(visible = viewModel.cargando, mensaje = viewModel.mensajeCarga)

            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.TopCenter) {
                if (pedidos.isEmpty()) {
                    ListaVacia()
                } else {
                    LazyColumn(
                        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            val activos = pedidos.count { !it.estado.finalizado }
                            Text(
                                "$activos activos · ${pedidos.size} en total",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        // Los más recientes primero; la clave permite animar los cambios de cada pedido.
                        items(pedidos.reversed(), key = { it.id }) { pedido ->
                            TarjetaPedido(
                                pedido = pedido,
                                resaltado = pedido.id == pedidoResaltado,
                                ocupado = viewModel.cargando,
                                onActualizar = { viewModel.avanzarEstado(pedido) },
                                onCancelar = { viewModel.cancelar(pedido) },
                                onCompartir = { onCompartir(pedido) },
                                onEnviarCorreo = { onEnviarCorreo(pedido) },
                                onVerConfirmacion = { onVerConfirmacion(pedido) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaPedido(
    pedido: Pedido,
    resaltado: Boolean,
    ocupado: Boolean,
    onActualizar: () -> Unit,
    onCancelar: () -> Unit,
    onCompartir: () -> Unit,
    onEnviarCorreo: () -> Unit,
    onVerConfirmacion: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuAbierto by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        border = if (resaltado) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    // Título: nombre del cliente
                    Text(pedido.cliente.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    // Descripción breve: estado del pedido
                    Text(
                        pedido.descripcionEstado(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ChipEstado(pedido.estado)
                Box {
                    IconButton(onClick = { menuAbierto = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Más opciones del pedido ${pedido.id}")
                    }
                    DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                        DropdownMenuItem(
                            text = { Text("Compartir") },
                            leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                            onClick = {
                                menuAbierto = false
                                onCompartir()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Enviar por correo") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            onClick = {
                                menuAbierto = false
                                onEnviarCorreo()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Ver confirmación") },
                            leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                            onClick = {
                                menuAbierto = false
                                onVerConfirmacion()
                            }
                        )
                    }
                }
            }

            Text(
                "${pedido.id} · ${pedido.hora}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FilaConIcono(Icons.Default.ShoppingCart, pedido.resumenProductos())
            FilaConIcono(Icons.Default.LocationOn, pedido.direccion)
            Text(
                text = "Total: ${Formato.clp(pedido.total)}" +
                    if (pedido.descuento > 0) "  (descuento -${Formato.clp(pedido.descuento)})" else "",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            if (pedido.estado == EstadoPedido.EN_CAMINO) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (!pedido.estado.finalizado) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    val accion = when (pedido.estado) {
                        EstadoPedido.EN_PREPARACION -> "Marcar como listo"
                        EstadoPedido.LISTO -> "Enviar a reparto"
                        else -> null
                    }
                    if (accion != null) {
                        Button(onClick = onActualizar, enabled = !ocupado, modifier = Modifier.weight(1f)) {
                            Text(accion)
                        }
                    }
                    if (pedido.estado.puedeCancelarse) {
                        OutlinedButton(
                            onClick = onCancelar,
                            enabled = !ocupado,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Cancelar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ListaVacia() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(32.dp)
    ) {
        Icon(
            Icons.Default.ShoppingCart,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(56.dp)
        )
        Text(
            "Aún no hay pedidos. Toca «Nuevo pedido» para registrar el primero.",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
