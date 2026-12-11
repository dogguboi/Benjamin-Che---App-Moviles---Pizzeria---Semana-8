package com.pizzeria.app.ui.clientes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pizzeria.app.ui.componentes.CampoValidado
import com.pizzeria.app.ui.componentes.MostrarMensajes
import com.pizzeria.app.ui.componentes.PantallaBase
import com.pizzeria.app.ui.componentes.ProgresoCarga
import com.pizzeria.app.ui.componentes.TituloSeccion
import com.pizzeria.datos.modelo.Cliente
import com.pizzeria.utilidades.Validaciones

/**
 * Registro de clientes (validación en tiempo real) y listado.
 * En pantallas anchas el formulario y la lista se muestran lado a lado.
 */
@Composable
fun ClientesScreen(
    onAtras: () -> Unit,
    onLlamar: (Cliente) -> Unit,
    onEnviarCorreo: (Cliente) -> Unit,
    viewModel: ClientesViewModel = viewModel()
) {
    val clientes by viewModel.clientes.collectAsState()
    val pedidos by viewModel.pedidos.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    MostrarMensajes(viewModel, snackbarHostState)

    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var intentoGuardar by rememberSaveable { mutableStateOf(false) }

    // Limpia el formulario después de cada registro exitoso.
    LaunchedEffect(viewModel.registrosExitosos) {
        if (viewModel.registrosExitosos > 0) {
            nombre = ""
            correo = ""
            telefono = ""
            intentoGuardar = false
        }
    }

    val formulario: @Composable () -> Unit = {
        FormularioCliente(
            nombre = nombre, onNombre = { nombre = it },
            correo = correo, onCorreo = { correo = it },
            telefono = telefono, onTelefono = { telefono = it },
            mostrarErrores = intentoGuardar,
            habilitado = !viewModel.cargando,
            onGuardar = {
                intentoGuardar = true
                val telefonoFormateado = Validaciones.formatearTelefono(telefono)
                if (Validaciones.esNombreValido(nombre) && Validaciones.esCorreoValido(correo) && telefonoFormateado != null) {
                    viewModel.registrarCliente(Cliente(nombre.trim(), correo.trim(), telefonoFormateado))
                }
            }
        )
    }

    PantallaBase(titulo = "Clientes", onAtras = onAtras, snackbarHostState = snackbarHostState) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            ProgresoCarga(visible = viewModel.cargando, mensaje = viewModel.mensajeCarga)

            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                if (maxWidth >= 600.dp) {
                    Row(
                        modifier = Modifier.widthIn(max = 1000.dp).fillMaxSize().padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).imePadding()) {
                            formulario()
                        }
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            item { TituloSeccion("Clientes registrados (${clientes.size})") }
                            items(clientes, key = { it.correo.lowercase() + it.nombre.lowercase() }) { cliente ->
                                TarjetaCliente(cliente, pedidos.count { it.cliente == cliente }, onLlamar, onEnviarCorreo)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().imePadding(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item { formulario() }
                        item { TituloSeccion("Clientes registrados (${clientes.size})") }
                        items(clientes, key = { it.correo.lowercase() + it.nombre.lowercase() }) { cliente ->
                            TarjetaCliente(cliente, pedidos.count { it.cliente == cliente }, onLlamar, onEnviarCorreo)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormularioCliente(
    nombre: String, onNombre: (String) -> Unit,
    correo: String, onCorreo: (String) -> Unit,
    telefono: String, onTelefono: (String) -> Unit,
    mostrarErrores: Boolean,
    habilitado: Boolean,
    onGuardar: () -> Unit
) {
    val telefonoFormateado = Validaciones.formatearTelefono(telefono)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TituloSeccion("Registrar cliente")
        CampoValidado(
            valor = nombre,
            onCambio = onNombre,
            etiqueta = "Nombre",
            esValido = Validaciones.esNombreValido(nombre),
            mensajeError = "Usa solo letras (mínimo 2)",
            mostrarErrorSiVacio = mostrarErrores,
            icono = Icons.Default.Person,
            capitalizacion = KeyboardCapitalization.Words
        )
        CampoValidado(
            valor = correo,
            onCambio = onCorreo,
            etiqueta = "Correo",
            esValido = Validaciones.esCorreoValido(correo),
            mensajeError = "Formato inválido. Ejemplo: nombre@dominio.com",
            mostrarErrorSiVacio = mostrarErrores,
            icono = Icons.Default.Email,
            tipoTeclado = KeyboardType.Email
        )
        CampoValidado(
            valor = telefono,
            onCambio = onTelefono,
            etiqueta = "Teléfono móvil",
            esValido = telefonoFormateado != null,
            mensajeError = "Usa un móvil chileno, ej: 9 1234 5678",
            mostrarErrorSiVacio = mostrarErrores,
            ayuda = telefonoFormateado?.let { "Se guardará como $it" } ?: "Ejemplo: 9 1234 5678",
            icono = Icons.Default.Phone,
            tipoTeclado = KeyboardType.Phone
        )
        Button(
            onClick = onGuardar,
            enabled = habilitado,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
        ) {
            Icon(Icons.Default.Check, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Registrar cliente")
        }
    }
}

@Composable
private fun TarjetaCliente(
    cliente: Cliente,
    cantidadPedidos: Int,
    onLlamar: (Cliente) -> Unit,
    onEnviarCorreo: (Cliente) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        cliente.nombre.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(cliente.nombre, fontWeight = FontWeight.Bold)
                Text(cliente.correo, style = MaterialTheme.typography.bodyMedium)
                Text(cliente.telefono, style = MaterialTheme.typography.bodyMedium)
                Text(
                    if (cantidadPedidos == 1) "1 pedido" else "$cantidadPedidos pedidos",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { onLlamar(cliente) }) {
                Icon(Icons.Default.Call, contentDescription = "Llamar a ${cliente.nombre}")
            }
            IconButton(onClick = { onEnviarCorreo(cliente) }) {
                Icon(Icons.Default.Email, contentDescription = "Escribir a ${cliente.nombre}")
            }
        }
    }
}
