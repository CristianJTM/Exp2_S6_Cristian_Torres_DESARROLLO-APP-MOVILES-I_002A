package com.duoc.pizzeriaapp.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.duoc.pizzeriaapp.ui.componentes.FilaCarrito
import com.duoc.pizzeriaapp.ui.componentes.ProductoDropdown
import com.duoc.pizzeriaapp.ui.componentes.SelectorCliente
import com.duoc.pizzeriaapp.ui.viewmodel.RegistroViewModel

// Formulario de pedido: selector de cliente, catálogo y carrito.
@Composable
internal fun FormularioPedido(viewModel: RegistroViewModel) {
    val carrito by viewModel.carrito.observeAsState(emptyList())
    val clientes by viewModel.clientes.observeAsState(emptyList())
    val clienteSeleccionado by viewModel.clienteSeleccionado.observeAsState()
    val registrando by viewModel.registrando.observeAsState(false)

    // Catálogo de solo lectura expuesto por el ViewModel.
    val productos = viewModel.productos

    var productoSeleccionado by rememberSaveable { mutableStateOf("") }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Registrar pedido", style = MaterialTheme.typography.titleMedium)

            if (clientes.isEmpty()) {
                Text(
                    text = "Primero registra un cliente.",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            SelectorCliente(
                clientes = clientes,
                seleccionado = clienteSeleccionado,
                onClienteSeleccionado = { viewModel.seleccionarCliente(it) }
            )

            clienteSeleccionado?.let { cliente ->
                Text(
                    text = "Pedido para: ${cliente.nombre} — ${cliente.zona}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            ProductoDropdown(
                productos = productos,
                seleccionado = productoSeleccionado,
                onProductoSeleccionado = { productoSeleccionado = it }
            )

            val productoElegido = productos.firstOrNull { it.nombre == productoSeleccionado }
            Button(
                onClick = { productoElegido?.let { viewModel.agregarAlCarrito(it) } },
                enabled = productoElegido != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agregar")
            }

            if (carrito.isEmpty()) {
                Text(
                    text = "El pedido está vacío. Agrega productos.",
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                carrito.forEach { item ->
                    FilaCarrito(
                        item = item,
                        onIncrementar = { viewModel.incrementar(item.producto) },
                        onDecrementar = { viewModel.decrementar(item.producto) },
                        onCambiarCantidad = { texto ->
                            viewModel.actualizarCantidad(item.producto, texto)
                        }
                    )
                }
            }

            Button(
                onClick = { viewModel.registrarPedidoActual() },
                enabled = !registrando && carrito.isNotEmpty() && clienteSeleccionado != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("botonRegistrarPedido")
            ) {
                Text(if (registrando) "Registrando..." else "Registrar pedido")
            }
        }
    }
}
