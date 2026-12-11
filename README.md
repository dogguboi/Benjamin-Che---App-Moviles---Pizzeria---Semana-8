# PizzeriaApp - Aplicando Android UI (Semana 8)

Aplicación Android en Kotlin, Jetpack Compose y Material Theme 3 para gestionar los pedidos,
clientes y repartidores de una pizzería. Esta versión completa la app con los componentes
fundamentales de Android: **Activities, Service, Content Provider y Broadcast Receiver**, además
de intents explícitos, implícitos y un Intent Filter.

Todas las partes comparten la misma instancia de `RepositorioPizzeria`, que expone los datos como
`StateFlow`: cuando el Service marca un pedido como entregado, el listado, el resumen y la pantalla
de repartidores se actualizan solos. Los datos viven en memoria mientras la app está abierta.

## Evidencias
Las capturas de pantalla estaran en la carpeta `capturas/`.