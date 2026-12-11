package com.pizzeria.app.ui.inicio

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pizzeria.app.ui.componentes.AparicionGradual
import com.pizzeria.app.ui.componentes.BotonConIcono
import com.pizzeria.app.ui.componentes.FilaConIcono
import com.pizzeria.app.ui.componentes.Indicador
import com.pizzeria.app.ui.componentes.LogoPizzeria
import com.pizzeria.app.ui.componentes.MostrarMensajes
import com.pizzeria.app.ui.componentes.PantallaBase
import com.pizzeria.app.ui.componentes.ProgresoCarga
import com.pizzeria.datos.modelo.ResumenPizzeria

/**
 * Pantalla principal: logotipo (Image), resumen breve (Text) y botones hacia pedidos, clientes
 * y repartidores. En pantallas anchas (tablet u horizontal) se reparte en dos columnas.
 */
@Composable
fun InicioScreen(
    onNuevoPedido: () -> Unit,
    onPedidos: () -> Unit,
    onClientes: () -> Unit,
    onRepartidores: () -> Unit,
    onProbarEnlace: (String) -> Unit,
    viewModel: InicioViewModel = viewModel()
) {
    val resumen by viewModel.resumen.collectAsState()
    val estadoRed by viewModel.estadoRed.collectAsState()
    val ultimaSincronizacion by viewModel.ultimaSincronizacion.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var menuAbierto by remember { mutableStateOf(false) }
    MostrarMensajes(viewModel, snackbarHostState)

    PantallaBase(
        titulo = "PizzeriaApp",
        onAtras = null,
        snackbarHostState = snackbarHostState,
        acciones = {
            IconButton(onClick = { viewModel.actualizar() }, enabled = !viewModel.cargando) {
                Icon(Icons.Default.Refresh, contentDescription = "Actualizar resumen")
            }
            Box {
                IconButton(onClick = { menuAbierto = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Más opciones")
                }
                DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                    DropdownMenuItem(
                        text = { Text("Probar enlace de confirmación") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null) },
                        onClick = {
                            menuAbierto = false
                            viewModel.idUltimoPedido()?.let(onProbarEnlace)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Seguimiento de repartidores") },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                        onClick = {
                            menuAbierto = false
                            onRepartidores()
                        }
                    )
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            ProgresoCarga(visible = viewModel.cargando, mensaje = viewModel.mensajeCarga)

            AparicionGradual(modifier = Modifier.fillMaxWidth().weight(1f)) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    val pantallaAncha = maxWidth >= 600.dp
                    if (pantallaAncha) {
                        Row(
                            modifier = Modifier.widthIn(max = 1000.dp).fillMaxSize().padding(24.dp),
                            horizontalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Encabezado()
                                TarjetaResumen(resumen, estadoRed, ultimaSincronizacion)
                            }
                            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                                BotonesNavegacion(onNuevoPedido, onPedidos, onClientes, onRepartidores)
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Encabezado()
                            TarjetaResumen(resumen, estadoRed, ultimaSincronizacion)
                            BotonesNavegacion(onNuevoPedido, onPedidos, onClientes, onRepartidores)
                        }
                    }
                }
            }
        }
    }
}

/** Logotipo, nombre y descripción breve de la aplicación. */
@Composable
private fun Encabezado() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        LogoPizzeria(tamano = 112.dp)
        Text(
            text = "Pittzeria: La mejor pizza de Illapel",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Gestiona pedidos, clientes y repartidores, con avisos automáticos de reparto " +
                "y sincronización al conectarte a Wi-Fi.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TarjetaResumen(resumen: ResumenPizzeria, estadoRed: String, ultimaSincronizacion: String?) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Resumen", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Indicador(resumen.totalClientes.toString(), "Clientes", Modifier.weight(1f))
                Indicador(resumen.totalPedidos.toString(), "Pedidos", Modifier.weight(1f))
                Indicador(resumen.pedidosEnCamino.toString(), "En camino", Modifier.weight(1f))
            }
            HorizontalDivider()
            FilaConIcono(Icons.Default.Person, "Último cliente: ${resumen.ultimoCliente ?: "-"}")
            FilaConIcono(
                Icons.Default.LocationOn,
                "Repartidores disponibles: ${resumen.repartidoresDisponibles} de ${resumen.totalRepartidores}"
            )
            FilaConIcono(Icons.Default.Info, "Conexión: $estadoRed")
            FilaConIcono(
                Icons.Default.Refresh,
                "Última sincronización por Wi-Fi: ${ultimaSincronizacion ?: "pendiente"}"
            )
        }
    }
}

@Composable
private fun BotonesNavegacion(
    onNuevoPedido: () -> Unit,
    onPedidos: () -> Unit,
    onClientes: () -> Unit,
    onRepartidores: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        BotonConIcono("Nuevo pedido", Icons.Default.Add, onNuevoPedido, principal = true)
        BotonConIcono("Ver pedidos", Icons.AutoMirrored.Filled.List, onPedidos)
        BotonConIcono("Clientes", Icons.Default.Person, onClientes)
        BotonConIcono("Repartidores", Icons.Default.LocationOn, onRepartidores)
    }
}

/** Pide el permiso de notificaciones (Android 13+) para que el Service pueda avisar al cliente. */
@Composable
fun PedirPermisoNotificaciones() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    val lanzador = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (!concedido) {
            Toast.makeText(
                context,
                "Sin permiso de notificaciones no verás los avisos de reparto",
                Toast.LENGTH_LONG
            ).show()
        }
    }
    LaunchedEffect(Unit) {
        val permiso = Manifest.permission.POST_NOTIFICATIONS
        if (ContextCompat.checkSelfPermission(context, permiso) != PackageManager.PERMISSION_GRANTED) {
            lanzador.launch(permiso)
        }
    }
}
