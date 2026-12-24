# Práctica de Interfaces Móviles: DragoniteDex M3

Proyecto Android en Kotlin + Jetpack Compose + Material 3 / Material You con arquitectura MVVM + Repository, priorizando **#149 Dragonite** y su línea evolutiva (**#148 Dragonair**, **#147 Dratini**).

## Capturas esperadas en imagenes/
- imagenes/carga_inicial.png
- imagenes/principal_dragonite.png
- imagenes/detalle_dragonite.png
- imagenes/busqueda_filtros.png

## Propuestas de mejora implementadas
1. Interfaz: alternancia entre cuadrícula (LazyVerticalGrid) y lista (LazyColumn), badges por tipo y ficha de detalle con barras animadas.
2. Filtrado y Spinner: ExposedDropdownMenuBox dinámico, búsqueda por nombre o #ID, filtros por región y botón de limpiar.
3. Caché y sincronización: estrategia Cache-First con DragoniteCacheManager, respaldo de la línea de Dragonite y recarga manual.