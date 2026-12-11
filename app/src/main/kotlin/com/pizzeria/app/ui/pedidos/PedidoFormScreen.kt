package com.pizzeria.app.ui.pedidos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pizzeria.app.ui.componentes.CampoValidado
import com.pizzeria.app.ui.componentes.MostrarMensajes
import com.pizzeria.app.ui.componentes.PantallaBase
import com.pizzeria.app.ui.componentes.ProgresoCarga
import com.pizzeria.app.ui.componentes.TituloSeccion
import com.pizzeria.datos.modelo.Cliente
import com.pizzeria.datos.modelo.Pedido
import com.pizzeria.datos.modelo.Precios
import com.pizzeria.datos.modelo.Producto
import com.pizzeria.utilidades.Formato
import com.pizzeria.utilidades.Validaciones

/**
 * Formulario de pedido con OutlinedTextField y VALIDACIÓN EN TIEMPO REAL:
 * cada campo se revisa con cada tecla (módulo de utilidades) y el total se recalcula al instante.
 */
@Composable
fun PedidoFormScreen(
    onAtras: () -> Unit,
    onPedidoConfirmado: (Pedido) -> Unit,
    viewModel: PedidosViewModel = viewModel()
) {
    val clientes by viewModel.clientes.collectAsState()
    val catalogo = viewModel.catalogo

    var nombre by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var notas by rememberSaveable { mutableStateOf("") }
    var cantidades by rememberSaveable { mutableStateOf(List(catalogo.size) { 0 }) }
    var intentoConfirmar by rememberSaveable { mutableStateOf(false) }
    var menuClientes by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    MostrarMensajes(viewModel, snackbarHostState)

    // Cuando el ViewModel confirma el pedido, la Activity navega al listado.
    val confirmado = viewModel.pedidoConfirmado
    LaunchedEffect(confirmado) {
        if (confirmado != null) {
            viewModel.confirmacionAtendida()
            onPedidoConfirmado(confirmado)
        }
    }

    // Validaciones en tiempo real: se recalculan en cada recomposición, es decir, con cada tecla.
    val nombreValido = Validaciones.esNombreValido(nombre)
    val telefonoFormateado = Validaciones.formatearTelefono(telefono)
    val correoValido = Validaciones.esCorreoValido(correo)
    val direccionValida = Validaciones.esDireccionValida(direccion)
    val notasValidas = Validaciones.notasValidas(notas)
    val seleccion: Map<Producto, Int> = catalogo.zip(cantidades).filter { it.second > 0 }.toMap()
    val hayProductos = seleccion.isNotEmpty()
    val formularioValido = nombreValido && telefonoFormateado != null && correoValido &&
        direccionValida && notasValidas && hayProductos

    PantallaBase(titulo = "Nuevo pedido", onAtras = onAtras, snackbarHostState = snackbarHostState) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            ProgresoCarga(visible = viewModel.cargando, mensaje = viewModel.mensajeCarga)

            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxSize().imePadding(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item { TituloSeccion("Datos del cliente") }

                    if (clientes.isNotEmpty()) {
                        item {
                            Box {
                                OutlinedButton(onClick = { menuClientes = true }) {
                                    Icon(Icons.Default.Person, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Usar un cliente registrado")
                                }
                                DropdownMenu(expanded = menuClientes, onDismissRequest = { menuClientes = false }) {
                                    clientes.forEach { cliente ->
                                        DropdownMenuItem(
                                            text = { Text(cliente.nombre) },
                                            onClick = {
                                                nombre = cliente.nombre
                                                correo = cliente.correo
                                                telefono = cliente.telefono
                                                menuClientes = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        CampoValidado(
                            valor = nombre,
                            onCambio = { nombre = it },
                            etiqueta = "Nombre del cliente",
                            esValido = nombreValido,
                            mensajeError = "Usa solo letras (mínimo 2)",
                            mostrarErrorSiVacio = intentoConfirmar,
                            icono = Icons.Default.Person,
                            capitalizacion = KeyboardCapitalization.Words
                        )
                    }
                    item {
                        CampoValidado(
                            valor = telefono,
                            onCambio = { telefono = it },
                            etiqueta = "Teléfono móvil",
                            esValido = telefonoFormateado != null,
                            mensajeError = "Usa un móvil chileno, ej: 9 1234 5678",
                            mostrarErrorSiVacio = intentoConfirmar,
                            ayuda = telefonoFormateado?.let { "Se guardará como $it" } ?: "Ejemplo: 9 1234 5678",
                            icono = Icons.Default.Phone,
                            tipoTeclado = KeyboardType.Phone
                        )
                    }
                    item {
                        CampoValidado(
                            valor = correo,
                            onCambio = { correo = it },
                            etiqueta = "Correo",
                            esValido = correoValido,
                            mensajeError = "Formato inválido. Ejemplo: nombre@dominio.com",
                            mostrarErrorSiVacio = intentoConfirmar,
                            icono = Icons.Default.Email,
                            tipoTeclado = KeyboardType.Email
                        )
                    }
                    item {
                        CampoValidado(
                            valor = direccion,
                            onCambio = { direccion = it },
                            etiqueta = "Dirección de entrega",
                            esValido = direccionValida,
                            mensajeError = "Incluye calle y número, ej: Los Aromos 245",
                            mostrarErrorSiVacio = intentoConfirmar,
                            ayuda = "El repartidor llevará el pedido a esta dirección",
                            icono = Icons.Default.LocationOn,
                            capitalizacion = KeyboardCapitalization.Sentences
                        )
                    }
                    item {
                        CampoValidado(
                            valor = notas,
                            onCambio = { notas = it },
                            etiqueta = "Notas (opcional)",
                            esValido = notasValidas,
                            mensajeError = "Máximo ${Validaciones.LARGO_MAXIMO_NOTAS} caracteres (${notas.length})",
                            ayuda = "${notas.length}/${Validaciones.LARGO_MAXIMO_NOTAS}",
                            icono = Icons.Default.Edit,
                            capitalizacion = KeyboardCapitalization.Sentences,
                            lineas = 3
                        )
                    }

                    item { TituloSeccion("Productos") }
                    itemsIndexed(catalogo) { indice, producto ->
                        FilaCantidad(
                            producto = producto,
                            cantidad = cantidades[indice],
                            onCambiar = { nueva ->
                                cantidades = cantidades.toMutableList().also { it[indice] = nueva }
                            }
                        )
                    }
                    if (intentoConfirmar && !hayProductos) {
                        item {
                            Text(
                                "Agrega al menos un producto",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    item { TarjetaTotales(seleccion) }

                    item {
                        Button(
                            onClick = {
                                intentoConfirmar = true
                                if (formularioValido && telefonoFormateado != null) {
                                    viewModel.registrarPedido(
                                        cliente = Cliente(nombre.trim(), correo.trim(), telefonoFormateado),
                                        productos = seleccion,
                                        direccion = direccion,
                                        notas = notas
                                    )
                                }
                            },
                            enabled = !viewModel.cargando,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Confirmar pedido")
                        }
                    }
                    if (intentoConfirmar && !formularioValido) {
                        item {
                            Text(
                                "Revisa los campos marcados en rojo",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Producto con botones para restar o sumar unidades (0 a 100). */
@Composable
private fun FilaCantidad(producto: Producto, cantidad: Int, onCambiar: (Int) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(producto.nombre, style = MaterialTheme.typography.bodyLarge)
            Text(
                "${Formato.clp(producto.precio)} · ${producto.categoria.etiqueta}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        OutlinedButton(
            onClick = { if (cantidad > 0) onCambiar(cantidad - 1) },
            enabled = cantidad > 0,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.size(44.dp)
        ) {
            Text("-")
        }
        Text(
            text = cantidad.toString(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.width(40.dp)
        )
        OutlinedButton(
            onClick = { if (cantidad < Validaciones.RANGO_CANTIDAD.last) onCambiar(cantidad + 1) },
            enabled = cantidad < Validaciones.RANGO_CANTIDAD.last,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.size(44.dp)
        ) {
            Text("+")
        }
    }
}

/** Subtotal, descuento y total, calculados en vivo con la lógica del módulo de datos. */
@Composable
private fun TarjetaTotales(seleccion: Map<Producto, Int>) {
    Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Subtotal: ${Formato.clp(Precios.subtotal(seleccion))}")
            Text(
                "Descuento (más de ${Precios.PIZZAS_PARA_DESCUENTO} pizzas): -${Formato.clp(Precios.descuento(seleccion))}",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "Total: ${Formato.clp(Precios.total(seleccion))}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
