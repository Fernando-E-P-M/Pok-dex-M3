# 📱 Práctica de Interfaces Móviles: DragoniteDex M3 (Android Studio)

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84)
![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4)
![Design](https://img.shields.io/badge/Design-Material%203%20%26%20Material%20You-FF6F00)
![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20Repository-2E7D32)

---

## 📌 Resumen del Proyecto

Este repositorio contiene la solución completa a la **Práctica de Interfaces Móviles**, consistente en el diseño, arquitectura, maquetado e implementación en **Android Studio** de una aplicación **DragoniteDex Móvil**, construida con **Jetpack Compose**, **Material 3 / Material You**, **Retrofit**, **Coil** y una arquitectura **Offline-First / Cache-First**, priorizando a **#149 Dragonite** y su línea evolutiva (**#148 Dragonair** y **#147 Dratini**).

---

## 🎯 Fases del Desarrollo

### 1️⃣ Fase de Investigación y Arquitectura

- **Patrón Arquitectónico:** MVVM (Model-View-ViewModel) + Repository Pattern (Fuente Única de Verdad).
- **Estrategia de Datos:** Offline-First / Cache-First con actualización reactiva mediante `StateFlow` y Corrutinas de Kotlin.
- **Stack Tecnológico:**
  - **Lenguaje:** Kotlin 2.2.10
  - **UI Toolkit:** Jetpack Compose + Material 3 + Material You (Dynamic Colors)
  - **Red:** Retrofit + OkHttp Logging Interceptor (`DragoniteApiService`)
  - **Imágenes:** Coil Compose (Carga asíncrona de sprites y artwork oficial)
  - **Persistencia & Caché:** `SharedPreferences` + Gson (`DragoniteCacheManager`) + respaldo precargado de la línea de Dragonite

### Diagrama de Arquitectura

```text
[PokeAPI REST] ────────(Retrofit / OkHttp)────────┐
                                                   ├──> [DragoniteRepository] ──(StateFlow)──> [DragoniteViewModel] <──(User Events)── [DragoniteHomeScreen]
[DragoniteCacheManager] ──(JSON / SharedPrefs)───┘


✏️ 2️⃣ Bocetos

+-------------------------------------------------------+
| [O] DragoniteDex M3                 [Grid/List] [<3]  |
+-------------------------------------------------------+
| [Cloud] Caché Local / Servidor en Vivo         [Sync] |
+-------------------------------------------------------+
| [Q] Buscar por nombre o #ID...                 [X]    |
+-------------------------------------------------------+
| [v] Filtrar Tipo (Spinner M3: Todos/Dragon/Flying)    |
+-------------------------------------------------------+
| (X) Todas  ( ) Kanto  ( ) Johto  ( ) Hoenn            |
+-------------------------------------------------------+
| #149 Dragonite [<3]  |  #148 Dragonair [<3]            |
| [Dragon] [Flying]    |  [Dragon]                        |
+-------------------------------------------------------+

+-----------------------------------+
| #149                 [<3]  [ X ]  |
|       ( DRAGONITE ARTWORK )       |
|             Dragonite             |
|         [Dragon] [Flying]         |
| Peso: 210.0 kg | Altura: 2.2 m    |
| Región: Kanto                     |
| HP 91 | Atk 134 | Def 95 | SpA 100|
+-----------------------------------+

📐 3️⃣ Esquemas Estructurales (Wireframes)
TopAppBar: Título centrado con selector de vista (LazyVerticalGrid de 2 columnas / LazyColumn) y conmutador de favoritos.

Header de Estado de Caché: Tarjeta con elevación tonal que muestra el estado de conectividad y la hora exacta de sincronización.

Barra de Búsqueda Reactiva: OutlinedTextField con búsqueda por nombre o #ID (ej. 149, Dragonite) y botón para limpiar.

Spinner M3 de Tipos: ExposedDropdownMenuBox poblado dinámicamente según los datos cargados.

Fila de Chips de Regiones: LazyRow con FilterChip seleccionables y botón Limpiar Filtros.

🎨 4️⃣ Maquetado Visual (Mockups)
Paleta de Colores Material 3 / Material You:

Dragón: #FF6A1B9A

Volador: #FF0288D1

Fuego: #FFFF5722

Agua: #FF2196F3

Planta: #FF4CAF50

Eléctrico: #FFFFEB3B

Tipografía: Material Theme Typography (HeadlineSmall, TitleMedium, LabelSmall).

Formas y Elevación: Corner Radius 12.dp a 16.dp, Tonal Elevation 2.dp - 6.dp.

🚀 5️⃣ 3 Propuestas de Mejora Implementadas
Interfaz de Usuario Moderna con Material 3 y Material You:

Alternancia dinámica entre cuadrícula y lista, insignias por tipo (PokemonTypeBadge) y ModalBottomSheet con barras animadas (LinearProgressIndicator).

Filtrado Combinado y Spinner Dinámico:

Llenado automático de tipos desde los Pokémon cargados, búsqueda por #ID o nombre, filtros por región/favoritos y limpieza rápida.

Caché Offline-First y Priorización de Línea Evolutiva:

Lectura inmediata desde DragoniteCacheManager, marca de última actualización, respaldo de #149 Dragonite / #148 Dragonair / #147 Dratini y recarga manual.
