# PizzeriaApp

Aplicación Android (Kotlin + Jetpack Compose) de la **Semana 7**: reestructuración
del proyecto siguiendo el patrón **MVVM**, con capa de **repositorios** (interfaces)
y aplicación de **SOLID** y **KISS**.

## Estado

Semana 7: reestructuración arquitectónica sobre la base funcional de las semanas
4-6 (animaciones, menú, progreso, formularios, carrito, estados de pedido). No se
agregó funcionalidad nueva de negocio; el objetivo es la calidad y organización
del código.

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
  - `ClienteRepositorio`: `listar(): List<Cliente>` y `registrar(cliente: Cliente): Cliente`
    (la API real de `Pizzeria` nunca devuelve null al registrar).
  - `ProductoRepositorio`: `listar(): List<Producto>`.
  - `PedidoRepositorio`: `listar(): List<Pedido>`,
    `registrar(cliente, items, notas): Pedido?` y `marcarEnviado(pedido): Boolean`.
- **Implementaciones**: `PizzeriaClienteRepositorio`, `PizzeriaProductoRepositorio`
  y `PizzeriaPedidoRepositorio`. Envuelven `DatosDemo.instancia` (`Pizzeria`) de
  `:datos` y son el único código fuera de `:datos` que conoce esa clase. Cada una
  permite inyectar una `Pizzeria` distinta para las pruebas.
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
    `nombreUltimoCliente`) y `actualizar()`. Depende de `ClienteRepositorio` y
    `PedidoRepositorio`.
  - `RegistroViewModel`: formularios de cliente y pedido/carrito (validación por
    campo, carrito, selección de cliente, mensajes, flag de registro). Depende de
    `ClienteRepositorio`, `ProductoRepositorio` y `PedidoRepositorio`. Expone
    además `zonas` y, tras un registro exitoso, invoca el callback
    `alCambiarDatos` para que `MainViewModel.actualizar()` refresque los totales.
  - `ConsultaViewModel`: listado de productos (`ProductoRepositorio`).
  - `ClientesViewModel`: listado de clientes (`ClienteRepositorio`).
  - `PedidosViewModel`: pedidos agrupados en `pedidosActivos` y
    `pedidosEnviados` (`PedidoRepositorio`), más `marcarEnviado()`.
  - `NavegacionViewModel`: navegación y carga simulada, sin repositorio.
- `pantallas/` — Composables que reciben los ViewModels y renderizan su estado.
  La lógica de dominio quedó fuera: el rango de cantidades se aplica en
  `RegistroViewModel.actualizarCantidad`, el agrupamiento de pedidos en
  `PedidosViewModel` y las zonas en `RegistroViewModel`.
- `navegacion/`, `componentes/`, `theme/` — sin cambios de rol respecto a la
  semana 6.
- Todos los ViewModels con constructor se crean con `viewModel { ... }` y
  `RepositorioProvider` como parámetro por defecto de cada pantalla.

## Principios aplicados

- **SRP** — cada clase de `:repositorio` y cada ViewModel tiene una única razón
  de cambio (acceso a un tipo de dato, o presentación de una pantalla).
- **Inversión de dependencias (parte de SOLID)** — los ViewModels dependen de
  interfaces (`ClienteRepositorio`, etc.), nunca de `Pizzeria`, `DatosDemo` ni de
  las implementaciones concretas.
- **KISS** — sin librerías de inyección de dependencias, sin Navigation Compose;
  las Views permanecen composables simples sin lógica propia.

## Pruebas

```
./gradlew test                        # unitarias JVM (:utilidades, :datos, :repositorio, :ui)
./gradlew :app:compileDebugAndroidTestKotlin
./gradlew connectedDebugAndroidTest   # instrumentadas (:app, requiere emulador)
```

- `:repositorio`: `RepositoriosTest` cubre listar/registrar clientes, catálogo,
  registro de pedidos y transición a enviado, además del provider compartido.
- `:ui`: `MainViewModelTest`, `RegistroViewModelTest`, `ConsultaViewModelTest`,
  `ClientesViewModelTest` y `PedidosViewModelTest` usan fakes en memoria
  (`RepositoriosFake`) junto con `MainDispatcherRule` e `InstantTaskExecutorRule`.
- `:app` conserva sus pruebas instrumentadas de navegación y progreso; los
  ViewModels del test de progreso se construyen con `RepositorioProvider`.

## Notas

- `DatosDemo` sigue siendo la fuente única de datos de demostración, ahora
  accedida solo a través de `:repositorio` (fuera de `:datos`).
- Se requiere API 26+ en ejecución por `java.time.LocalDate` (`:app` aplica
  desugaring para API 24/25) — sin cambios respecto a semanas anteriores.
