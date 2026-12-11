package com.pizzeria.app.componentes

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.pizzeria.datos.modelo.Pedido
import com.pizzeria.datos.repositorio.RepositorioPizzeria

/**
 * CONTENT PROVIDER de pedidos (solo lectura).
 *
 * Permite que otras aplicaciones (por ejemplo, un sistema de gestión externo) consulten
 * la lista de pedidos:
 *  - content://com.pizzeria.app.provider/pedidos        -> todos los pedidos
 *  - content://com.pizzeria.app.provider/pedidos/P-001  -> un pedido
 *
 * En el AndroidManifest está protegido con el permiso propio
 * "com.pizzeria.app.permission.LEER_PEDIDOS" (protectionLevel = signature).
 */
class PedidosProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val repositorio = RepositorioPizzeria.instancia
        val pedidos = when (uriMatcher.match(uri)) {
            CODIGO_PEDIDOS -> repositorio.pedidos.value
            CODIGO_PEDIDO -> listOfNotNull(uri.lastPathSegment?.let { repositorio.buscarPedido(it) })
            else -> throw IllegalArgumentException("URI no soportada: $uri")
        }

        val columnas: Array<String> = projection?.let { arrayOf(*it) } ?: COLUMNAS
        val cursor = MatrixCursor(columnas, pedidos.size)
        pedidos.forEachIndexed { indice, pedido ->
            cursor.addRow(columnas.map { columna -> valorDeColumna(pedido, indice, columna) })
        }
        // Avisa al cursor cuando los pedidos cambian (PizzeriaApplication llama a notifyChange).
        context?.let { cursor.setNotificationUri(it.contentResolver, uri) }
        return cursor
    }

    override fun getType(uri: Uri): String? = when (uriMatcher.match(uri)) {
        CODIGO_PEDIDOS -> "vnd.android.cursor.dir/vnd.$AUTHORITY.pedido"
        CODIGO_PEDIDO -> "vnd.android.cursor.item/vnd.$AUTHORITY.pedido"
        else -> null
    }

    // Los pedidos solo se modifican desde la app: el Provider es de solo lectura.
    override fun insert(uri: Uri, values: ContentValues?): Uri? =
        throw UnsupportedOperationException("PedidosProvider es de solo lectura")

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = throw UnsupportedOperationException("PedidosProvider es de solo lectura")

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("PedidosProvider es de solo lectura")

    private fun valorDeColumna(pedido: Pedido, indice: Int, columna: String): Any? = when (columna) {
        COLUMNA_ID -> (indice + 1).toLong()
        COLUMNA_ID_PEDIDO -> pedido.id
        COLUMNA_CLIENTE -> pedido.cliente.nombre
        COLUMNA_CORREO -> pedido.cliente.correo
        COLUMNA_TELEFONO -> pedido.cliente.telefono
        COLUMNA_DIRECCION -> pedido.direccion
        COLUMNA_ESTADO -> pedido.estado.etiqueta
        COLUMNA_PRODUCTOS -> pedido.resumenProductos()
        COLUMNA_TOTAL -> pedido.total
        COLUMNA_REPARTIDOR -> pedido.repartidor
        COLUMNA_HORA -> pedido.hora
        else -> throw IllegalArgumentException("Columna desconocida: $columna")
    }

    companion object {
        const val AUTHORITY = "com.pizzeria.app.provider"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/pedidos")

        const val COLUMNA_ID = "_id"
        const val COLUMNA_ID_PEDIDO = "id_pedido"
        const val COLUMNA_CLIENTE = "cliente"
        const val COLUMNA_CORREO = "correo"
        const val COLUMNA_TELEFONO = "telefono"
        const val COLUMNA_DIRECCION = "direccion"
        const val COLUMNA_ESTADO = "estado"
        const val COLUMNA_PRODUCTOS = "productos"
        const val COLUMNA_TOTAL = "total"
        const val COLUMNA_REPARTIDOR = "repartidor"
        const val COLUMNA_HORA = "hora"

        val COLUMNAS = arrayOf(
            COLUMNA_ID, COLUMNA_ID_PEDIDO, COLUMNA_CLIENTE, COLUMNA_CORREO, COLUMNA_TELEFONO,
            COLUMNA_DIRECCION, COLUMNA_ESTADO, COLUMNA_PRODUCTOS, COLUMNA_TOTAL, COLUMNA_REPARTIDOR, COLUMNA_HORA
        )

        private const val CODIGO_PEDIDOS = 1
        private const val CODIGO_PEDIDO = 2

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, "pedidos", CODIGO_PEDIDOS)
            addURI(AUTHORITY, "pedidos/*", CODIGO_PEDIDO)
        }
    }
}
