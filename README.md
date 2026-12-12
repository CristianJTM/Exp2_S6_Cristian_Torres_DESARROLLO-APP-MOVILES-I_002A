# PizzeriaApp

Aplicación Android (Kotlin + Jetpack Compose) de la **Semana 7**: reestructuración
del proyecto siguiendo el patrón **MVVM**, con capa de **repositorios** (interfaces)
y aplicación de **SOLID** y **KISS**.

## Estado

Semana 7: reestructuración arquitectónica sobre la base funcional de las semanas
4-6 (animaciones, menú, progreso, formularios, carrito, estados de pedido). No se
agregó funcionalidad nueva de negocio; el objetivo es la calidad y organización
del código.

Como evolución posterior a la entrega, los repositorios exponen su estado con
`StateFlow` y los ViewModels lo observan: se eliminaron los refrescos manuales
(`actualizar()`) y el callback `alCambiarDatos`.

## Patrón MVVM aplicado

| Componente | Dónde vive | Qué contiene |
|---|---|---|
| **Model** | `:datos` + `:repositorio` | Entidades de dominio, lógica de negocio (`:datos`) y la abstracción de acceso a datos vía interfaces (`:repositorio`) |
| **ViewModel** | `:ui/viewmodel/` | `MainViewModel`, `RegistroViewModel`, `ConsultaViewModel`, `ClientesViewModel`, `PedidosViewModel`, `NavegacionViewModel` |
| **View** | `:ui/pantallas/` y `:ui/componentes/` | Composables de Jetpack Compose, sin lógica de negocio |

## Estructura modular

```
PizzeriaApp/
├── app/          # :app — host mínimo
├── utilidades/   # :utilidades — Kotlin/JVM puro
├── datos/        # :datos — Kotlin/JVM puro (entidades + lógica de negocio)
├── repositorio/  # :repositorio — Kotlin/JVM puro (interfaces + implementaciones)
└── ui/           # :ui — Android library con Compose (Views + ViewModels)
```

Dependencias reales entre módulos:

```
:app → :ui → :repositorio → :datos → :utilidades
              └──────────────→ :utilidades   (formateo y validaciones)
```

`:ui` declara `api(project(":repositorio"))` y `implementation(project(":utilidades"))`.
Ya **no** declara dependencia directa de `:datos`: las entidades llegan por
`:repositorio`, que las expone con `api(project(":datos"))`. La configuración `api`
también permite que el `androidTest` de `:app` instancie los ViewModels con
`RepositorioProvider`.

### `:repositorio` (Kotlin puro, nuevo esta semana)

`repositorio/src/main/java/com/duoc/pizzeriaapp/repositorio/`

- **Interfaces**:
  - `ClienteRepositorio`: `clientes: StateFlow<List<Cliente>>` y
    `registrar(cliente: Cliente): Cliente` (la API real de `Pizzeria` nunca
    devuelve null al registrar).
  - `ProductoRepositorio`: `productos: StateFlow<List<Producto>>`.
  - `PedidoRepositorio`: `pedidos: StateFlow<List<Pedido>>`,
    `registrar(cliente, items, notas): Pedido?` y `marcarEnviado(pedido): Boolean`.
- **Implementaciones**: `PizzeriaClienteRepositorio`, `PizzeriaProductoRepositorio`
  y `PizzeriaPedidoRepositorio`. Envuelven `DatosDemo.instancia` (`Pizzeria`) de
  `:datos` y son el único código fuera de `:datos` que conoce esa clase. Cada una
  permite inyectar una `Pizzeria` distinta para las pruebas.
- **Estado observable**: cada implementación mantiene un `MutableStateFlow`
  privado y publica un `StateFlow` inmutable. `registrar()` y `marcarEnviado()`
  actualizan el flujo cuando la operación tiene éxito. Como los `Pedido` del
  dominio se mutan en el lugar, el repositorio de pedidos publica una copia
  inmutable de cada pedido para que `StateFlow` detecte el cambio de estado; al
  marcar enviado se resuelve la instancia canónica por `id`.
- **Punto de ensamblado**: `RepositorioProvider` expone las tres instancias
  tipadas por interfaz (`clientes`, `productos`, `pedidos`), compartiendo la misma
  fuente. Inyección manual, sin Hilt/Koin.

Solo se envolvieron las operaciones que los ViewModels usan realmente. El resto
de la API de `Pizzeria` (`verificarDisponibilidad`, `asignarRepartidor`,
`obtenerPedido`, `generarReporte`, etc.) permanece en `:datos` sin pasar por la
capa de repositorios.

### `:datos` (sin cambios de API pública)

Mismo contenido que la semana 6: `modelo/`, `servicio/` (incluido `DatosDemo`),
`DatosUtil.kt`. No se modifica su API. `leerResumen()` sigue existiendo, aunque
`:ui` ya no lo usa: `MainViewModel` calcula los totales desde los repositorios.

### `:ui` (reestructurado)

`ui/src/main/java/com/duoc/pizzeriaapp/ui/`

- `viewmodel/`
  - `MainViewModel`: solo totales (`totalClientes`, `totalPedidos`,
    `nombreUltimoCliente`). Combina los flujos de `ClienteRepositorio` y
    `PedidoRepositorio` y publica los totales sin método de refresco manual.
  - `RegistroViewModel`: formularios de cliente y pedido/carrito (validación por
    campo, carrito, selección de cliente, mensajes, flag de registro). Depende de
    `ClienteRepositorio`, `ProductoRepositorio` y `PedidoRepositorio`. Observa el
    flujo de clientes para mantener la lista y la selección válida; no usa
    callbacks ni refrescos manuales. Expone además `zonas`.
  - `ConsultaViewModel`: listado de productos observando `ProductoRepositorio`.
  - `ClientesViewModel`: listado de clientes observando `ClienteRepositorio`.
  - `PedidosViewModel`: pedidos agrupados en `pedidosActivos` y
    `pedidosEnviados` a partir del flujo de `PedidoRepositorio`; expone
    `marcarEnviado()` y `puedeMarcarEnviado()`.
  - `NavegacionViewModel`: navegación y carga simulada, sin repositorio.
- `pantallas/` — Composables que reciben los ViewModels y renderizan su estado.
  La lógica de dominio quedó fuera: el rango de cantidades se aplica en
  `RegistroViewModel.actualizarCantidad`, el agrupamiento de pedidos en
  `PedidosViewModel` y las zonas en `RegistroViewModel`.
- `navegacion/`, `componentes/`, `theme/` — sin cambios de rol respecto a la
  semana 6.
- Todos los ViewModels con constructor se crean con `viewModel { ... }` y
  `RepositorioProvider` como parámetro por defecto de cada pantalla.

## Flujo reactivo

```
Pizzeria / DatosDemo (:datos)
    └── Repositorio (:repositorio)  MutableStateFlow → StateFlow
            └── ViewModel (:ui)      collect en viewModelScope → LiveData
                    └── View (:ui)   observeAsState
```

- Las altas de clientes se reflejan en `MainViewModel`, `ClientesViewModel` y
  `RegistroViewModel` sin que ninguna pantalla llame a `actualizar()`.
- Un pedido nuevo o un cambio de estado actualiza automáticamente
  `MainViewModel` y `PedidosViewModel`.
- `PantallaPedidos` ya no repite la regla de negocio: consume
  `PedidosViewModel.puedeMarcarEnviado()`.

## Principios aplicados

- **SRP** — cada clase de `:repositorio` y cada ViewModel tiene una única razón
  de cambio (acceso a un tipo de dato, o presentación de una pantalla).
- **Inversión de dependencias (parte de SOLID)** — los ViewModels dependen de
  interfaces (`ClienteRepositorio`, etc.), nunca de `Pizzeria`, `DatosDemo` ni de
  las implementaciones concretas.
- **KISS** — sin librerías de inyección de dependencias, sin Navigation Compose;
  las Views permanecen composables simples sin lógica propia.

## Evidencias

`Capturas_Semana7/`:

| Archivo | Contenido |
|---|---|
| `1. Estructura modular del proyecto en Android Studio.png` | Vista Project con los cinco módulos |
| `2. Paquete repositorio con interfaces e implementaciones.png` | Interfaces, implementaciones y `RepositorioProvider` |
| `3. ViewModels de la capa ui.png` | `MainViewModel`, `RegistroViewModel`, `ConsultaViewModel`, etc. |
| `4. Pedidos con Marcar enviado habilitado y deshabilitado.png` | Regla de habilitación delegada en `PedidosViewModel` |
| `5. Tests unitarios en verde.png` | Ejecución de la suite unitaria |

Totales de la suite unitaria (`.\gradlew.bat test --rerun-tasks`):

| Módulo | Tests |
|---|---|
| `:utilidades` | 14 |
| `:datos` | 15 |
| `:repositorio` | 7 |
| `:ui` | 23 |
| `:app` | 1 |
| **Total** | **60 / 60, 0 fallos** |

Pendiente de captura manual (requiere emulador): pantalla Resumen en ejecución,
carrito con cantidad normalizada (`1 → 0 → 1`) y ejecución de
`connectedDebugAndroidTest`.

## Pruebas

```
./gradlew test                        # unitarias JVM (:utilidades, :datos, :repositorio, :ui)
./gradlew :app:compileDebugAndroidTestKotlin
./gradlew connectedDebugAndroidTest   # instrumentadas (:app, requiere emulador)
```

- `:repositorio`: `RepositoriosTest` cubre el estado publicado de clientes,
  catálogo, registro de pedidos, transición a enviado y el provider compartido.
- `:ui`: `MainViewModelTest`, `RegistroViewModelTest`, `ConsultaViewModelTest`,
  `ClientesViewModelTest` y `PedidosViewModelTest` usan fakes en memoria
  (`RepositoriosFake`) que publican `StateFlow`, junto con `MainDispatcherRule` e
  `InstantTaskExecutorRule`. Se verifica que los ViewModels reaccionan a nuevas
  emisiones sin llamar a métodos de refresco.
- `:app` conserva sus pruebas instrumentadas de navegación y progreso; los
  ViewModels del test de progreso se construyen con `RepositorioProvider`.

## Notas

- `DatosDemo` sigue siendo la fuente única de datos de demostración, ahora
  accedida solo a través de `:repositorio` (fuera de `:datos`).
- Se requiere API 26+ en ejecución por `java.time.LocalDate` (`:app` aplica
  desugaring para API 24/25) — sin cambios respecto a semanas anteriores.
