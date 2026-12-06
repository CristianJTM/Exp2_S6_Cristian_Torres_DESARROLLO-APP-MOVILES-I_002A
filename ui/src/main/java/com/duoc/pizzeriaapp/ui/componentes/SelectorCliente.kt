package com.duoc.pizzeriaapp.ui.componentes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.pizzeriaapp.modelo.Cliente

// Selector de cliente: campo de solo lectura que abre una hoja con búsqueda.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SelectorCliente(
    clientes: List<Cliente>,
    seleccionado: Cliente?,
    onClienteSeleccionado: (Cliente) -> Unit
) {
    var mostrarHoja by remember { mutableStateOf(false) }
    var busqueda by rememberSaveable { mutableStateOf("") }
    val texto = seleccionado
        ?.let { "${it.nombre} — ${it.zona} (${it.correo})" }
        .orEmpty()

    Box {
        OutlinedTextField(
            value = texto,
            onValueChange = {},
            readOnly = true,
            label = { Text("Cliente") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = mostrarHoja)
            },
            modifier = Modifier.fillMaxWidth()
        )
        // Overlay transparente para abrir la hoja al tocar el campo.
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable {
                    busqueda = ""
                    mostrarHoja = true
                }
        )
    }

    if (mostrarHoja) {
        ModalBottomSheet(onDismissRequest = { mostrarHoja = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Seleccionar cliente", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    label = { Text("Buscar por nombre, correo o zona") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                val filtrados = clientes.filter { cliente ->
                    busqueda.isBlank() ||
                        cliente.nombre.contains(busqueda, ignoreCase = true) ||
                        cliente.correo.contains(busqueda, ignoreCase = true) ||
                        cliente.zona.contains(busqueda, ignoreCase = true)
                }

                if (filtrados.isEmpty()) {
                    Text(
                        text = "Sin resultados.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filtrados) { cliente ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onClienteSeleccionado(cliente)
                                        mostrarHoja = false
                                    }
                                    .padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = cliente.nombre,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = "${cliente.zona} — ${cliente.correo}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
