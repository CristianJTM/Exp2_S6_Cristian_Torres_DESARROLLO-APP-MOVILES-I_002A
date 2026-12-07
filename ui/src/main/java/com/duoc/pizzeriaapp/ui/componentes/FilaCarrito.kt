package com.duoc.pizzeriaapp.ui.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.duoc.pizzeriaapp.modelo.ItemPedido

// Fila del carrito: nombre + stepper [-][cantidad][+].
@Composable
internal fun FilaCarrito(
    item: ItemPedido,
    onIncrementar: () -> Unit,
    onDecrementar: () -> Unit,
    onCambiarCantidad: (String) -> Int?
) {
    var texto by rememberSaveable(item.producto.nombre) {
        mutableStateOf(item.cantidad.toString())
    }

    // Refleja los cambios hechos con los botones - / +.
    LaunchedEffect(item.cantidad) {
        texto = item.cantidad.toString()
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = item.producto.nombre,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium
        )
        IconButton(onClick = onDecrementar) {
            Text("-", style = MaterialTheme.typography.titleLarge)
        }
        OutlinedTextField(
            value = texto,
            onValueChange = { nuevo ->
                // Solo se filtra el tipo de entrada. El ViewModel aplica el
                // rango y devuelve la cantidad real, que se refleja en el campo.
                if (nuevo.all { it.isDigit() }) {
                    val cantidadAplicada = onCambiarCantidad(nuevo)
                    texto = cantidadAplicada?.toString() ?: nuevo
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.width(76.dp)
        )
        IconButton(onClick = onIncrementar) {
            Text("+", style = MaterialTheme.typography.titleLarge)
        }
    }
}
