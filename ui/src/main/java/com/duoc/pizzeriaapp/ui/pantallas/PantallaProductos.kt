package com.duoc.pizzeriaapp.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.pizzeriaapp.modelo.Producto
import com.duoc.pizzeriaapp.repositorio.RepositorioProvider
import com.duoc.pizzeriaapp.ui.viewmodel.ConsultaViewModel
import com.duoc.pizzeriaapp.utils.formatearMonto

// Lista de solo lectura de los productos que expone el repositorio.
@Composable
fun PantallaProductos(
    modifier: Modifier = Modifier,
    consultaViewModel: ConsultaViewModel = viewModel {
        ConsultaViewModel(RepositorioProvider.productos)
    }
) {
    val productos by consultaViewModel.productos.observeAsState(emptyList())

    // Refresca al entrar a la pantalla.
    LaunchedEffect(Unit) { consultaViewModel.actualizar() }

    if (productos.isEmpty()) {
        Text(
            text = "No hay productos en el catálogo.",
            modifier = modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyLarge
        )
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(productos) { producto ->
            TarjetaProducto(producto)
        }
    }
}

@Composable
private fun TarjetaProducto(producto: Producto) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Categoría: ${producto.categoria.name.lowercase()}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Precio: \$${formatearMonto(producto.precio)}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
