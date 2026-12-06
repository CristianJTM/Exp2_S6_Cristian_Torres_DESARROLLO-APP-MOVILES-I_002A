package com.duoc.pizzeriaapp.ui.componentes

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.duoc.pizzeriaapp.modelo.Producto
import com.duoc.pizzeriaapp.utils.formatearMonto

// Dropdown de producto con nombre y precio.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProductoDropdown(
    productos: List<Producto>,
    seleccionado: String,
    onProductoSeleccionado: (String) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }
    val texto = productos.firstOrNull { it.nombre == seleccionado }
        ?.let { "${it.nombre} - \$${formatearMonto(it.precio)}" }
        .orEmpty()

    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = it }
    ) {
        OutlinedTextField(
            value = texto,
            onValueChange = {},
            readOnly = true,
            label = { Text("Producto") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            productos.forEach { producto ->
                DropdownMenuItem(
                    text = { Text("${producto.nombre} - \$${formatearMonto(producto.precio)}") },
                    onClick = {
                        onProductoSeleccionado(producto.nombre)
                        expandido = false
                    }
                )
            }
        }
    }
}
