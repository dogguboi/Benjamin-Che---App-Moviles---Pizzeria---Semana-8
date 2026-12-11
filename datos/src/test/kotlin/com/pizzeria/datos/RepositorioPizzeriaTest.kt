package com.pizzeria.datos

import com.pizzeria.datos.modelo.Categoria
import com.pizzeria.datos.modelo.Cliente
import com.pizzeria.datos.modelo.EstadoPedido
import com.pizzeria.datos.modelo.Precios
import com.pizzeria.datos.modelo.Producto
import com.pizzeria.datos.modelo.ResumenPizzeria
import com.pizzeria.datos.repositorio.RepositorioPizzeria
import com.pizzeria.datos.repositorio.ResultadoDespacho
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de la lógica de negocio: registro, cambios de estado, despacho y entrega.
 * Es la misma lógica que usan las pantallas, el Service y el Content Provider.
 */
class RepositorioPizzeriaTest {

    private fun nuevoRepositorio() = RepositorioPizzeria(retardoMs = 0, reloj = { "12:00:00" })

    private val maria = Cliente("María Soto", "maria@correo.cl", "+56 9 5512 3456")

    @Test
    fun datosInicialesDeLaPizzeria() {
        val repo = nuevoRepositorio()
        assertEquals(2, repo.clientes.value.size)
        assertEquals(2, repo.pedidos.value.size)
        assertEquals(3, repo.repartidores.value.size)
        assertEquals(6, repo.catalogo.size)
    }

    @Test
    fun registrarPedidoAsignaIdCorrelativoYRegistraAlClienteNuevo() = runBlocking {
        val repo = nuevoRepositorio()
        val pedido = repo.registrarPedido(maria, mapOf(repo.catalogo[0] to 1), "Los Aromos 245", "  ")
        assertEquals("P-003", pedido.id)
        assertEquals(EstadoPedido.EN_PREPARACION, pedido.estado)
        assertNull(pedido.notas)
        assertTrue(maria in repo.clientes.value)
        assertEquals(3, repo.pedidos.value.size)
    }

    @Test
    fun registrarPedidoDeClienteExistenteNoLoDuplica() = runBlocking {
        val repo = nuevoRepositorio()
        val juanitoEscritoDistinto = Cliente("juanito pérez", "JUAN.PEREZ@yahoo.com", "+56 9 0000 0000")
        repo.registrarPedido(juanitoEscritoDistinto, mapOf(repo.catalogo[2] to 1), "Los Aromos 245", null)
        assertEquals(2, repo.clientes.value.size)
    }

    @Test
    fun pedidoSinProductosODireccionInvalidaSeRechaza() {
        val repo = nuevoRepositorio()
        runBlocking {
            assertThrows(IllegalArgumentException::class.java) {
                runBlocking { repo.registrarPedido(maria, emptyMap(), "Los Aromos 245", null) }
            }
            assertThrows(IllegalArgumentException::class.java) {
                runBlocking { repo.registrarPedido(maria, mapOf(repo.catalogo[0] to 1), "sin número", null) }
            }
        }
        assertEquals(2, repo.pedidos.value.size)
    }

    @Test
    fun clienteDuplicadoNoSeRegistra() = runBlocking {
        val repo = nuevoRepositorio()
        assertTrue(repo.registrarCliente(maria))
        assertFalse(repo.registrarCliente(Cliente("MARÍA SOTO", "maria@correo.cl", "+56 9 1111 1111")))
        assertEquals(3, repo.clientes.value.size)
    }

    @Test
    fun despachoAsignaAlRepartidorDisponibleMasCercano() {
        val repo = nuevoRepositorio()
        val resultado = repo.despacharPedido("P-002")
        assertTrue(resultado is ResultadoDespacho.Despachado)
        resultado as ResultadoDespacho.Despachado
        assertEquals("Valentina Soto", resultado.repartidor.nombre) // 0,8 km: la más cercana
        assertEquals(EstadoPedido.EN_CAMINO, repo.buscarPedido("P-002")?.estado)
        assertFalse(repo.repartidores.value.first { it.id == "R-2" }.disponible)
    }

    @Test
    fun soloSeDespachanPedidosListos() {
        val repo = nuevoRepositorio()
        assertTrue(repo.despacharPedido("P-001") is ResultadoDespacho.NoDisponible)
        assertTrue(repo.despacharPedido("P-999") is ResultadoDespacho.NoDisponible)
    }

    @Test
    fun sinRepartidoresLibresNoSePuedeDespachar() = runBlocking {
        val repo = nuevoRepositorio()
        repeat(3) { indice ->
            val pedido = repo.registrarPedido(maria, mapOf(repo.catalogo[indice] to 1), "Los Aromos 24$indice", null)
            repo.marcarListo(pedido.id)
            assertTrue(repo.despacharPedido(pedido.id) is ResultadoDespacho.Despachado)
        }
        assertEquals(ResultadoDespacho.SinRepartidores, repo.despacharPedido("P-002"))
    }

    @Test
    fun entregarPedidoLiberaAlRepartidor() {
        val repo = nuevoRepositorio()
        repo.despacharPedido("P-002")
        val entregado = repo.marcarEntregado("P-002")
        assertNotNull(entregado)
        assertEquals(EstadoPedido.ENTREGADO, entregado?.estado)
        val valentina = repo.repartidores.value.first { it.id == "R-2" }
        assertTrue(valentina.disponible)
        assertEquals(1, valentina.entregasHoy)
        assertNull(repo.marcarEntregado("P-002")) // ya estaba entregado
    }

    @Test
    fun soloSeCancelaAntesDeSalirAReparto() {
        val repo = nuevoRepositorio()
        assertEquals(EstadoPedido.CANCELADO, repo.cancelarPedido("P-001")?.estado)
        repo.despacharPedido("P-002")
        assertNull(repo.cancelarPedido("P-002"))
        assertNull(repo.marcarListo("P-001")) // un pedido cancelado no avanza
    }

    @Test
    fun sincronizacionCuentaPedidosActivos() {
        val repo = nuevoRepositorio()
        repo.cancelarPedido("P-001")
        assertEquals(1, repo.registrarSincronizacion())
        assertEquals("12:00:00", repo.ultimaSincronizacion.value)
    }

    @Test
    fun resumenSeCalculaConLosDatosActuales() {
        val repo = nuevoRepositorio()
        repo.despacharPedido("P-002")
        val resumen = ResumenPizzeria.calcular(repo.clientes.value, repo.pedidos.value, repo.repartidores.value)
        assertEquals(2, resumen.totalClientes)
        assertEquals(2, resumen.pedidosActivos)
        assertEquals(1, resumen.pedidosEnCamino)
        assertEquals("Enrique Fuentealba", resumen.ultimoCliente)
        assertEquals(2, resumen.repartidoresDisponibles)
    }

    @Test
    fun descuentoDelDiezPorCientoConMasDeTresPizzas() {
        val pizza = Producto("Cuatro Quesos", Categoria.PIZZA, 12990)
        val bebida = Producto("Bebida 1.5 L", Categoria.BEBIDA, 2500)
        assertEquals(0, Precios.descuento(mapOf(pizza to 3)))
        assertEquals(5196, Precios.descuento(mapOf(pizza to 4)))
        assertEquals(0, Precios.descuento(mapOf(pizza to 2, bebida to 10)))
        assertEquals(46764, Precios.total(mapOf(pizza to 4)))
    }

    @Test
    fun textoParaCompartirIncluyeLosDatosDelPedido() {
        val repo = nuevoRepositorio()
        val texto = repo.buscarPedido("P-001")!!.textoParaCompartir()
        assertTrue(texto.contains("Pedido P-001"))
        assertTrue(texto.contains("Juanito Pérez"))
        assertTrue(texto.contains("Total: \$28.480"))
    }
}
