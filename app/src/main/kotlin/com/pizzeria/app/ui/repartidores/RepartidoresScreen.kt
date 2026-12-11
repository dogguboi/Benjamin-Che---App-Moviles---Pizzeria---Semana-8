package com.pizzeria.app.ui.repartidores

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pizzeria.app.ui.componentes.FilaConIcono
import com.pizzeria.app.ui.componentes.Indicador
import com.pizzeria.app.ui.componentes.PantallaBase
import com.pizzeria.datos.modelo.Pedido
import com.pizzeria.datos.modelo.Repartidor
import java.util.Locale

/** Seguimiento de repartidores: quién está disponible y quién va en camino, con su destino. */
@Composable
fun RepartidoresScreen(
    onAtras: () -> Unit,
    onLlamar: (Repartidor) -> Unit,
    onVerPedidos: () -> Unit,
    viewModel: RepartidoresViewModel = viewModel()
) {
    val repartidores by viewModel.repartidores.collectAsState()
    val pedidos by viewModel.pedidos.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val disponibles = repartidores.count { it.disponible }

    PantallaBase(
        titulo = "Repartidores",
        onAtras = onAtras,
        snackbarHostState = snackbarHostState,
        acciones = {
            IconButton(onClick = onVerPedidos) {
                Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Ver pedidos")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Indicador(disponibles.toString(), "Disponibles", Modifier.weight(1f))
                        Indicador((repartidores.size - disponibles).toString(), "En reparto", Modifier.weight(1f))
                        Indicador(repartidores.sumOf { it.entregasHoy }.toString(), "Entregas hoy", Modifier.weight(1f))
                    }
                }
                item {
                    Text(
                        "Al enviar un pedido a reparto se asigna el repartidor disponible más cercano. " +
                            "Un servicio en segundo plano avisa al cliente cuando el pedido va en camino y cuando llega.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(repartidores, key = { it.id }) { repartidor ->
                    TarjetaRepartidor(
                        repartidor = repartidor,
                        pedido = pedidos.find { it.id == repartidor.pedidoAsignado },
                        onLlamar = { onLlamar(repartidor) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaRepartidor(
    repartidor: Repartidor,
    pedido: Pedido?,
    onLlamar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val esquema = MaterialTheme.colorScheme
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = if (repartidor.disponible) esquema.tertiaryContainer else esquema.secondaryContainer,
                    contentColor = if (repartidor.disponible) esquema.onTertiaryContainer else esquema.onSecondaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, contentDescription = null)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(repartidor.nombre, fontWeight = FontWeight.Bold)
                    Text(
                        "${repartidor.vehiculo} · ${String.format(Locale.forLanguageTag("es-CL"), "%.1f", repartidor.distanciaKm)} km del local",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = if (pedido == null) "Disponible" else "Entregando ${pedido.id}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (pedido == null) esquema.tertiary else esquema.secondary
                    )
                }
                IconButton(onClick = onLlamar) {
                    Icon(Icons.Default.Call, contentDescription = "Llamar a ${repartidor.nombre}")
                }
            }
            if (pedido != null) {
                FilaConIcono(Icons.Default.LocationOn, "${pedido.cliente.nombre} · ${pedido.direccion}")
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            Text(
                "Entregas hoy: ${repartidor.entregasHoy}",
                style = MaterialTheme.typography.labelMedium,
                color = esquema.onSurfaceVariant
            )
        }
    }
}
