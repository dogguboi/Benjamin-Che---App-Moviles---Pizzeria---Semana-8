package com.pizzeria.app.ui.confirmacion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pizzeria.app.ui.componentes.AparicionGradual
import com.pizzeria.app.ui.componentes.ChipEstado
import com.pizzeria.app.ui.componentes.FilaDato
import com.pizzeria.app.ui.componentes.PantallaBase
import com.pizzeria.app.ui.pedidos.PedidosViewModel
import com.pizzeria.datos.modelo.Pedido
import com.pizzeria.utilidades.Formato

/** Confirmación de un pedido. El estado se actualiza en vivo (por ejemplo, cuando el Service lo entrega). */
@Composable
fun ConfirmacionScreen(
    idPedido: String?,
    enlace: String?,
    onAtras: () -> Unit,
    onVerPedidos: () -> Unit,
    onIrAlInicio: () -> Unit,
    onCompartir: (Pedido) -> Unit,
    viewModel: PedidosViewModel = viewModel()
) {
    val pedidos by viewModel.pedidos.collectAsState()
    val pedido = idPedido?.let { id -> pedidos.find { it.id.equals(id, ignoreCase = true) } }
    val snackbarHostState = remember { SnackbarHostState() }

    PantallaBase(titulo = "Confirmación de pedido", onAtras = onAtras, snackbarHostState = snackbarHostState) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (pedido == null) {
                    PedidoNoEncontrado(idPedido, onIrAlInicio)
                } else {
                    AparicionGradual {
                        DetalleConfirmacion(pedido, enlace, onVerPedidos, onCompartir)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetalleConfirmacion(
    pedido: Pedido,
    enlace: String?,
    onVerPedidos: () -> Unit,
    onCompartir: (Pedido) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            Icons.Default.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(72.dp)
        )
        Text("Pedido ${pedido.id}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        ChipEstado(pedido.estado)
        Text(pedido.descripcionEstado(), textAlign = TextAlign.Center)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FilaDato("Cliente", pedido.cliente.nombre)
                FilaDato("Teléfono", pedido.cliente.telefono)
                FilaDato("Dirección", pedido.direccion)
                FilaDato("Productos", pedido.resumenProductos())
                if (pedido.descuento > 0) FilaDato("Descuento", "-${Formato.clp(pedido.descuento)}")
                FilaDato("Total", Formato.clp(pedido.total))
                pedido.repartidor?.let { FilaDato("Repartidor", it) }
                pedido.notas?.let { FilaDato("Notas", it) }
                FilaDato("Hora", pedido.hora)
            }
        }

        if (enlace != null) {
            Text(
                "Abierto desde el enlace: $enlace",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        Button(onClick = onVerPedidos, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Ver todos los pedidos")
        }
        OutlinedButton(onClick = { onCompartir(pedido) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Icon(Icons.Default.Share, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Compartir confirmación")
        }
    }
}

@Composable
private fun PedidoNoEncontrado(idPedido: String?, onIrAlInicio: () -> Unit) {
    Icon(
        Icons.Default.Warning,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier.size(72.dp)
    )
    Text(
        "No encontramos el pedido ${idPedido ?: ""}",
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center
    )
    Text(
        "Revisa el enlace de confirmación o abre la aplicación para ver tus pedidos.",
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Button(onClick = onIrAlInicio, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
        Icon(Icons.Default.Home, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Ir al inicio")
    }
}
